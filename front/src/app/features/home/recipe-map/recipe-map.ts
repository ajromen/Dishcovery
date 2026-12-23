import { afterNextRender, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import * as L from 'leaflet';
import { MarkerClusterGroup } from 'leaflet.markercluster';
import type { RecipeMapPoint } from '../../../core/recipe-map/recipe-map-api';
import { RecipeMapApi } from '../../../core/recipe-map/recipe-map-api';
import { ImageApi } from '../../../core/image/image-api';
import { RouterLink } from '@angular/router';

@Component({ // Povezivanje sva 3 fajla u 1 KOMPONENTU
  selector: 'app-recipe-map',
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
  imports: [RouterLink, DecimalPipe],
})
export class RecipeMap {
    private readonly recipeMapApi = inject(RecipeMapApi);
    protected readonly imageApi = inject(ImageApi); //pravi url slike od njenog id-a (protected da bi html mogao da ga koristi)
    private readonly mapElement = 
        viewChild.required<ElementRef<HTMLDivElement>>('mapElement') //viewChild je angularova f-ja za pronalazenje el unutar html dela komponente
                                                                     //ElementRef omotac oko pronadjenog elementa
    private recipes: RecipeMapPoint[] = [];
    private readonly markerCluster = new MarkerClusterGroup(); //grupise markere po blizini i spaja ih
    private readonly recipeByMarker = new Map<L.Marker, RecipeMapPoint>(); //L.Marker je element pojedinacni iz MarkerClusterGroup
    protected readonly selectedRecipes = signal<RecipeMapPoint[]>([]); //osvezi angular kad se vrednosti promeni - poenta signala

    constructor() {
        this.loadRecipes();
        afterNextRender(() => { //ova f-ja ima za argument ovaj callback koji se poziva tek kad se html ucita
            const map = new L.Map(this.mapElement().nativeElement, { minZoom: 2 }).setView([20, 0], 2); //zoom ne moze ispod nivoa koji popunjava mapu
            
            new L.TileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {  //prikazuje mapne plocice iz url-a
            attribution:
                '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',  //prikaz linka za OpenStreetMap (credits njima kao)
                }).addTo(map); //doda taj sadrzaj u nasu mapu (div element iz html-a)
            map.addLayer(this.markerCluster); //dodaje grupu markera na mapu
            this.markerCluster.on('clusterclick', (event) => { //event je objekat sa inf o kliku i kliknutom tasteru
                event.originalEvent.preventDefault(); //sprecava uobicajenu reakciju - deljenje na one lokatore

                const recipes = event.layer.getAllChildMarkers()
                    .map((marker) => this.recipeByMarker.get(marker))   //prolazi kroz listu markera i vraca recepte za sve markere iz prethodne liste
                    .filter((recipe): recipe is RecipeMapPoint => recipe !== undefined);  //

                this.selectedRecipes.set(recipes);
            });
    })}


    loadRecipes(): void {
        this.recipeMapApi.getRecipes().subscribe((recipes) => { //ovo recipes je odgovor koji stigne iz observable
            this.recipes = recipes //ovde popunimo nasu listu recepata
            for (let i = 0; i < this.recipes.length; i++) {
                const recipe = this.recipes[i];
                const marker = new L.Marker([recipe.latitude, recipe.longitude]); //pravi marker na koordinatama tog recepta
                marker.on('click', () => this.selectedRecipes.set([recipe])); //klik na pojedinacan marker prikazuje samo taj recept
                this.recipeByMarker.set(marker, recipe); //cuva veze izmedju markera i recepata
                this.markerCluster.addLayer(marker); //i dodaje ga na mapu
                
            }
        })

    }
}  
