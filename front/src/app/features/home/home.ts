import {
  afterNextRender,
  Component,
  DestroyRef,
  ElementRef,
  inject,
  signal,
  viewChildren,
} from '@angular/core';
import { RecipeCard } from '../../shared/ui/recipe-card/recipe-card';
import { RecipeMap } from '../../shared/recipe-map/recipe-map';
import { RecipeCardData } from '../../shared/ui/recipe-card/recipe-card-data';
@Component({
  selector: 'app-home',
  imports: [RecipeCard, RecipeMap],
  templateUrl: './home.html',
  styleUrl: './home.css',
})
export class Home {
  protected readonly recipePreviews = Array.from({ length: 8 }, (_, index) => index);
  protected readonly recipeSections = [
    {
      id: 'newest-recipes',
      title: 'Check the newest recipes',
      description:
        'Discover fresh ideas, explore new flavors, and find inspiration for your next meal.',
    },
    {
      id: 'popular-recipes',
      title: 'Explore the most popular recipes',
      description: 'Find community favorites and discover the recipes everyone loves.',
    },
    {
      id: 'pantry-recipes',
      title: 'Cook with what you have',
      description: 'Explore recipes you can prepare right now with the ingredients in your pantry.',
    },
  ];
  protected readonly scrollStates = signal(
    this.recipeSections.map(() => ({ back: false, forward: false })),
  );
  private readonly recipeTracks = viewChildren<ElementRef<HTMLDivElement>>('recipeTrack');
  private readonly destroyRef = inject(DestroyRef);

  constructor() {
    afterNextRender(() => {
      const observer = new ResizeObserver(() => {
        this.recipeTracks().forEach((_, index) => this.updateScrollState(index));
      });
      this.recipeTracks().forEach((track, index) => {
        observer.observe(track.nativeElement);
        this.updateScrollState(index);
      });
      this.destroyRef.onDestroy(() => observer.disconnect());
    });
  }

  protected scrollRecipes(index: number, direction: number): void {
    const track = this.recipeTracks()[index]?.nativeElement;
    if (!track) return;
    const gap = parseFloat(getComputedStyle(track).columnGap) || 0;
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    track.scrollBy({
      left: direction * (track.clientWidth + gap),
      behavior: reduceMotion ? 'instant' : 'smooth',
    });
  }

  protected updateScrollState(index: number): void {
    const track = this.recipeTracks()[index]?.nativeElement;
    if (!track) return;
    this.scrollStates.update((states) =>
      states.map((state, currentIndex) =>
        currentIndex === index
          ? {
              back: track.scrollLeft > 1,
              forward: track.scrollLeft + track.clientWidth < track.scrollWidth - 1,
            }
          : state,
      ),
    );
  }

  protected readonly previewRecipes: RecipeCardData[] = Array.from({ length: 8 }, (_, index) => ({
    id: `preview-${index}`,
    name: 'Steak with vegetables',
    coverImage: '/stakeReal.png',
    prepTime: 15,
    rating: 3.3,
    rateCount: 12,
    favoritesCount: 1200,
    liked: index % 2 === 0,
    portions: 2,
    description:
      'The Roman classic: silky egg and cheese sauce, crispy pancetta and plenty of black pepper..',
    location: { id: 1, country: 'Serbia', region: 'Vojvodina', city: 'Novi Sad' },
    isRemix: false,
    author: { id: '1', username: 'admin' },
    tags: [
      { id: '1', name: 'Meat dish', kind: 'dishType' },
      { id: '2', name: 'Lunch', kind: 'mealType' },
      { id: '4', name: 'Gluten', kind: 'allergen' },
      { id: '5', name: 'Dairy', kind: 'allergen' },
      { id: '6', name: 'Peanuts', kind: 'allergen' },
    ],
    pantry: { owned: 5, total: 6, missing: ['Spinach'] },
  }));
}
