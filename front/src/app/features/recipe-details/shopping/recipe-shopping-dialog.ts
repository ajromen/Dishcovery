import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { RecipeIngredientSelection, ShoppingList, ShoppingListApi, shoppingError } from '../../../core/shopping/shopping-list-api';
import { RecipeIngredient } from '../../../core/recipe/recipe';

export interface RecipeShoppingDialogData {
  recipeId: string;
  recipeName: string;
  portions: number;
  selection: RecipeIngredientSelection;
  ingredients: RecipeIngredient[];
}

@Component({
  selector: 'app-recipe-shopping-dialog',
  imports: [ReactiveFormsModule, MatDialogModule, DecimalPipe],
  templateUrl: './recipe-shopping-dialog.html',
  styleUrl: './recipe-shopping-dialog.css',
})
export class RecipeShoppingDialog {
  protected readonly data = inject<RecipeShoppingDialogData>(MAT_DIALOG_DATA);
  private readonly api = inject(ShoppingListApi);
  private readonly dialogRef = inject<MatDialogRef<RecipeShoppingDialog, ShoppingList>>(MatDialogRef);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly lists = signal<ShoppingList[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly loadError = signal('');
  protected readonly error = signal('');
  protected readonly destination = signal<'existing' | 'new'>('existing');
  protected readonly listId = new FormControl<number | null>(null);
  protected readonly name = new FormControl(`${this.data.recipeName} ingredients`.slice(0, 255), {
    nonNullable: true, validators: [Validators.required, Validators.maxLength(255)],
  });
  protected readonly permanentlyActive = new FormControl(false, { nonNullable: true });
  protected readonly ready = computed(() => !this.saving() && !this.loading() && !this.loadError());

  constructor() { this.loadLists(); }

  protected loadLists(): void {
    if (this.loading()) return;
    this.loading.set(true); this.loadError.set('');
    this.api.list(false).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: lists => {
        this.lists.set(lists); this.listId.setValue(lists[0]?.id ?? null);
        this.destination.set(lists.length ? 'existing' : 'new'); this.loading.set(false);
      },
      error: error => { this.loading.set(false); this.loadError.set(shoppingError(error)); },
    });
  }

  protected save(): void {
    if (!this.ready()) return;
    const isNew = this.destination() === 'new';
    const listId = this.listId.value;
    const name = this.name.value.trim();
    if (isNew ? (!name || this.name.invalid) : (!listId || !this.lists().some(list => list.id === listId))) {
      this.error.set(isNew ? 'Enter a list name of up to 255 characters.' : 'Choose an active shopping list.'); return;
    }
    this.saving.set(true); this.error.set(''); this.dialogRef.disableClose = true;
    this.api.addFromRecipe({
      recipeId: this.data.recipeId,
      portions: this.data.portions,
      selection: this.data.selection,
      ...(this.data.selection === 'SELECTED' ? { recipeIngredientIds: this.data.ingredients.map(item => item.id) } : {}),
      ...(isNew ? { newList: { name, shoppingDate: null, shoppingTime: null, permanentlyActive: this.permanentlyActive.value } }
        : { listId: listId! }),
    }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: list => this.dialogRef.close(list),
      error: error => { this.saving.set(false); this.dialogRef.disableClose = false; this.error.set(shoppingError(error)); },
    });
  }
}
