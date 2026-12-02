import { Component, computed, input, linkedSignal, output } from '@angular/core';
import { NgTemplateOutlet, DecimalPipe } from '@angular/common';
import { Params, RouterLink } from '@angular/router';
import { MatIcon } from '@angular/material/icon';
import { RecipeCardData } from '../../../core/recipe/recipe';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';

export interface LikeToggle {
  recipeId: string;
  liked: boolean;
}

const MAX_TAGS = 3;
const compactNumber = new Intl.NumberFormat('en', {
  notation: 'compact',
  maximumFractionDigits: 1,
});

@Component({
  selector: 'app-recipe-card',
  imports: [RouterLink, MatIcon, DecimalPipe, NgTemplateOutlet, MatButtonModule, MatMenuModule],
  templateUrl: './recipe-card.html',
  styleUrl: './recipe-card.css',
  host: { '[class.home-card]': 'isHome()' },
})
export class RecipeCard {
  readonly recipe = input.required<RecipeCardData>();
  readonly variant = input<'compact' | 'wide' | 'home'>('compact');
  readonly likeToggled = output<LikeToggle>();

  readonly isHome = computed(() => this.variant() === 'home');

  readonly isWide = computed(() => this.variant() === 'wide');

  readonly liked = linkedSignal(() => this.recipe().liked);
  readonly favoritesCount = linkedSignal(() => this.recipe().favoritesCount);
  readonly favoritesLabel = computed(() =>
    compactNumber.format(this.favoritesCount()).toLowerCase(),
  );

  readonly ratingPercent = computed(() => (this.recipe().rating / 5) * 100);
  readonly starsFill = computed(
    () =>
      `linear-gradient(90deg, var(--color-stars) ${this.ratingPercent()}%, var(--color-disabled) ${this.ratingPercent()}%)`,
  );

  readonly coverStyle = computed(() => `url('${this.recipe().coverImage}')`);

  readonly pantryPercent = computed(() => {
    const p = this.recipe().pantry;
    return p && p.total > 0 ? Math.round((p.owned / p.total) * 100) : 0;
  });

  readonly tagLinks = computed(() =>
    this.recipe()
      .tags.slice(0, MAX_TAGS)
      .map((tag) => ({
        tag,
        queryParams: { [tag.kind]: tag.id } as Params,
      })),
  );
  readonly hiddenTags = computed(() => this.recipe().tags.slice(MAX_TAGS));
  readonly hiddenTagsTitle = computed(() =>
    this.hiddenTags()
      .map((t) => t.name)
      .join(', '),
  );

  readonly locationLabel = computed(() => {
    const l = this.recipe().location;
    return l ? [l.city, l.region, l.country].filter(Boolean).join(', ') : null;
  });

  readonly edit = output<string>();
  readonly delete = output<string>();

  editRecipe(): void {
    this.edit.emit(this.recipe().id);
  }

  deleteRecipe(): void {
    this.delete.emit(this.recipe().id);
  }

  toggleLike(): void {
    const liked = !this.liked();
    this.liked.set(liked);
    this.favoritesCount.update((count) => count + (liked ? 1 : -1));
    this.likeToggled.emit({ recipeId: this.recipe().id, liked });
  }
}
