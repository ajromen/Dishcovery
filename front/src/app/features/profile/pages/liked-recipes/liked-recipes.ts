import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { RecipeCard } from '../../../../shared/ui/recipe-card/recipe-card';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonToggleModule } from '@angular/material/button-toggle';
import { RecipeApi } from '../../../../core/recipe/recipe-api';
import { Auth } from '../../../../core/auth/auth';
import { ActivatedRoute } from '@angular/router';
import { MatSnackBar } from '@angular/material/snack-bar';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, combineLatest, map, of, switchMap } from 'rxjs';
import { LikeToggle } from '../../../../shared/ui/recipe-card/recipe-card-data';

@Component({
  imports: [
    RecipeCard,
    MatPaginatorModule,
    MatProgressBarModule,
    MatIconModule,
    MatButtonToggleModule,
  ],
  selector: 'app-liked-recipes',
  styleUrl: './liked-recipes.css',
  templateUrl: './liked-recipes.html',
})
export class LikedRecipes {
  protected readonly viewMode = signal<'grid' | 'list'>('grid');
  private readonly api = inject(RecipeApi);
  private readonly auth = inject(Auth);
  private readonly route = inject(ActivatedRoute);
  private readonly snackBar = inject(MatSnackBar);

  private readonly userId = toSignal(
    combineLatest(this.route.pathFromRoot.map((r) => r.paramMap)).pipe(
      map((maps) => maps.map((m) => m.get('id')).find(Boolean) ?? this.auth.currentUserId()),
    ),
    { initialValue: this.auth.currentUserId() },
  );

  protected readonly pageIndex = linkedSignal({ source: this.userId, computation: () => 0 });
  protected readonly pageSize = signal(6);

  protected readonly page = toSignal(
    toObservable(computed(() => ({ page: this.pageIndex(), size: this.pageSize() }))).pipe(
      switchMap(({ page, size }) =>
        this.api.likedByCurrentUser(page, size).pipe(catchError(() => of(null))),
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
}
