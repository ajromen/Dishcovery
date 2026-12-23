import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ShoppingListApi, ShoppingList, shoppingError } from '../../../core/shopping/shopping-list-api';

@Component({
  selector: 'app-shopping-lists',
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './shopping-lists.html',
  styleUrls: ['./shopping-shared.css', './shopping-lists.css'],
})
export class ShoppingLists {
  private readonly api = inject(ShoppingListApi);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly lists = signal<ShoppingList[]>([]);
  protected readonly archived = signal(false);
  protected readonly visible = computed(() => this.lists().filter(list => list.archived === this.archived()));
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly formError = signal('');
  protected readonly form = new FormGroup({
    name: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(255)] }),
    shoppingDate: new FormControl('', { nonNullable: true }),
    shoppingTime: new FormControl('', { nonNullable: true }),
    permanentlyActive: new FormControl(false, { nonNullable: true }),
  });
  constructor() { this.load(); }
  protected load(): void {
    if (this.loading()) return;
    this.loading.set(true); this.error.set('');
    this.api.list().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: lists => { this.lists.set(lists); this.loading.set(false); },
      error: error => { this.error.set(shoppingError(error)); this.loading.set(false); },
    });
  }
  protected bought(list: ShoppingList): number { return list.items.filter(item => item.bought).length; }
  protected create(): void {
    if (this.saving()) return;
    const value = this.form.getRawValue();
    this.form.markAllAsTouched();
    if (this.form.invalid || !value.name.trim() || (value.shoppingTime && !value.shoppingDate)) {
      this.formError.set('Enter a list name (up to 255 characters). A reminder time also requires a date.'); return;
    }
    this.saving.set(true); this.formError.set('');
    this.api.create({ ...value, name: value.name.trim(), shoppingDate: value.shoppingDate || null,
      shoppingTime: value.shoppingTime || null }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: list => { this.saving.set(false); void this.router.navigate(['/profile/shopping-lists', list.id]); },
      error: error => { this.saving.set(false); this.formError.set(shoppingError(error)); },
    });
  }
}
