import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar } from '@angular/material/snack-bar';
import { catchError, combineLatest, map, of, switchMap } from 'rxjs';
import { Auth } from '../../../../core/auth/auth';
import { RecipeApi } from '../../../../core/recipe/recipe-api';
import { RecipeCard } from '../../../../shared/ui/recipe-card/recipe-card';
import { LikeToggle } from '../../../../shared/ui/recipe-card/recipe-card-data';
import { MatButtonToggleModule } from '@angular/material/button-toggle';

@Component({
  imports: [
    RecipeCard,
    MatPaginatorModule,
    MatProgressBarModule,
    MatIconModule,
    MatButtonToggleModule,
  ],
  selector: 'app-recipes',
  styleUrl: './recipes.css',
  templateUrl: './recipes.html',
})
export class Recipes {
  protected readonly viewMode = signal<'grid' | 'list'>('grid');
  private readonly api = inject(RecipeApi);
  private readonly auth = inject(Auth);
  private readonly route = inject(ActivatedRoute);
  private readonly snackBar = inject(MatSnackBar);

  // /users/:id -> that user, /profile -> logged-in user
  private readonly userId = toSignal(
    combineLatest(this.route.pathFromRoot.map((r) => r.paramMap)).pipe(
      map((maps) => maps.map((m) => m.get('id')).find(Boolean) ?? this.auth.currentUserId()),
    ),
    { initialValue: this.auth.currentUserId() },
  );

  protected readonly pageIndex = linkedSignal({ source: this.userId, computation: () => 0 });
  protected readonly pageSize = signal(6);

  // undefined = loading, null = failed
  protected readonly page = toSignal(
    toObservable(
      computed(() => ({ id: this.userId()!, page: this.pageIndex(), size: this.pageSize() })),
    ).pipe(
      switchMap(({ id, page, size }) =>
        this.api.byUser(id, page, size).pipe(catchError(() => of(null))),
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
