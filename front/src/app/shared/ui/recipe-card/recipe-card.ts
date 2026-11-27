import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatIcon } from '@angular/material/icon';
import { DecimalPipe } from '@angular/common';

@Component({
  imports: [RouterLink, MatIcon, DecimalPipe],
  selector: 'app-recipe-card',
  templateUrl: './recipe-card.html',
})
export class RecipeCard {
  readonly recipeId = input<string>('preview');
  readonly variant = input<'compact' | 'wide'>('compact');
  readonly description = input<string>('');
  readonly rating = input<number>(3.3);
  readonly ratingPercent = computed(() => (this.rating() / 5) * 100);
  readonly starsFill = computed(
    () =>
      `linear-gradient(90deg, var(--color-stars) ${this.ratingPercent()}%, var(--color-disabled) ${this.ratingPercent()}%)`,
  );
}
