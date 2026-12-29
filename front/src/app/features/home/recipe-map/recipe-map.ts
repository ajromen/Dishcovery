import { afterNextRender, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import * as L from 'leaflet';
import { MarkerClusterGroup } from 'leaflet.markercluster';
import type { RecipeMapPoint } from '../../../core/recipe-map/recipe-map-api';
import { RecipeMapApi } from '../../../core/recipe-map/recipe-map-api';
import { ImageApi } from '../../../core/image/image-api';
import { RouterLink } from '@angular/router';
import { Place, PlaceSearchApi } from '../../../core/location/place-search-api';
import { catchError, debounceTime, of, Subject, switchMap } from 'rxjs';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';

@Component({ // Povezivanje sva 3 fajla u 1 KOMPONENTU
  selector: 'app-recipe-map',
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
  imports: [
    RouterLink, DecimalPipe, MatButtonToggleModule, ReactiveFormsModule,
    MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule,
  ],
})
export class RecipeMap {
    private readonly recipeMapApi = inject(RecipeMapApi);
    private readonly placeSearchApi = inject(PlaceSearchApi);
    protected readonly imageApi = inject(ImageApi); //pravi url slike od njenog id-a (protected da bi html mogao da ga koristi)
    private readonly mapElement = 
        viewChild.required<ElementRef<HTMLDivElement>>('mapElement') //viewChild je angularova f-ja za pronalazenje el unutar html dela komponente
                                                                     //ElementRef omotac oko pronadjenog elementa
    private recipes: RecipeMapPoint[] = [];
    private readonly markerCluster = new MarkerClusterGroup(); //grupise markere po blizini i spaja ih
    private readonly recipeByMarker = new Map<L.Marker, RecipeMapPoint>(); //L.Marker je element pojedinacni iz MarkerClusterGroup
    protected readonly selectedRecipes = signal<RecipeMapPoint[]>([]); //osvezi angular kad se vrednosti promeni - poenta signala
    protected readonly places = signal<Place[]>([]);
    private readonly searchText = new Subject<string>(); //ovde stize ukucan tekst - sanduce
    private map?: L.Map; //mapa, da bi i druge metode mogle da je koriste
    protected readonly showByAuthor = signal(false); //false - poreklo recepta, true - poreklo autora
    protected readonly filters = new FormGroup({ //izabrani filteri, null - filter nije izabran
        dishType: new FormControl<string | null>(null), //tip jela
        mealType: new FormControl<string | null>(null), //tip obroka
        country: new FormControl<string | null>(null), //drzava
        region: new FormControl<string | null>(null), //region
        maxPrepTime: new FormControl<number | null>(null), //najduze vreme pripreme u minutima
        minRating: new FormControl<number | null>(null), //najmanja ocena
    });
    protected readonly dishTypes = signal<string[]>([]); //opcije za padajuce liste
    protected readonly mealTypes = signal<string[]>([]);
    protected readonly countries = signal<string[]>([]);
    protected readonly regions = signal<string[]>([]);
    protected readonly showFilters = signal(false); //da li se filteri vide

    constructor() {
        this.loadRecipes();
        this.searchText.pipe( //pipe vraca observable pa moze subscribe
            debounceTime(300), //ceka da korisnik zastane sa kucanjem 300ms
            switchMap((text) => {
                if (text.trim().length < 1) return of([]); //prekratak tekst - vrati praznu listu
                return this.placeSearchApi.search(text).pipe(
                    catchError(() => of([]))); //ako photon vrati gresku - vrati praznu listu
            }), //za taj tekst trazi mesta od photona
        ).subscribe((places) => this.places.set(places)); //kad stignu mesta, upisi ih u listu

        this.filters.valueChanges.subscribe(() => { //javi se kad se promeni bilo koji filter
            this.selectedRecipes.set([]); //isprazni kartice pored mape
            this.showMarkers(); //nacrtaj samo markere koji odgovaraju filterima
        });

        afterNextRender(() => { //ova f-ja ima za argument ovaj callback koji se poziva tek kad se html ucita
            const map = new L.Map(this.mapElement().nativeElement, { minZoom: 2 }).setView([20, 0], 2); //zoom ne moze ispod nivoa koji popunjava mapu
            this.map = map; //sacuvaj mapu u polje

            new L.TileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {  //prikazuje mapne plocice iz url-a
            attribution:
                '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',  //prikaz linka za OpenStreetMap (credits njima kao)
                }).addTo(map); //doda taj sadrzaj u nasu mapu (div element iz html-a)
            map.addLayer(this.markerCluster); //dodaje grupu markera na mapu
            this.markerCluster.on('clusterclick', (event) => { //event je objekat sa inf o kliku i kliknutom tasteru
                event.originalEvent.preventDefault(); //sprecava uobicajenu reakciju - deljenje na one lokatore

                const recipes = event.layer.getAllChildMarkers()
                    .map((marker) => this.recipeByMarker.get(marker))   //prolazi kroz listu markera i vraca recepte za sve markere iz prethodne liste
                    .filter((recipe): recipe is RecipeMapPoint => recipe !== undefined); 

                this.selectedRecipes.set(recipes);
            });
    })}

    selectPlace(place: Place): void {
        this.places.set([]); //zatvori listu predloga
        if (!place.extent) return; //mesto nema granice
        const [west, north, east, south] = place.extent; //raspakuj 4 broja
        this.map?.fitBounds([[south, west], [north, east]]); //zumiraj na te granice
    }

    onSearch(text: string): void {
        this.searchText.next(text); //ubaci ukucan text u sanduce (searchText)
    }

    onToggle(byAuthor: boolean): void {
        this.showByAuthor.set(byAuthor); //zapamti sta je izabrano
        this.loadOptions(); //drzave i regioni su sad drugi
        this.filters.patchValue({ country: null, region: null }); //ponisti izbor drzave i regiona - odnosno promeni filtera pa se pozove valueChanges
    }

    showMarkers(): void {
        this.markerCluster.clearLayers(); //skloni stare markere sa mape
        this.recipeByMarker.clear(); //zaboravi stare veze marker - recept
        for (let i = 0; i < this.recipes.length; i++) {
            const recipe = this.recipes[i];
            if (!this.matchesFilters(recipe)) continue; //ne odgovara filterima - preskoci recept
            let latitude = recipe.latitude; //podrazumevano poreklo recepta
            let longitude = recipe.longitude;
            if (this.showByAuthor()) { //izabrano je poreklo autora
                latitude = recipe.authorLatitude;
                longitude = recipe.authorLongitude;
            }
            if (latitude === null || longitude === null) continue; //nema koordinate - preskoci recept

            const marker = new L.Marker([latitude, longitude]); //pravi marker na izabranim koordinatama
            marker.on('click', () => this.selectedRecipes.set([recipe])); //klik na pojedinacan marker prikazuje samo taj recept
            this.recipeByMarker.set(marker, recipe); //cuva veze izmedju markera i recepata
            this.markerCluster.addLayer(marker); //i dodaje ga na mapu
        }
    }

    loadRecipes(): void {
        this.recipeMapApi.getRecipes().subscribe((recipes) => { //ovo recipes je odgovor koji stigne iz observable
            this.recipes = recipes //ovde popunimo nasu listu recepata
            this.loadOptions(); //napuni padajuce liste
            this.showMarkers(); //nacrtaj markere
        })

    }

    matchesFilters(recipe: RecipeMapPoint): boolean {
        const filters = this.filters.getRawValue(); //trenutno izabrane vrednosti svih filtera
        let country = recipe.countryName; //podrazumevano poreklo recepta
        let region = recipe.regionName;
        if (this.showByAuthor()) { //izabrano je poreklo autora
            country = recipe.authorCountryName;
            region = recipe.authorRegionName;
        }

        if (filters.dishType !== null && recipe.dishTypeName !== filters.dishType) return false; //drugi tip jela
        if (filters.mealType !== null && !recipe.mealTypeNames.includes(filters.mealType)) return false; //nema taj tip obroka
        if (filters.country !== null && country !== filters.country) return false; //druga drzava
        if (filters.region !== null && region !== filters.region) return false; //drugi region
        if (filters.maxPrepTime !== null && (recipe.prepTime === null || recipe.prepTime > filters.maxPrepTime)) return false; //predugo se sprema ili vreme nije uneto
        if (filters.minRating !== null && recipe.rating < filters.minRating) return false; //preniska ocena
        return true; //prosao je sve filtere
    }

    loadOptions(): void {
        const dishTypes = new Set<string>(); //set ne cuva duplikate
        const mealTypes = new Set<string>();
        const countries = new Set<string>();
        const regions = new Set<string>();
        for (let i = 0; i < this.recipes.length; i++) {
            const recipe = this.recipes[i];
            let country = recipe.countryName; //podrazumevano poreklo recepta
            let region = recipe.regionName;
            if (this.showByAuthor()) { //izabrano je poreklo autora
                country = recipe.authorCountryName;
                region = recipe.authorRegionName;
            }
            dishTypes.add(recipe.dishTypeName);
            recipe.mealTypeNames.forEach((mealType) => mealTypes.add(mealType)); //recept moze imati vise tipova obroka
            if (country !== null) countries.add(country);
            if (region !== null) regions.add(region);
        }
        this.dishTypes.set([...dishTypes].sort()); //od seta napravi listu i sortiraj po abecedi
        this.mealTypes.set([...mealTypes].sort());
        this.countries.set([...countries].sort());
        this.regions.set([...regions].sort());
    }
}  
