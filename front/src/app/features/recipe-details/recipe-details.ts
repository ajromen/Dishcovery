import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, Params, Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, map, of, switchMap } from 'rxjs';
import { RecipeApi } from '../../core/recipe/recipe-api';

const compactNumber = new Intl.NumberFormat('en', {
  notation: 'compact',
  maximumFractionDigits: 1,
});

@Component({
  selector: 'app-recipe-details',
  imports: [RouterLink, MatIconModule, MatProgressBarModule, DecimalPipe, DatePipe],
  templateUrl: './recipe-details.html',
})
export class RecipeDetails {
  private readonly api = inject(RecipeApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);

  // undefined = loading, null = failed
  protected readonly recipe = toSignal(
    this.route.paramMap.pipe(
      map((p) => p.get('id')!),
      switchMap((id) => this.api.getById(id).pipe(catchError(() => of(null)))),
    ),
  );

  protected readonly gallery = computed(() => {
    const r = this.recipe();
    return r ? [r.coverImage, ...r.photos] : [];
  });
  private readonly selectedImage = signal<string | null>(null);
  protected readonly activeImage = linkedSignal<string>(() => this.gallery()[0] ?? '');

  protected readonly portions = linkedSignal(() => this.recipe()?.portions ?? 1);
  protected readonly liked = linkedSignal(() => this.recipe()?.liked ?? false);
  protected readonly favoritesCount = linkedSignal(() => this.recipe()?.favoritesCount ?? 0);
  protected readonly favoritesLabel = computed(() =>
    compactNumber.format(this.favoritesCount()).toLowerCase(),
  );

  protected readonly tagLinks = computed(() =>
    (this.recipe()?.tags ?? []).map((tag) => ({
      tag,
      queryParams: { [tag.kind]: tag.id } as Params,
    })),
  );

  protected readonly starsFill = computed(() => {
    const pct = ((this.recipe()?.rating ?? 0) / 5) * 100;
    return `linear-gradient(90deg, var(--color-stars) ${pct}%, var(--color-disabled) ${pct}%)`;
  });

  protected readonly locationLabel = computed(() => {
    const l = this.recipe()?.location;
    return l ? [l.city, l.region, l.country].filter(Boolean).join(', ') : null;
  });

  protected readonly scaledIngredients = computed(() => {
    const r = this.recipe();
    if (!r) return [];
    const factor = this.portions() / r.portions;
    return r.ingredients.map((i) => ({
      ...i,
      amount: i.amount != null ? i.amount * factor : null,
    }));
  });

  protected changePortions(delta: number): void {
    this.portions.update((p) => Math.max(1, p + delta));
  }

  protected toggleLike(): void {
    const r = this.recipe();
    if (!r) return;
    const liked = !this.liked();
    this.liked.set(liked);
    this.favoritesCount.update((c) => c + (liked ? 1 : -1));
    this.api.setLike(r.id, liked).subscribe({
      error: () => {
        this.liked.set(!liked);
        this.favoritesCount.update((c) => c + (liked ? -1 : 1));
        this.snackBar.open('Could not update favorite.', 'Dismiss', { duration: 4000 });
      },
    });
  }

  protected startCooking(): void {
    /* cooking mode, later */
  }
  protected remix(): void {
    this.router.navigate(['/recipe/new'], { queryParams: { remixOf: this.recipe()?.id } });
  }
  protected share(): void {
    navigator.clipboard
      .writeText(location.href)
      .then(() => this.snackBar.open('Link copied.', undefined, { duration: 2500 }));
  }
  protected addToShoppingList(): void {
    /* later */
  }
}
