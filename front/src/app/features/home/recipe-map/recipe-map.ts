import { afterNextRender, Component, ElementRef, inject, viewChild } from '@angular/core';
import * as L from 'leaflet';
import { MarkerClusterGroup } from 'leaflet.markercluster';
import type { RecipeMapPoint } from '../../../core/recipe-map/recipe-map-api';
import { RecipeMapApi } from '../../../core/recipe-map/recipe-map-api';

@Component({ // Povezivanje sva 3 fajla u 1 KOMPONENTU
  selector: 'app-recipe-map',
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
})
export class RecipeMap {
    private readonly recipeMapApi = inject(RecipeMapApi);
    private readonly mapElement = 
        viewChild.required<ElementRef<HTMLDivElement>>('mapElement') //viewChild je angularova f-ja za pronalazenje el unutar html dela komponente
                                                                     //ElementRef omotac oko pronadjenog elementa
    private recipes: RecipeMapPoint[] = [];
    private readonly markerCluster = new MarkerClusterGroup(); //grupise markere po blizini i spaja ih

    constructor() {
        this.loadRecipes();
        afterNextRender(() => { //ova f-ja ima za argument ovaj callback koji se poziva tek kad se html ucita
            const map = new L.Map(this.mapElement().nativeElement).setView([20, 0], 2); //callback inicijalizuje map kao div element bez omotaca
            
            new L.TileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {  //prikazuje mapne plocice iz url-a
            attribution:
                '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',  //prikaz linka za OpenStreetMap (credits njima kao)
                }).addTo(map); //doda taj sadrzaj u nasu mapu (div element iz html-a)
            map.addLayer(this.markerCluster); //dodaje grupu markera na mapu
    })}


    loadRecipes(): void {
        this.recipeMapApi.getRecipes().subscribe((recipes) => { //ovo recipes je odgovor koji stigne iz observable
            this.recipes = recipes //ovde popunimo nasu listu recepata
            for (let i = 0; i < this.recipes.length; i++) {
                const recipe = this.recipes[i];
                const marker = new L.Marker([recipe.latitude, recipe.longitude]); //pravi marker na koordinatama tog recepta
                this.markerCluster.addLayer(marker); //i dodaje ga na mapu
            }
        })

    }
}  
