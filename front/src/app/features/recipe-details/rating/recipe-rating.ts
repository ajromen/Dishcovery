import { Component, DestroyRef, effect, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { Auth } from '../../../core/auth/auth';
import { RecipeInteractionApi, interactionError } from '../../../core/recipe/recipe-interaction-api';
import { RecipeRating as RatingData } from '../../../core/recipe/recipe-interactions';

@Component({
  selector: 'app-recipe-rating',
  imports: [RouterLink],
  templateUrl: './recipe-rating.html',
  styleUrl: './recipe-rating.css',
})
export class RecipeRating {
  readonly recipeId = input.required<string>();
  readonly ratingChanged = output<RatingData>();
  protected readonly auth = inject(Auth);
  private readonly api = inject(RecipeInteractionApi);
  private readonly destroyRef = inject(DestroyRef);
  private readonly reload = signal(0);
  protected readonly selected = signal<number | null>(null);
  protected readonly savedRating = signal<number | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly message = signal<string | null>(null);
  protected readonly stars = [1, 2, 3, 4, 5];

  constructor() {
    effect(cleanup => {
      const id = this.recipeId();
      this.reload();
      this.loading.set(true);
      this.saving.set(false);
      this.error.set(null);
      this.message.set(null);
      this.selected.set(null);
      this.savedRating.set(null);
      if (!this.auth.isLoggedIn()) { this.loading.set(false); return; }
      const subscription = this.api.getRating(id).subscribe({
        next: rating => {
          this.selected.set(rating.userRating);
          this.savedRating.set(rating.userRating);
          this.ratingChanged.emit(rating);
          this.loading.set(false);
        },
        error: error => {
          this.error.set(interactionError(error, 'Could not load your rating.'));
          this.loading.set(false);
        },
      });
      cleanup(() => subscription.unsubscribe());
    });
  }

  protected retry(): void { this.reload.update(value => value + 1); }

  protected save(): void {
    const value = this.selected();
    if (value === null || this.saving() || this.loading()) return;
    const id = this.recipeId();
    this.saving.set(true);
    this.error.set(null);
    this.message.set(null);
    this.api.rate(id, value).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: rating => {
        if (this.recipeId() !== id) return;
        this.savedRating.set(rating.userRating);
        this.ratingChanged.emit(rating);
        this.saving.set(false);
        this.message.set('Your rating has been saved.');
      },
      error: error => {
        if (this.recipeId() !== id) return;
        this.error.set(interactionError(error, 'Could not save your rating. Please try again.'));
        this.saving.set(false);
      },
    });
  }
}
