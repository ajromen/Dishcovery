import { Component, DestroyRef, inject, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, ParamMap, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { Subject, catchError, combineLatest, distinctUntilChanged, map, of, startWith, switchMap, tap, timer } from 'rxjs';
import { RecipeApi } from '../../core/recipe/recipe-api';
import { IngredientApi, IngredientSuggestion } from '../../core/recipe/ingredient-api';
import { RecipePage } from '../../core/recipe/recipe';
import { PreparationTimeUnit, RecipeSearchRequest, SearchFilterOptions } from '../../core/recipe/recipe-search';
import { RecipeCard } from '../../shared/ui/recipe-card/recipe-card';

type IngredientMode = 'any' | 'manual' | 'pantry';

@Component({
  selector: 'app-recipe-search',
  imports: [ReactiveFormsModule, RouterLink, RecipeCard, MatFormFieldModule, MatSelectModule],
  templateUrl: './recipe-search.html',
  styleUrl: './recipe-search.css',
})
export class RecipeSearch {
  private readonly api = inject(RecipeApi);
  private readonly ingredientApi = inject(IngredientApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly ingredientQueries = new Subject<string>();
  private readonly reload = new Subject<void>();

  protected readonly filters = signal<SearchFilterOptions | null>(null);
  protected readonly filtersError = signal<string | null>(null);
  protected readonly result = signal<RecipePage | null>(null);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly validationError = signal<string | null>(null);
  protected readonly selectedIngredients = signal<IngredientSuggestion[]>([]);
  protected readonly suggestions = signal<IngredientSuggestion[]>([]);
  protected readonly ingredientError = signal<string | null>(null);
  protected readonly ingredientsLoading = signal(false);
  protected readonly ingredientQuery = signal('');
  protected readonly ingredientMode = signal<IngredientMode>('any');

  protected readonly form = new FormGroup({
    name: new FormControl('', { nonNullable: true }),
    dishTypeIds: new FormControl<number[]>([], { nonNullable: true }),
    dietIds: new FormControl<number[]>([], { nonNullable: true }),
    mealTypeIds: new FormControl<number[]>([], { nonNullable: true }),
    preparationTypeIds: new FormControl<number[]>([], { nonNullable: true }),
    excludedAllergenIds: new FormControl<number[]>([], { nonNullable: true }),
    minPrepTime: new FormControl<number | null>(null, Validators.min(0)),
    maxPrepTime: new FormControl<number | null>(null, Validators.min(0)),
    minPrepTimeUnit: new FormControl<PreparationTimeUnit>('MINUTES', { nonNullable: true }),
    maxPrepTimeUnit: new FormControl<PreparationTimeUnit>('MINUTES', { nonNullable: true }),
    mode: new FormControl<IngredientMode>('any', { nonNullable: true }),
    maxMissingIngredients: new FormControl(0, { nonNullable: true, validators: Validators.min(0) }),
  });

  constructor() {
    this.loadFilters();
    this.form.controls.mode.valueChanges.pipe(takeUntilDestroyed()).subscribe(mode => {
      this.ingredientMode.set(mode);
      this.ingredientQueries.next('');
      this.ingredientQuery.set('');
    });

    this.ingredientQueries.pipe(
      map(query => query.trim()),
      distinctUntilChanged(),
      switchMap(query => {
        if (query.trim().length < 2) {
          this.ingredientsLoading.set(false);
          return of([]);
        }
        this.ingredientsLoading.set(true);
        this.ingredientError.set(null);
        return timer(250).pipe(switchMap(() => this.ingredientApi.search(query)), catchError(() => {
          this.ingredientError.set('Could not load ingredients. Try again.');
          return of([]);
        }));
      }),
      takeUntilDestroyed(),
    ).subscribe(items => {
      this.suggestions.set(items);
      this.ingredientsLoading.set(false);
    });

    combineLatest([this.route.queryParamMap, this.reload.pipe(startWith(undefined))]).pipe(
      map(([params]) => this.readRequest(params)),
      tap(() => {
        this.loading.set(true);
        this.error.set(null);
        this.result.set(null);
        this.validationError.set(null);
      }),
      switchMap(request => this.api.search(request).pipe(catchError((error: HttpErrorResponse) => {
        this.error.set(error.status === 401
          ? 'Your session has expired. Please sign in again.'
          : 'Could not load recipes. Please try again.');
        return of(null);
      }))),
      takeUntilDestroyed(),
    ).subscribe(page => {
      this.result.set(page);
      this.loading.set(false);
    });
  }

  protected loadFilters(): void {
    this.filtersError.set(null);
    this.api.getSearchFilters().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: filters => this.filters.set(filters),
      error: () => this.filtersError.set('Could not load filters.'),
    });
  }

  protected search(): void {
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    const min = this.minutes(value.minPrepTime, value.minPrepTimeUnit);
    const max = this.minutes(value.maxPrepTime, value.maxPrepTimeUnit);
    if (this.form.invalid || (min !== null && (!Number.isSafeInteger(min) || min > 2147483647))
      || (max !== null && (!Number.isSafeInteger(max) || max > 2147483647))
      || !Number.isSafeInteger(value.maxMissingIngredients)) {
      this.validationError.set('Use non-negative whole numbers for time and missing ingredients.');
      return;
    }
    if (min !== null && max !== null && min > max) {
      this.validationError.set('Minimum preparation time cannot exceed maximum preparation time.');
      return;
    }
    this.validationError.set(null);
    this.navigate(0);
  }

  protected reset(): void {
    void this.router.navigate(['/search']).then(navigated => {
      if (!navigated) this.reload.next();
    });
  }

  protected changePage(page: number): void {
    const current = this.result();
    if (!current || this.loading() || page < 0 || page >= current.totalPages) return;
    // Pagination always uses the applied filters, not unsubmitted edits.
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { ...this.route.snapshot.queryParams, page: page || null },
    });
  }

  protected retry(): void {
    this.reload.next();
  }

  protected findIngredients(value: string): void {
    this.ingredientQuery.set(value);
    this.suggestions.set([]);
    this.ingredientQueries.next(value);
  }

  protected selectIngredient(item: IngredientSuggestion): void {
    this.selectedIngredients.update(items => items.some(existing => existing.id === item.id) ? items : [...items, item]);
    this.findIngredients('');
  }

  protected removeIngredient(id: number): void {
    this.selectedIngredients.update(items => items.filter(item => item.id !== id));
  }

  protected isSelected(id: number): boolean {
    return this.selectedIngredients().some(item => item.id === id);
  }

  private minutes(value: number | null, unit: PreparationTimeUnit): number | null {
    return value === null ? null : value * (unit === 'HOURS' ? 60 : 1);
  }

  private navigate(page: number): void {
    const value = this.form.getRawValue();
    void this.router.navigate(['/search'], { queryParams: {
      q: value.name.trim() || null,
      dishType: value.dishTypeIds,
      diet: value.dietIds,
      mealType: value.mealTypeIds,
      preparationType: value.preparationTypeIds,
      allergen: value.excludedAllergenIds,
      minTime: value.minPrepTime,
      maxTime: value.maxPrepTime,
      minUnit: value.minPrepTimeUnit === 'HOURS' ? 'HOURS' : null,
      maxUnit: value.maxPrepTimeUnit === 'HOURS' ? 'HOURS' : null,
      mode: value.mode === 'any' ? null : value.mode,
      ingredient: value.mode === 'manual' ? this.selectedIngredients().map(item => item.id) : [],
      ingredientName: value.mode === 'manual' ? this.selectedIngredients().map(item => item.name) : [],
      maxMissing: value.mode === 'any' ? null : value.maxMissingIngredients,
      page: page || null,
    }}).then(navigated => {
      if (!navigated) this.reload.next();
    });
  }

  private readRequest(params: ParamMap): RecipeSearchRequest {
    const ids = (key: string) => [...new Set(params.getAll(key).flatMap(value => value.split(','))
      .map(Number).filter(id => Number.isSafeInteger(id) && id > 0))];
    const integer = (key: string, fallback: number | null): number | null => {
      const raw = params.get(key);
      if (raw === null || raw.trim() === '') return fallback;
      const value = Number(raw);
      return Number.isSafeInteger(value) && value >= 0 && value <= 2147483647 ? value : fallback;
    };
    const mode: IngredientMode = params.get('mode') === 'pantry' ? 'pantry'
      : params.get('mode') === 'manual' ? 'manual' : 'any';
    const request: RecipeSearchRequest = {
      name: params.get('q') ?? '',
      dishTypeIds: ids('dishType'), dietIds: ids('diet'), mealTypeIds: ids('mealType'),
      preparationTypeIds: ids('preparationType'), excludedAllergenIds: ids('allergen'),
      minPrepTime: integer('minTime', null), maxPrepTime: integer('maxTime', null),
      minPrepTimeUnit: params.get('minUnit') === 'HOURS' ? 'HOURS' : 'MINUTES',
      maxPrepTimeUnit: params.get('maxUnit') === 'HOURS' ? 'HOURS' : 'MINUTES',
      usePantry: mode === 'pantry',
      availableIngredientIds: mode === 'manual' ? ids('ingredient') : null,
      maxMissingIngredients: integer('maxMissing', 0) ?? 0,
      page: Math.min(integer('page', 0) ?? 0, 1000000), size: 12,
    };
    this.form.reset({ ...request, mode }, { emitEvent: false });
    this.ingredientMode.set(mode);
    const names = params.getAll('ingredientName');
    this.selectedIngredients.set((request.availableIngredientIds ?? []).map((id, index) => ({
      id, name: names[index] || `Ingredient #${id}`,
    })));
    this.suggestions.set([]);
    this.ingredientQuery.set('');
    this.ingredientQueries.next('');
    return request;
  }
}
