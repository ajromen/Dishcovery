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
import { Router } from '@angular/router';
import type * as Leaflet from 'leaflet';
import { RecipeMapPoint } from '../../core/home/recipe-map-point';

@Component({
  selector: 'app-recipe-map',
  imports: [],
  templateUrl: './recipe-map.html',
  styleUrl: './recipe-map.css',
})
export class RecipeMap {
  readonly locations = input<RecipeMapPoint[]>([]);
  readonly loading = input(false);
  readonly error = input<string | null>(null);

  protected readonly nearbyCount = signal(0);
  protected readonly readyToCookCount = signal(0);
  protected readonly mapReady = signal(false);
  protected readonly mapError = signal<string | null>(null);

  private readonly mapElement = viewChild.required<ElementRef<HTMLDivElement>>('mapElement');
  private readonly destroyRef = inject(DestroyRef);
  private readonly router = inject(Router);
  private leaflet?: typeof Leaflet;
  private map?: Leaflet.Map;
  private markerLayer?: Leaflet.LayerGroup;
  private observer?: ResizeObserver;

  constructor() {
    this.destroyRef.onDestroy(() => {
      this.observer?.disconnect();
      this.map?.remove();
    });

    afterNextRender(async () => {
      try {
        const leaflet = await import('leaflet');
        if (this.destroyRef.destroyed) return;
        this.leaflet = leaflet;
        this.map = leaflet
          .map(this.mapElement().nativeElement, {
            scrollWheelZoom: false,
          })
          .setView([20, 0], 2);

        leaflet
          .tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution:
              '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>',
          })
          .addTo(this.map);

        this.markerLayer = leaflet.layerGroup().addTo(this.map);
        this.map.on('moveend', () => this.updateVisibleCounts());
        this.observer = new ResizeObserver(() => this.map?.invalidateSize());
        this.observer.observe(this.mapElement().nativeElement);
        this.mapReady.set(true);
      } catch {
        if (!this.destroyRef.destroyed) {
          this.mapError.set('The map could not be initialized. Please reload the page.');
        }
      }
    });

    effect(() => {
      this.locations();
      if (this.mapReady()) this.updateMarkers();
    });
  }

  private validLocations(): RecipeMapPoint[] {
    return this.locations().filter(
      (point) =>
        Number.isFinite(point.latitude) &&
        Number.isFinite(point.longitude) &&
        Math.abs(point.latitude) <= 90 &&
        Math.abs(point.longitude) <= 180,
    );
  }

  private updateMarkers(): void {
    const leaflet = this.leaflet;
    const layer = this.markerLayer;
    if (!leaflet || !layer) return;
    layer.clearLayers();

    // Group recipes sharing coordinates so markers do not hide one another.
    const groups = new Map<string, RecipeMapPoint[]>();
    for (const point of this.validLocations()) {
      const key = `${point.latitude},${point.longitude}`;
      const group = groups.get(key) ?? [];
      group.push(point);
      groups.set(key, group);
    }

    for (const recipes of groups.values()) {
      const first = recipes[0];
      const popup = document.createElement('div');
      const heading = document.createElement('strong');
      heading.textContent = first.locationName;
      popup.append(heading);
      const list = document.createElement('ul');
      list.style.cssText = 'max-height:180px;overflow:auto;margin:8px 0 0;padding-left:16px';

      for (const recipe of recipes) {
        const item = document.createElement('li');
        const link = document.createElement('a');
        link.textContent = recipe.name + (recipe.canPrepare ? ' — Ready to cook' : '');
        link.href = this.router.serializeUrl(this.router.createUrlTree(['/recipe', recipe.id]));
        link.addEventListener('click', (event) => {
          if (
            event.button === 0 &&
            !event.ctrlKey &&
            !event.metaKey &&
            !event.shiftKey &&
            !event.altKey
          ) {
            event.preventDefault();
            void this.router.navigate(['/recipe', recipe.id]);
          }
        });
        item.append(link);
        list.append(item);
      }
      popup.append(list);

      leaflet
        .marker([first.latitude, first.longitude], {
          title: `${first.locationName}: ${recipes.length} recipes`,
          icon: leaflet.divIcon({
            className: 'recipe-map-marker',
            html: String(recipes.length),
            iconSize: [32, 32],
            iconAnchor: [16, 16],
          }),
        })
        .bindPopup(popup)
        .addTo(layer);
    }
    this.fitRecipes();
    this.updateVisibleCounts();
  }

  private updateVisibleCounts(): void {
    if (!this.map) return;
    const bounds = this.map.getBounds();
    const visible = this.validLocations().filter((point) =>
      bounds.contains([point.latitude, point.longitude]),
    );
    this.nearbyCount.set(visible.length);
    this.readyToCookCount.set(visible.filter((point) => point.canPrepare).length);
  }

  private fitRecipes(): void {
    const points = this.validLocations();
    if (!this.map || !this.leaflet || points.length === 0) return;
    const bounds = this.leaflet.latLngBounds(
      points.map((point) => [point.latitude, point.longitude] as Leaflet.LatLngTuple),
    );
    this.map.fitBounds(bounds, { padding: [24, 24], maxZoom: 13 });
  }

  protected exploreMap(): void {
    this.fitRecipes();
    this.map?.getContainer().focus();
  }
}
