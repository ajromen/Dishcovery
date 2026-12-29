import { Component, DestroyRef, computed, inject, linkedSignal, signal } from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, Params, Router, RouterLink } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { MatButtonModule } from '@angular/material/button';
import { MatMenuModule } from '@angular/material/menu';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { catchError, map, of, switchMap, tap } from 'rxjs';
import { RecipeApi } from '../../core/recipe/recipe-api';
import { ReportButton } from '../../shared/ui/report-button/report-button';
import { ReportTarget } from '../../core/report/report';
import { RecipeRating } from './rating/recipe-rating';
import { RecipeDiscussion } from './discussion/recipe-discussion';
import { Auth } from '../../core/auth/auth';
import { ConfirmDialog, ConfirmDialogData } from '../../shared/ui/confirm-dialog/confirm-dialog';
import { RecipeIngredientSelection, ShoppingList } from '../../core/shopping/shopping-list-api';
import { RecipeShoppingDialog, RecipeShoppingDialogData } from './shopping/recipe-shopping-dialog';

const compactNumber = new Intl.NumberFormat('en', {
  notation: 'compact',
  maximumFractionDigits: 1,
});

@Component({
  selector: 'app-recipe-details',
  imports: [
    RouterLink,
    MatIconModule,
    MatProgressBarModule,
    MatButtonModule,
    MatMenuModule,
    MatDialogModule,
    DecimalPipe,
    DatePipe,
    RecipeRating,
    RecipeDiscussion,
    ReportButton,
  ],
  templateUrl: './recipe-details.html',
})
export class RecipeDetails {
  private readonly api = inject(RecipeApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);
  private readonly auth = inject(Auth);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);

  // undefined = loading, null = failed
  protected readonly recipe = toSignal(
    this.route.paramMap.pipe(
      map((p) => p.get('id')!),
      switchMap((id) =>
        this.api.getById(id).pipe(
          tap(() => {
            if (this.auth.isLoggedIn()) {
              this.api.addRecentlyViewed(id).subscribe({ error: () => {} });
            }
          }),
          catchError(() => of(null)),
        ),
      ),
    ),
  );

  protected readonly ratingSummary = linkedSignal(() => ({
    average: this.recipe()?.rating ?? 0,
    count: this.recipe()?.rateCount ?? 0,
  }));

  protected readonly currentUserRating = linkedSignal<number | null | undefined>(() => {
    this.recipe()?.id;
    return undefined;
  });

  protected readonly gallery = computed(() => {
    const r = this.recipe();
    return r ? [r.coverImage, ...r.photos] : [];
  });

  protected readonly canManage = computed(() => {
    const r = this.recipe();
    return !!r && r.author.id === this.auth.currentUserId();
  });

  private readonly selectedImage = signal<string | null>(null);
  protected readonly activeImage = linkedSignal<string>(() => this.gallery()[0] ?? '');
  protected readonly expandedPhoto = signal<string | null>(null);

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
    const pct = (this.ratingSummary().average / 5) * 100;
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

  protected readonly selectedIngredientIds = linkedSignal<Set<number>>(() => {
    this.recipe()?.id;
    return new Set<number>();
  });
  private readonly ingredientSelection = linkedSignal<RecipeIngredientSelection>(() => {
    this.recipe()?.id;
    return 'SELECTED';
  });
  protected readonly selectedIngredients = computed(() =>
    this.scaledIngredients().filter(ingredient => this.selectedIngredientIds().has(ingredient.id)),
  );
  protected readonly missingCount = computed(() =>
    this.scaledIngredients().filter(ingredient => ingredient.inPantry === false).length,
  );

  protected selectIngredients(selection: 'ALL' | 'MISSING'): void {
    this.ingredientSelection.set(selection);
    this.selectedIngredientIds.set(new Set(this.scaledIngredients()
      .filter(ingredient => selection === 'ALL' || ingredient.inPantry === false).map(ingredient => ingredient.id)));
  }

  protected clearIngredientSelection(): void {
    this.ingredientSelection.set('SELECTED');
    this.selectedIngredientIds.set(new Set());
  }

  protected toggleIngredient(id: number): void {
    this.ingredientSelection.set('SELECTED');
    this.selectedIngredientIds.update(ids => {
      const selected = new Set(ids);
      if (selected.has(id)) selected.delete(id); else selected.add(id);
      return selected;
    });
  }

  protected readonly isScaled = computed(() => {
    const r = this.recipe();
    return !!r && this.portions() !== r.portions;
  });

  protected readonly showsPantryStatus = computed(() =>
    (this.recipe()?.ingredients ?? []).some((ingredient) => ingredient.inPantry !== undefined),
  );

  protected photoTarget(url: string): ReportTarget | null {
    const id = url.match(/\/api\/images\/([0-9a-f-]{36})(?:[?#].*)?$/i)?.[1];
    return id ? { reportType: 'IMAGE', imageId: id, label: 'photo' } : null;
  }

  protected changePortions(delta: number): void {
    this.portions.update((p) => Math.min(1000, Math.max(1, p + delta)));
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

  protected remix(): void {
    this.router.navigate(['/recipe/new'], { queryParams: { remixOf: this.recipe()?.id } });
  }

  protected edit(): void {
    const r = this.recipe();
    if (!r) return;
    this.router.navigate(['/recipe', r.id, 'edit']);
  }

  protected deleteRecipe(): void {
    const r = this.recipe();
    if (!r) return;

    this.dialog
      .open<ConfirmDialog, ConfirmDialogData, boolean>(ConfirmDialog, {
        width: '420px',
        data: {
          title: 'Delete recipe?',
          message: `"${r.name}" will be permanently deleted. This cannot be undone.`,
          confirmLabel: 'Delete',
          destructive: true,
        },
      })
      .afterClosed()
      .subscribe((confirmed) => {
        if (!confirmed) return;

        this.api.deleteRecipe(r.id).subscribe({
          next: () => {
            this.snackBar.open('Recipe deleted.', undefined, { duration: 2500 });
            this.router.navigate(['/profile', 'recipes']);
          },
          error: () =>
            this.snackBar.open('Could not delete recipe.', 'Dismiss', { duration: 4000 }),
        });
      });
  }
  protected share(): void {
    navigator.clipboard
      .writeText(location.href)
      .then(() => this.snackBar.open('Link copied.', undefined, { duration: 2500 }));
  }
  protected addToShoppingList(): void {
    const recipe = this.recipe();
    if (!recipe || !this.selectedIngredients().length) return;
    if (!this.auth.isLoggedIn()) {
      this.snackBar.open('Please sign in to use shopping lists.', 'Dismiss', { duration: 4000 });
      return;
    }
    this.dialog.open<RecipeShoppingDialog, RecipeShoppingDialogData, ShoppingList>(RecipeShoppingDialog, {
      width: '560px', maxWidth: '95vw',
      data: { recipeId: recipe.id, recipeName: recipe.name, portions: this.portions(),
        selection: this.ingredientSelection(), ingredients: this.selectedIngredients() },
    }).afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(list => {
      if (!list) return;
      this.snackBar.open(`Ingredients added to "${list.name}".`, 'View list', { duration: 6000 })
        .onAction().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(() => {
          void this.router.navigate(['/profile/shopping-lists', list.id]);
        });
    });
  }
}
