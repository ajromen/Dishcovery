import { Component, DestroyRef, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialog } from '@angular/material/dialog';
import { Subject, Subscription, catchError, of, startWith, switchMap, timer } from 'rxjs';
import { PantryApi, PantryEntry, PantryInput, pantryError } from '../../../core/pantry/pantry-api';
import { IngredientSuggestion } from '../../../core/recipe/ingredient-api';
import { CategoryApi } from '../../../core/category/category-api';
import { MeasuringUnitData } from '../../../core/category/category';
import { NotificationApi } from '../../../core/report/notification-api';
import { ConfirmDialog, ConfirmDialogData } from '../../../shared/ui/confirm-dialog/confirm-dialog';

@Component({
  imports: [ReactiveFormsModule, DatePipe, DecimalPipe],
  selector: 'app-pantry',
  styleUrl: './pantry.css',
  templateUrl: './pantry.html',
})
export class Pantry {
  private readonly api = inject(PantryApi);
  private readonly categories = inject(CategoryApi);
  private readonly notifications = inject(NotificationApi);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = inject(MatDialog);
  private readonly lookups = new Subject<string>();
  private readonly editor = viewChild<ElementRef<HTMLElement>>('editor');
  private listRequest?: Subscription;

  protected readonly entries = signal<PantryEntry[]>([]);
  protected readonly units = signal<MeasuringUnitData[]>([]);
  protected readonly suggestions = signal<IngredientSuggestion[]>([]);
  protected readonly selected = signal<IngredientSuggestion | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly deleting = signal<number | null>(null);
  protected readonly busy = computed(() => this.saving() || this.deleting() !== null);
  protected readonly editing = signal<number | null>(null);
  protected readonly listError = signal<string | null>(null);
  protected readonly formError = signal<string | null>(null);
  protected readonly unitsError = signal<string | null>(null);
  protected readonly lookupError = signal<string | null>(null);
  protected readonly lookupLoading = signal(false);
  protected readonly showSuggestions = signal(false);
  protected readonly message = signal<string | null>(null);
  protected readonly filter = signal('');
  protected readonly ingredientName = new FormControl('', { nonNullable: true });
  protected readonly visibleEntries = computed(() => {
    const query = this.filter().trim().toLowerCase();
    return this.entries().filter(entry => `${entry.ingredientName} ${entry.brand ?? ''}`.toLowerCase().includes(query));
  });
  protected readonly form = new FormGroup({
    ingredientId: new FormControl<number | null>(null, Validators.required),
    brand: new FormControl('', { nonNullable: true, validators: Validators.maxLength(200) }),
    quantity: new FormControl<number | null>(null, Validators.min(0)),
    unitId: new FormControl<number | null>(null),
    expiryDate: new FormControl('', { nonNullable: true }),
  });

  constructor() {
    this.destroyRef.onDestroy(() => this.listRequest?.unsubscribe());
    this.route.queryParamMap.pipe(takeUntilDestroyed()).subscribe(() => this.load());
    this.loadUnits();
    this.ingredientName.valueChanges.pipe(takeUntilDestroyed()).subscribe(name => {
      this.selected.set(null);
      this.form.controls.ingredientId.setValue(null);
      this.showSuggestions.set(true);
      this.lookups.next(name);
    });
    this.lookups.pipe(
      startWith(''),
      switchMap(name => {
        this.lookupLoading.set(true);
        this.lookupError.set(null);
        return timer(200).pipe(switchMap(() => this.api.ingredients(name)), catchError(() => {
          this.lookupError.set('Could not load ingredients. Try again.');
          return of([]);
        }));
      }),
      takeUntilDestroyed(),
    ).subscribe(items => { this.suggestions.set(items); this.lookupLoading.set(false); });
  }

