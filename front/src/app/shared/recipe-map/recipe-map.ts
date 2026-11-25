import {
  afterNextRender,
  Component,
  DestroyRef,
  ElementRef,
  effect,
  inject,
  input,
  signal,
  viewChild,
} from '@angular/core';

import type * as Leaflet from 'leaflet';

export interface RecipeLocation {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
}

@Component({
  selector: 'app-recipe-map',
  imports: [],
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
})
export class RecipeMap {
  readonly nearbyCount = input<number | null>(null);
  readonly readyToCookCount = input<number | null>(null);

  readonly locations = input<RecipeLocation[]>([
    {
      id: 'preview-1',
      name: 'Recipe near the city centre',
      latitude: 45.255,
      longitude: 19.845,
    },
    {
      id: 'preview-2',
      name: 'Recipe in Liman',
      latitude: 45.24,
      longitude: 19.835,
    },
    {
      id: 'preview-3',
      name: 'Recipe in Bistrica',
      latitude: 45.267,
      longitude: 19.803,
    },
  ]);

  private readonly mapElement =
    viewChild.required<ElementRef<HTMLDivElement>>('mapElement');

  private readonly destroyRef = inject(DestroyRef);

  private readonly mapReady = signal(false);

  private leaflet?: typeof Leaflet;
  private map?: Leaflet.Map;
  private markerLayer?: Leaflet.LayerGroup;

  constructor() {
    afterNextRender(async () => {
      const leaflet = await import('leaflet');

      if (this.destroyRef.destroyed) {
        return;
      }

      this.leaflet = leaflet;

      this.map = leaflet.map(this.mapElement().nativeElement, {
        scrollWheelZoom: false,
      }).setView([45.255, 19.835], 12);

      leaflet.tileLayer(
        'https://tile.openstreetmap.org/{z}/{x}/{y}.png',
        {
          maxZoom: 19,
          attribution:
            '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
        }
      ).addTo(this.map);

      this.markerLayer = leaflet.layerGroup().addTo(this.map);

      const observer = new ResizeObserver(() => {
        this.map?.invalidateSize();
      });

      observer.observe(this.mapElement().nativeElement);

      this.destroyRef.onDestroy(() => {
        observer.disconnect();
        this.map?.remove();
      });

      this.mapReady.set(true);
    });

    effect(() => {
      const locations = this.locations();

      if (!this.mapReady()) {
        return;
      }

      this.updateMarkers(locations);
    });
  }

  private updateMarkers(locations: RecipeLocation[]): void {
    const leaflet = this.leaflet;
    const layer = this.markerLayer;

    if (!leaflet || !layer) {
      return;
    }

    layer.clearLayers();

    for (const location of locations) {
      const popup = document.createElement('a');

      popup.textContent = location.name;
      popup.href = `/recipe/${encodeURIComponent(location.id)}`;

      leaflet.circleMarker(
        [location.latitude, location.longitude],
        {
          radius: 8,
          color: '#fff',
          weight: 3,
          fillColor: '#005526',
          fillOpacity: 1,
        }
      )
        .bindPopup(popup)
        .addTo(layer);
    }
  }

  protected exploreMap(): void {
    this.map?.setView([45.255, 19.835], 13);
    this.map?.getContainer().focus();
  }
}
