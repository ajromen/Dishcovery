import { Component, DestroyRef, ElementRef, computed, inject, signal, viewChild } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialog } from '@angular/material/dialog';
import { Observable, Subscription, catchError, of, switchMap, timer } from 'rxjs';
import { ShoppingListApi, ShoppingList, ShoppingListItem, ShoppingListInput, shoppingError } from '../../../core/shopping/shopping-list-api';
import { PantryApi } from '../../../core/pantry/pantry-api';
import { IngredientSuggestion } from '../../../core/recipe/ingredient-api';
import { CategoryApi } from '../../../core/category/category-api';
import { MeasuringUnitData } from '../../../core/category/category';
import { ConfirmDialog, ConfirmDialogData } from '../../../shared/ui/confirm-dialog/confirm-dialog';

@Component({
  selector: 'app-shopping-list-details',
  imports: [ReactiveFormsModule, RouterLink, DatePipe, DecimalPipe],
  templateUrl: './shopping-list-details.html',
  styleUrls: ['./shopping-shared.css', './shopping-list-details.css'],
})
export class ShoppingListDetails {
  private readonly api = inject(ShoppingListApi);
  private readonly pantry = inject(PantryApi);
  private readonly categories = inject(CategoryApi);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly dialog = inject(MatDialog);
  protected readonly list = signal<ShoppingList | null>(null);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly message = signal('');
  protected readonly editingDetails = signal(false);
  protected readonly copying = signal(false);
  protected readonly editingItem = signal<number | null>(null);
  protected readonly units = signal<MeasuringUnitData[]>([]);
  protected readonly unitsError = signal('');
  protected readonly suggestions = signal<IngredientSuggestion[]>([]);
  protected readonly lookupError = signal('');
  protected readonly lookupLoading = signal(false);
  protected readonly showSuggestions = signal(false);
  protected readonly selected = signal<IngredientSuggestion | null>(null);
  protected readonly ingredientName = new FormControl('', { nonNullable: true });
  protected readonly boughtCount = computed(() => this.list()?.items.filter(item => item.bought).length ?? 0);
  protected readonly detailsForm = new FormGroup({
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(255)] }),
    shoppingDate: new FormControl('', { nonNullable: true }),
    shoppingTime: new FormControl('', { nonNullable: true }),
    permanentlyActive: new FormControl(false, { nonNullable: true }),
  });
  protected readonly itemForm = new FormGroup({
    quantity: new FormControl<number | null>(1, [Validators.required, Validators.min(Number.MIN_VALUE)]),
    unitId: new FormControl<number | null>(null, Validators.required),
  });
  private listId = 0;
  private loadRequest?: Subscription;
  private mutationRequest?: Subscription;
  private readonly itemEditor = viewChild<ElementRef<HTMLElement>>('itemEditor');

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe(params => {
      this.loadRequest?.unsubscribe(); this.mutationRequest?.unsubscribe();
      this.loading.set(false); this.saving.set(false); this.message.set(''); this.copying.set(false); this.editingDetails.set(false);
      this.listId = Number(params.get('listId'));
      this.load();
    });
    this.loadUnits();
    this.ingredientName.valueChanges.pipe(
      switchMap(name => {
        this.selected.set(null); this.showSuggestions.set(true); this.lookupError.set(''); this.lookupLoading.set(true);
        return timer(200).pipe(switchMap(() => this.pantry.ingredients(name)), catchError(() => {
          this.lookupError.set('Could not load ingredients. Try again.'); return of([]);
        }));
      }), takeUntilDestroyed(),
    ).subscribe(items => { this.suggestions.set(items); this.lookupLoading.set(false); });
  }

  protected load(): void {
    if (this.loading() || this.saving()) return;
    if (!Number.isSafeInteger(this.listId) || this.listId < 1) { this.error.set('Invalid shopping list.'); return; }
    this.loading.set(true); this.error.set(''); this.list.set(null);
    this.loadRequest = this.api.get(this.listId).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: list => { this.list.set(list); this.loading.set(false); this.cancelItem(); this.editingDetails.set(false); this.copying.set(false); },
      error: error => { this.error.set(shoppingError(error)); this.loading.set(false); },
    });
  }
  protected loadUnits(): void {
    this.unitsError.set('');
    this.categories.getMeasuringUnits().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: units => this.units.set(units), error: () => this.unitsError.set('Could not load measuring units.'),
    });
  }
  protected openIngredients(): void {
    this.showSuggestions.set(true);
    // Emitting the current value also supports retrying a failed lookup.
    this.ingredientName.setValue(this.ingredientName.value);
  }
  protected choose(ingredient: IngredientSuggestion): void {
    this.selected.set(ingredient);
    this.ingredientName.setValue(ingredient.name, { emitEvent: false });
    this.showSuggestions.set(false);
  }
  protected editDetails(): void {
    const list = this.list(); if (!list || list.archived || this.saving()) return;
    this.detailsForm.reset({ name: list.name, shoppingDate: list.shoppingDate ?? '',
      shoppingTime: list.shoppingTime?.slice(0, 5) ?? '', permanentlyActive: list.permanentlyActive });
    this.copying.set(false); this.editingDetails.set(true); this.error.set(''); this.message.set('');
  }
  protected startCopy(): void {
    const list = this.list();
    if (!list?.archived || this.saving()) return;
    this.detailsForm.reset({ name: `${list.name.slice(0, 248)} (copy)`, shoppingDate: '', shoppingTime: '',
      permanentlyActive: list.permanentlyActive });
    this.editingDetails.set(false); this.copying.set(true); this.error.set(''); this.message.set('');
  }
  protected cancelDetails(): void {
    this.editingDetails.set(false); this.copying.set(false);
  }
  protected saveDetails(): void {
    if (this.saving()) return;
    const value = this.detailsForm.getRawValue(); this.detailsForm.markAllAsTouched();
    if (this.detailsForm.invalid || !value.name.trim() || (value.shoppingTime && !value.shoppingDate)) {
      this.error.set('Enter a list name (up to 255 characters). A reminder time also requires a date.'); return;
    }
    const input: ShoppingListInput = { ...value, name: value.name.trim(),
      shoppingDate: value.shoppingDate || null, shoppingTime: value.shoppingTime || null };
    if (this.copying()) {
      this.saving.set(true); this.error.set(''); this.message.set('');
      this.mutationRequest = this.api.copy(this.listId, input).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: copy => {
          this.saving.set(false); this.copying.set(false);
          void this.router.navigate(['/profile/shopping-lists', copy.id]).then(navigated => {
            if (navigated && !this.destroyRef.destroyed) this.message.set('New shopping list created from the archive.');
          });
        },
        error: error => { this.saving.set(false); this.error.set(shoppingError(error)); },
      });
    } else {
      this.mutate(this.api.update(this.listId, input), 'List updated.', () => this.cancelDetails());
    }
  }
  protected reactivate(): void {
    this.confirm({ title: 'Reactivate shopping list?',
      message: 'This list will become active. All items will be marked as not bought and the old shopping date and reminder time will be cleared.',
      confirmLabel: 'Reactivate' },
      () => this.mutate(this.api.reactivate(this.listId), 'Items reset for a new shopping trip.', () => this.cancelDetails()));
  }
  protected editItem(item: ShoppingListItem): void {
    if (this.saving()) return;
    this.editingItem.set(item.id); this.selected.set({ id: item.ingredientId, name: item.ingredientName });
    this.ingredientName.setValue(item.ingredientName, { emitEvent: false });
    this.itemForm.reset({ quantity: item.quantity, unitId: item.unitId });
    this.showSuggestions.set(false); this.error.set(''); this.message.set('');
    this.itemEditor()?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }
  protected cancelItem(): void {
    this.editingItem.set(null); this.selected.set(null);
    this.ingredientName.reset('', { emitEvent: false });
    this.itemForm.reset({ quantity: 1, unitId: null }); this.showSuggestions.set(false);
  }
  protected saveItem(): void {
    if (this.saving()) return;
    this.itemForm.markAllAsTouched();
    const { quantity, unitId } = this.itemForm.getRawValue(); const ingredient = this.selected();
    if (this.itemForm.invalid || quantity === null || !Number.isFinite(quantity) || quantity <= 0 || !unitId || !ingredient) {
      this.error.set('Choose an ingredient and measuring unit, and enter a quantity greater than zero.'); return;
    }
    const itemId = this.editingItem();
    const request = itemId === null
      ? this.api.addItem(this.listId, { ingredientId: ingredient.id, quantity, unitId })
      : this.api.updateItem(this.listId, itemId, { quantity, unitId });
    this.mutate(request, itemId === null ? 'Ingredient added.' : 'Ingredient updated.', () => this.cancelItem());
  }
  protected toggle(item: ShoppingListItem): void {
    this.mutate(this.api.setBought(this.listId, item.id, !item.bought), item.bought ? 'Purchase undone.' : 'Ingredient marked as bought.');
  }
  protected buyAll(): void {
    this.confirm({ title: 'Mark all items as bought?', message: 'All ingredients will be marked as bought. Unless kept permanently active, this list will move to the archive.', confirmLabel: 'Mark all bought' },
      () => this.mutate(this.api.buyAll(this.listId), 'All ingredients marked as bought.'));
  }
  protected remove(item: ShoppingListItem): void {
    this.confirm({ title: 'Remove ingredient?', message: `Remove ${item.ingredientName} from this shopping list?`, confirmLabel: 'Remove', destructive: true },
      () => this.mutate(this.api.removeItem(this.listId, item.id), 'Ingredient removed.', () => {
        if (this.editingItem() === item.id) this.cancelItem();
      }));
  }
  protected archive(): void {
    this.confirm({ title: 'Archive shopping list?', message: 'The list will move out of your active lists. Its ingredients will be kept.', confirmLabel: 'Archive' },
      () => this.mutate(this.api.archive(this.listId), 'List archived.'));
  }
  private confirm(data: ConfirmDialogData, action: () => void): void {
    if (this.saving()) return;
    const listId = this.listId;
    this.dialog.open<ConfirmDialog, ConfirmDialogData, boolean>(ConfirmDialog, { width: '420px', data })
      .afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => { if (confirmed && !this.saving() && listId === this.listId) action(); });
  }
  private mutate(request: Observable<ShoppingList>, message: string, after?: () => void): void {
    if (this.saving()) return;
    this.saving.set(true); this.error.set(''); this.message.set('');
    this.mutationRequest = request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: list => {
        const wasArchived = this.list()?.archived;
        this.list.set(list); this.saving.set(false); after?.();
        if (list.archived) { this.editingDetails.set(false); this.cancelItem(); }
        this.message.set(!wasArchived && list.archived ? `${message} This list is now archived.`
          : wasArchived && !list.archived ? `${message} This list is active again.` : message);
      },
      error: error => { this.saving.set(false); this.error.set(shoppingError(error)); },
    });
  }
}