  protected load(): void {
    this.listRequest?.unsubscribe();
    this.loading.set(true);
    this.listError.set(null);
    this.listRequest = this.api.list().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: entries => { this.entries.set(entries); this.loading.set(false); },
      error: error => { this.listError.set(pantryError(error, 'Could not load your pantry.')); this.loading.set(false); },
    });
  }

  protected loadUnits(): void {
    this.unitsError.set(null);
    this.categories.getMeasuringUnits().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: units => this.units.set(units),
      error: () => this.unitsError.set('Could not load measuring units.'),
    });
  }

  protected openIngredients(): void {
    this.showSuggestions.set(true);
    this.lookups.next(this.ingredientName.value);
  }

  protected choose(item: IngredientSuggestion): void {
    this.selected.set(item);
    this.form.controls.ingredientId.setValue(item.id);
    this.form.controls.brand.setValue(item.brand ?? '');
    this.ingredientName.setValue(item.name, { emitEvent: false });
    this.showSuggestions.set(false);
    this.formError.set(null);
  }

  protected edit(entry: PantryEntry): void {
    this.editing.set(entry.id);
    this.selected.set({ id: entry.ingredientId, name: entry.ingredientName });
    this.ingredientName.setValue(entry.ingredientName, { emitEvent: false });
    this.form.reset({ ingredientId: entry.ingredientId, brand: entry.brand ?? '', quantity: entry.quantity,
      unitId: entry.unitId, expiryDate: entry.expiryDate ?? '' });
    this.showSuggestions.set(false);
    this.formError.set(null);
    this.message.set(null);
    this.editor()?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  protected cancel(): void {
    this.editing.set(null);
    this.selected.set(null);
    this.ingredientName.reset('', { emitEvent: false });
    this.form.reset({ ingredientId: null, brand: '', quantity: null, unitId: null, expiryDate: '' });
    this.showSuggestions.set(false);
    this.formError.set(null);
  }

  protected save(): void {
    if (this.busy()) return;
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    if (!this.selected() || !value.ingredientId || this.form.invalid
      || (value.quantity !== null && !Number.isFinite(value.quantity))) {
      this.formError.set('Choose an ingredient from the list. Brand may contain up to 200 characters and quantity must be non-negative.');
      return;
    }
    const input: PantryInput = { ingredientId: value.ingredientId, brand: value.brand.trim() || null,
      quantity: value.quantity, unitId: value.unitId, expiryDate: value.expiryDate || null };
    const id = this.editing();
    this.saving.set(true);
    this.formError.set(null);
    this.message.set(null);
    const request = id === null ? this.api.add(input) : this.api.update(id, input);
    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false); this.cancel(); this.load(); this.notifications.refresh();
        this.message.set(id === null ? 'Ingredient added to your pantry.' : 'Pantry entry updated.');
      },
      error: error => { this.saving.set(false); this.formError.set(pantryError(error, 'Could not save the entry. Your changes have been kept.')); },
    });
  }

  protected remove(entry: PantryEntry): void {
    this.dialog.open<ConfirmDialog, ConfirmDialogData, boolean>(ConfirmDialog, {
      width: '420px',
      data: { title: 'Remove pantry entry?', message: `Remove ${entry.ingredientName} from your pantry?`, confirmLabel: 'Remove', destructive: true },
    }).afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => {
      if (!confirmed || this.busy()) return;
      this.deleting.set(entry.id);
      this.listError.set(null);
      this.api.remove(entry.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          this.deleting.set(null);
          if (this.editing() === entry.id) this.cancel();
          this.load(); this.message.set('Pantry entry removed.');
        },
        error: error => { this.deleting.set(null); this.listError.set(pantryError(error, 'Could not remove the entry.')); },
      });
    });
  }

  protected expiryDays(date: string | null): number | null {
    if (!date) return null;
    const [year, month, day] = date.split('-').map(Number);
    const now = new Date();
    return Math.round((Date.UTC(year, month - 1, day) - Date.UTC(now.getFullYear(), now.getMonth(), now.getDate())) / 86400000);
  }
}
