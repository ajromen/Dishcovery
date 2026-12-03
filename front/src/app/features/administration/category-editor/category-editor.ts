import { ChangeDetectorRef, Component, inject, ViewChild } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormControl, FormGroup, FormGroupDirective, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatDividerModule } from '@angular/material/divider';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatListModule } from '@angular/material/list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatToolbarModule } from '@angular/material/toolbar';
import {
  AdministrationApi,
  AdditionRequest,
  AdminItemResponse,
  AdminItemRequest,
} from '../../../core/administration/administration-api';


interface CategorySettings {
  title: string;
  endpoint: string;
  hasTimeRequired: boolean;
  isAdditionRequests: boolean;
}

const CATEGORY_SETTINGS: Record<string, CategorySettings> = {
  allergens: {
    title: 'Allergens',
    endpoint: 'allergens',
    hasTimeRequired: false,
    isAdditionRequests: false,
  },
  diets: { title: 'Diets', endpoint: 'diets', hasTimeRequired: false, isAdditionRequests: false },
  'dish-types': {
    title: 'Dish types',
    endpoint: 'dish-types',
    hasTimeRequired: false,
    isAdditionRequests: false,
  },
  'ingredient-categories': {
    title: 'Ingredient categories',
    endpoint: 'ingredient-categories',
    hasTimeRequired: false,
    isAdditionRequests: false,
  },
  'meal-types': {
    title: 'Meal types',
    endpoint: 'meal-types',
    hasTimeRequired: false,
    isAdditionRequests: false,
  },
  'preparation-types': {
    title: 'Preparation types',
    endpoint: 'preparation-types',
    hasTimeRequired: true,
    isAdditionRequests: false,
  },
  'addition-requests': {
    title: 'Addition requests',
    endpoint: 'addition-requests',
    hasTimeRequired: false,
    isAdditionRequests: true,
  },
};

@Component({
  selector: 'app-category-editor',
  imports: [
    RouterLink,
    ReactiveFormsModule,
    MatButtonModule,
    MatCardModule,
    MatCheckboxModule,
    MatDividerModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatListModule,
    MatProgressSpinnerModule,
    MatToolbarModule,
  ],
  templateUrl: './category-editor.html',
  styleUrl: './category-editor.css',
})
export class CategoryEditor {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private api = inject(AdministrationApi);
  private changeDetector = inject(ChangeDetectorRef);

  categoryTitle = '';
  endpoint = '';
  hasTimeRequired = false;
  isAdditionRequests = false;
  isLoading = false;
  errorMessage = '';
  editingId: number | null = null;
  items: AdminItemResponse[] = [];
  additionRequests: AdditionRequest[] = [];
  @ViewChild(FormGroupDirective) private formDirective?: FormGroupDirective;

  readonly form = new FormGroup({
    name: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(200)],
    }),
    timeRequired: new FormControl(false, { nonNullable: true }),
  });

  constructor() {
    this.route.paramMap.subscribe((params) => this.openCategory(params.get('category')));
  }

  openCategory(categoryKey: string | null): void {
    let settings: CategorySettings | undefined;

    if (categoryKey !== null) {
      settings = CATEGORY_SETTINGS[categoryKey];
    }

    if (!settings) {
      this.router.navigate(['/admin']);
      return;
    }

    this.categoryTitle = settings.title;
    this.endpoint = settings.endpoint;
    this.hasTimeRequired = settings.hasTimeRequired;
    this.isAdditionRequests = settings.isAdditionRequests;
    this.cancelEdit();
    this.loadData();
  }

  loadData(): void {
    this.isLoading = true;
    this.errorMessage = '';

    if (this.isAdditionRequests) {
      this.api.getAdditionRequests().subscribe({
        next: (requests) => {
          this.additionRequests = requests;
          this.isLoading = false;
          this.changeDetector.detectChanges();
        },
        error: () => this.showLoadError(),
      });
      return;
    }

    this.api.getItems(this.endpoint).subscribe({
      next: (items) => {
        this.items = items;
        this.isLoading = false;
        this.changeDetector.detectChanges();
      },
      error: () => this.showLoadError(),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const item: AdminItemRequest = {
      name: this.form.controls.name.value,
      timeRequired: undefined,
    };
    if (this.hasTimeRequired) item.timeRequired = this.form.controls.timeRequired.value;

    let request;

    if (this.editingId === null) {
      request = this.api.createItem(this.endpoint, item);
    } else {
      request = this.api.updateItem(this.endpoint, this.editingId, item);
    }

    request.subscribe({
      next: () => {
        this.cancelEdit();
        this.loadData();
      },
      error: () => this.showSaveError(),
    });
  }

  edit(item: AdminItemResponse): void {
    this.editingId = item.id;
    this.form.setValue({ name: item.name, timeRequired: item.timeRequired === true });
  }

  cancelEdit(): void {
  this.editingId = null;
  const emptyForm = { name: '', timeRequired: false };

  if (this.formDirective) {
    this.formDirective.resetForm(emptyForm);
  } else {
    this.form.reset(emptyForm);
  }
}

  delete(item: AdminItemResponse): void {
    this.api.deleteItem(this.endpoint, item.id).subscribe({
      next: () => this.loadData(),
      error: () => this.showDeleteError(),
    });
  }

  reviewRequest(request: AdditionRequest, approved: boolean): void {
    let review;

    if (approved) {
      review = this.api.approveAdditionRequest(request.id);
    } else {
      review = this.api.rejectAdditionRequest(request.id);
    }

    review.subscribe({
      next: () => this.loadData(),
      error: () => this.showReviewError(),
    });
  }

  private showLoadError(): void {
    this.errorMessage = 'The data could not be loaded.';
    this.isLoading = false;
    this.changeDetector.detectChanges();
  }

  private showSaveError(): void {
    this.errorMessage = 'The change could not be saved.';
    this.changeDetector.detectChanges();
  }

  private showDeleteError(): void {
    this.errorMessage = 'The item could not be deleted.';
    this.changeDetector.detectChanges();
  }

  private showReviewError(): void {
    this.errorMessage = 'The request could not be updated.';
    this.changeDetector.detectChanges();
  }
}
