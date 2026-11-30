import { afterNextRender, Component, DestroyRef, ElementRef, inject, signal, viewChildren } from '@angular/core';
import { RecipeCard } from '../../shared/ui/recipe-card/recipe-card';
import { RecipeMap } from '../../shared/recipe-map/recipe-map';
import { RecipeApi } from '../../core/services/recipe-api.service';
import { RecipeCardResponse } from '../../core/models/recipe-card.model';
@Component({
  selector: 'app-home',
  imports: [RecipeCard,RecipeMap],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home {
  protected readonly recipePreviews = Array.from({ length: 8 }, (_, index) => index);
  protected readonly recipeSections = [
    {
      id: 'newest-recipes',
      title: 'Check the newest recipes',
      description: 'Discover fresh ideas, explore new flavors, and find inspiration for your next meal.'
    },
    {
      id: 'popular-recipes',
      title: 'Explore the most popular recipes',
      description: 'Find community favorites and discover the recipes everyone loves.'
    },
    {
      id: 'pantry-recipes',
      title: 'Cook with what you have',
      description: 'Explore recipes you can prepare right now with the ingredients in your pantry.'
    }
  ];
  protected readonly scrollStates = signal(
    this.recipeSections.map(() => ({ back: false, forward: false }))
  );
  private readonly recipeTracks = viewChildren<ElementRef<HTMLDivElement>>('recipeTrack');
  private readonly destroyRef = inject(DestroyRef);


  private readonly recipeApi=inject(RecipeApi);

  protected readonly newestRecipes=signal<RecipeCardResponse[]>([]);
  protected readonly newestLoading=signal(false);
  protected readonly newestError=signal<string|null>(null);

  private loadNewestRecipes():void{
    this.newestLoading.set(true);
    this.newestError.set(null);

    this.recipeApi.getNewest().subscribe({
      next:(response)=>{
        this.newestRecipes.set(response.content);
        this.newestLoading.set(false);
      },
      error:()=>{
        this.newestError.set('Could not load the newest recipes');
        this.newestLoading.set(false);
      }
    })
  }




  constructor() {
    this.loadNewestRecipes();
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
      behavior: reduceMotion ? 'instant' : 'smooth'
    });
  }

  protected updateScrollState(index: number): void {
    const track = this.recipeTracks()[index]?.nativeElement;
    if (!track) return;
    this.scrollStates.update(states => states.map((state, currentIndex) =>
      currentIndex === index
        ? {
            back: track.scrollLeft > 1,
            forward: track.scrollLeft + track.clientWidth < track.scrollWidth - 1
          }
        : state
    ));
  }
}
