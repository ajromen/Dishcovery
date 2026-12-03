import { Component, computed, inject, signal } from '@angular/core';
import { RecipeCard, LikeToggle } from '../../../shared/ui/recipe-card/recipe-card';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { RecipeApi } from '../../../core/recipe/recipe-api';
import { MatSnackBar } from '@angular/material/snack-bar';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, of, switchMap } from 'rxjs';
import { Router } from '@angular/router';

@Component({
  imports: [
    RecipeCard,
    MatPaginatorModule,
    MatProgressBarModule,
    MatIconModule,
    MatButtonToggleModule,
  ],
  selector: 'app-history',
  templateUrl: './history.html',
})
export class History {
  protected readonly viewMode = signal<'grid' | 'list'>('grid');

  private readonly api = inject(RecipeApi);
  private readonly router = inject(Router);
  private readonly snackBar = inject(MatSnackBar);

  private readonly reload = signal(0);

  protected readonly pageIndex = signal(0);
  protected readonly pageSize = signal(6);

  protected readonly page = toSignal(
    toObservable(
      computed(() => ({
        page: this.pageIndex(),
        size: this.pageSize(),
        reload: this.reload(),
      })),
    ).pipe(
      switchMap(({ page, size }) =>
        this.api.getRecentlyViewed(page, size).pipe(catchError(() => of(null))),
      ),
    ),
  );

  protected onPage(e: PageEvent): void {
    if (e.pageSize !== this.pageSize()) {
      this.pageSize.set(e.pageSize);
      this.pageIndex.set(0);
    } else {
      this.pageIndex.set(e.pageIndex);
    }
  }

  protected onLike({ recipeId, liked }: LikeToggle): void {
    this.api.setLike(recipeId, liked).subscribe({
      error: () => this.snackBar.open('Could not update favorite.', 'Dismiss', { duration: 4000 }),
    });
  }

  protected onEdit(recipeId: string): void {
    this.router.navigate(['/recipe', recipeId, 'edit']);
  }

  protected onDelete(recipeId: string): void {
    this.api.deleteRecipe(recipeId).subscribe({
      next: () => {
        this.snackBar.open('Recipe deleted.', undefined, { duration: 2500 });
        this.reload.update((value) => value + 1);
      },
      error: () => this.snackBar.open('Could not delete recipe.', 'Dismiss', { duration: 4000 }),
    });
  }
}
