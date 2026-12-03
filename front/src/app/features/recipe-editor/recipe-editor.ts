import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  AbstractControl,
  FormArray,
  FormControl,
  FormGroup,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectModule } from '@angular/material/select';
import { MatSnackBar } from '@angular/material/snack-bar';
import {
  debounceTime,
  distinctUntilChanged,
  filter,
  finalize,
  forkJoin,
  of,
  switchMap,
  tap,
} from 'rxjs';
import { Auth } from '../../core/auth/auth';
import { CategoryApi } from '../../core/category/category-api';
import {
  CategoryOption,
  CategoryRequestType,
  MeasuringUnitData,
  PreparationTypeData,
} from '../../core/category/category';
import { ImageApi } from '../../core/image/image-api';
import {
  DEFAULT_IMAGE_CONSTRAINTS,
  imageAccept,
  validateImage,
} from '../../core/image/image-validation';
import { LocationApi } from '../../core/location/location-api';
import { RecipeApi } from '../../core/recipe/recipe-api';
import { IngredientApi, IngredientSuggestion } from '../../core/recipe/ingredient-api';
import {
  RecipeDetailsData,
  RecipeIngredientInput,
  RecipeNamedRef,
  RecipeStep,
  RecipeStepInput,
  RecipeUpsertData,
  TagKind,
} from '../../core/recipe/recipe';
import { SelectInput } from '../../shared/ui/select-input/select-input';
import {
  CategoryRequestDialog,
  CategoryRequestDialogData,
} from '../category-request-dialog/category-request-dialog';

interface EditorImage {
  id: string;
  url: string;
}

type IngredientGroup = FormGroup<{
  name: FormControl<string>;
  brand: FormControl<string>;
  quantity: FormControl<number | null>;
  unitId: FormControl<number | null>;
}>;

type StepGroup = FormGroup<{
  title: FormControl<string>;
  description: FormControl<string>;
  preparationTypeId: FormControl<number | null>;
  duration: FormControl<number | null>;
  photos: FormControl<EditorImage[]>;
}>;

const MAX_IMAGES = 10;
const MAX_STEP_PHOTOS = 5;

@Component({
  selector: 'app-recipe-editor',
  imports: [
    ReactiveFormsModule,
    RouterLink,
    MatAutocompleteModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    MatSelectModule,
    SelectInput,
  ],
  templateUrl: './recipe-editor.html',
})
export class RecipeEditor {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly auth = inject(Auth);
  private readonly recipeApi = inject(RecipeApi);
  private readonly categoryApi = inject(CategoryApi);
  private readonly ingredientApi = inject(IngredientApi);
  private readonly dialog = inject(MatDialog);
  private readonly imageApi = inject(ImageApi);
  private readonly locationApi = inject(LocationApi);
  private readonly snackBar = inject(MatSnackBar);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly maxImages = MAX_IMAGES;
  protected readonly maxStepPhotos = MAX_STEP_PHOTOS;
  protected readonly accept = imageAccept(DEFAULT_IMAGE_CONSTRAINTS);
  protected readonly recipeId = this.route.snapshot.paramMap.get('id');
  protected readonly isEdit = this.recipeId !== null;
  private readonly remixOfId = this.route.snapshot.queryParamMap.get('remixOf');

  protected readonly dishTypes = signal<CategoryOption[]>([]);
  protected readonly mealTypes = signal<CategoryOption[]>([]);
  protected readonly diets = signal<CategoryOption[]>([]);
  protected readonly preparationTypes = signal<PreparationTypeData[]>([]);
  protected readonly measuringUnits = signal<MeasuringUnitData[]>([]);
  protected readonly images = signal<EditorImage[]>([]);
  protected readonly coverId = signal<string | null>(null);
  protected readonly uploading = signal(0);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly forbidden = signal(false);
  protected readonly originalRecipe = signal<RecipeNamedRef | null>(null);
  protected readonly error = signal<string | null>(null);

  protected readonly countries = signal<string[]>([]);
  protected readonly regions = signal<string[]>([]);
  protected readonly cities = signal<string[]>([]);

  protected readonly ingredients = this.fb.array<IngredientGroup>([]);
  protected readonly ingredientSuggestionsByIndex = signal<Record<number, IngredientSuggestion[]>>(
    {},
  );
  protected readonly steps = this.fb.array<StepGroup>([]);

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', [Validators.maxLength(4000)]],
    prepVideo: ['', [Validators.maxLength(500)]],
    dishTypeId: this.fb.control<number | null>(null, Validators.required),
    mealTypeIds: this.fb.control<number[]>([]),
    dietIds: this.fb.control<number[]>([]),
    // Kept hidden in the editor so existing recipes retain their prep time.
    prepTime: this.fb.control<number | null>(null, Validators.min(0)),
    portions: [1, [Validators.required, Validators.min(1), Validators.max(1000)]],
    country: this.fb.control<string | null>(null),
    region: this.fb.control<string | null>({ value: null, disabled: true }),
    city: this.fb.control<string | null>({ value: null, disabled: true }),
    modifyDescription: ['', [Validators.maxLength(2000)]],
    ingredients: this.ingredients,
    steps: this.steps,
  });

  constructor() {
    this.initLocationCascade();
    this.load();
  }

  protected addIngredient(): void {
    this.ingredients.push(this.createIngredient());
  }

  protected removeIngredient(index: number): void {
    this.ingredients.removeAt(index);
    this.rebuildIngredientSuggestions();
  }

  protected ingredientSuggestions(index: number): IngredientSuggestion[] {
    return this.ingredientSuggestionsByIndex()[index] ?? [];
  }

  protected readonly displayIngredient = (value: string | IngredientSuggestion | null): string => {
    if (!value) return '';
    return typeof value === 'string' ? value : value.name;
  };

  protected onIngredientSelected(index: number, suggestion: IngredientSuggestion): void {
    const group = this.ingredients.at(index);
    if (!group) return;

    group.patchValue({
      name: suggestion.name,
      brand: suggestion.brand ?? '',
    });
  }

  protected addStep(): void {
    this.steps.push(this.createStep());
  }

  protected removeStep(index: number): void {
    this.steps.removeAt(index);
  }

  protected moveStep(index: number, delta: number): void {
    const target = index + delta;
    if (target < 0 || target >= this.steps.length) return;

    const group = this.steps.at(index);
    this.steps.removeAt(index);
    this.steps.insert(target, group);
    this.steps.markAsDirty();
  }

  protected stepPhotos(index: number): EditorImage[] {
    return this.steps.at(index)?.controls.photos.value ?? [];
  }

  protected async onStepPhotosSelected(event: Event, index: number): Promise<void> {
    const input = event.target as HTMLInputElement;
    const files = Array.from(input.files ?? []);
    input.value = '';

    const group = this.steps.at(index);
    if (!group || !files.length) return;

    const available = MAX_STEP_PHOTOS - (group.controls.photos.value.length + this.uploading());
    if (available <= 0) {
      this.error.set(`A step can have at most ${MAX_STEP_PHOTOS} photos.`);
      return;
    }

    const selected = files.slice(0, available);
    if (files.length > available) {
      this.error.set(
        `You can only add ${available} more step ${available === 1 ? 'photo' : 'photos'}.`,
      );
    }

    for (const file of selected) {
      const problem = await validateImage(file, DEFAULT_IMAGE_CONSTRAINTS);
      if (problem) {
        this.error.set(problem);
        continue;
      }
      this.uploadStepPhoto(group, file);
    }
  }

  protected removeStepPhoto(index: number, imageId: string): void {
    const group = this.steps.at(index);
    if (!group) return;

    group.controls.photos.setValue(
      group.controls.photos.value.filter((photo) => photo.id !== imageId),
    );
  }

  protected stepNeedsDuration(preparationTypeId: number | null): boolean {
    if (preparationTypeId == null) return false;
    return (
      this.preparationTypes().find((type) => type.id === preparationTypeId)?.timeRequired ?? false
    );
  }

  protected setCover(imageId: string): void {
    this.coverId.set(imageId);
  }

  protected async onImagesSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement;
    const files = Array.from(input.files ?? []);
    input.value = '';

    if (!files.length) return;

    const available = MAX_IMAGES - (this.images().length + this.uploading());
    if (available <= 0) {
      this.error.set(`You can upload at most ${MAX_IMAGES} images.`);
      return;
    }

    const selected = files.slice(0, available);
    if (files.length > available) {
      this.error.set(`You can only add ${available} more ${available === 1 ? 'image' : 'images'}.`);
    }

    for (const file of selected) {
      const problem = await validateImage(file, DEFAULT_IMAGE_CONSTRAINTS);
      if (problem) {
        this.error.set(problem);
        continue;
      }
      this.upload(file);
    }
  }

  protected removeImage(imageId: string): void {
    this.images.update((images) => images.filter((image) => image.id !== imageId));

    if (this.coverId() === imageId) {
      this.coverId.set(this.images().at(0)?.id ?? null);
    }
  }

  protected submit(): void {
    if (this.saving()) return;

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.error.set('Please fill in all required fields.');
      return;
    }

    if (this.uploading() > 0) {
      this.error.set('Please wait for the images to finish uploading.');
      return;
    }

    const images = this.images();
    const coverId = this.coverId();

    if (!images.length) {
      this.error.set('Add at least one photo and choose a cover image.');
      return;
    }

    if (!coverId || !images.some((image) => image.id === coverId)) {
      this.error.set('Choose which photo should be the cover image.');
      return;
    }

    const raw = this.form.getRawValue();
    const incompleteIngredient = raw.ingredients.some(
      (ingredient) =>
        !ingredient.name.trim() &&
        (!!ingredient.brand.trim() || ingredient.quantity !== null || ingredient.unitId !== null),
    );

    if (incompleteIngredient) {
      this.error.set('Every ingredient needs a name.');
      return;
    }

    const ingredients: RecipeIngredientInput[] = raw.ingredients
      .filter((ingredient) => !!ingredient.name.trim())
      .map((ingredient) => ({
        name: ingredient.name.trim(),
        brand: ingredient.brand.trim() || null,
        quantity: ingredient.quantity,
        unitId: ingredient.unitId,
      }));

    const stepsWithContent = raw.steps.filter((step) => this.stepHasContent(step));
    const invalidStep = stepsWithContent.some(
      (step) =>
        !step.title.trim() ||
        step.preparationTypeId == null ||
        (this.stepNeedsDuration(step.preparationTypeId) &&
          (step.duration == null || step.duration < 1)),
    );

    if (invalidStep) {
      this.steps.markAllAsTouched();
      this.error.set(
        'Every preparation step needs a title, a preparation type and a duration when the type requires it.',
      );
      return;
    }

    const steps: RecipeStepInput[] = stepsWithContent.map((step) => ({
      title: step.title.trim(),
      description: step.description.trim() || null,
      preparationTypeId: step.preparationTypeId!,
      duration: step.duration,
      photoIds: step.photos.map((photo) => photo.id),
    }));

    const original = this.originalRecipe();
    const payload: RecipeUpsertData = {
      name: raw.name.trim(),
      description: raw.description.trim() || null,
      portions: raw.portions,
      prepTime: raw.prepTime,
      prepVideo: raw.prepVideo.trim() || null,
      dishTypeId: raw.dishTypeId!,
      mealTypeIds: raw.mealTypeIds,
      dietIds: raw.dietIds,
      ingredients,
      steps,
      imageIds: images.map((image) => image.id),
      coverImageId: coverId,
      country: raw.country?.trim() || null,
      region: raw.region?.trim() || null,
      city: raw.city?.trim() || null,
      originalRecipeId: original?.id ?? null,
      modifyDescription: original ? raw.modifyDescription.trim() || null : null,
    };

    this.saving.set(true);
    this.error.set(null);

    const request =
      this.isEdit && this.recipeId
        ? this.recipeApi.updateRecipe(this.recipeId, payload)
        : this.recipeApi.createRecipe(payload);

    request.subscribe({
      next: (recipe) => {
        this.snackBar.open(this.isEdit ? 'Recipe saved.' : 'Recipe created.', undefined, {
          duration: 2500,
        });
        this.router.navigate(['/recipe', recipe.id]);
      },
      error: (err: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(this.errorFor(err));
      },
    });
  }

  protected cancel(): void {
    if (this.isEdit && this.recipeId) {
      this.router.navigate(['/recipe', this.recipeId]);
      return;
    }
    this.router.navigate(['/home']);
  }

  protected unitLabel(unit: MeasuringUnitData): string {
    return `${unit.name} (${unit.abbreviation})`;
  }

  protected requestCategory(requestType: CategoryRequestType, categoryLabel: string): void {
    const data: CategoryRequestDialogData = { requestType, categoryLabel };

    this.dialog
      .open<CategoryRequestDialog, CategoryRequestDialogData, boolean>(CategoryRequestDialog, {
        data,
        width: '540px',
        maxWidth: '95vw',
      })
      .afterClosed()
      .pipe(
        filter((created) => created === true),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => {
        this.snackBar.open(
          `Request sent. An administrator will review the new ${categoryLabel}.`,
          undefined,
          { duration: 3500 },
        );
      });
  }

  private load(): void {
    const categories$ = this.loadCategories();

    if (this.isEdit && this.recipeId) {
      forkJoin({
        categories: categories$,
        recipe: this.recipeApi.getById(this.recipeId),
      }).subscribe({
        next: ({ categories, recipe }) => {
          if (recipe.author.id !== this.auth.currentUserId()) {
            this.forbidden.set(true);
            this.loading.set(false);
            return;
          }

          this.setCategories(categories);
          this.applyRecipe(recipe, false);
          this.loading.set(false);
        },
        error: () => this.failToLoad(),
      });
      return;
    }

    if (this.remixOfId) {
      forkJoin({
        categories: categories$,
        recipe: this.recipeApi.getById(this.remixOfId),
      }).subscribe({
        next: ({ categories, recipe }) => {
          this.setCategories(categories);
          this.applyRecipe(recipe, true);
          this.loading.set(false);
        },
        error: () => this.failToLoad(),
      });
      return;
    }

    categories$.subscribe({
      next: (categories) => {
        this.setCategories(categories);
        this.addIngredient();
        this.addStep();
        this.loading.set(false);
      },
      error: () => this.failToLoad(),
    });
  }

  private loadCategories() {
    return forkJoin({
      dishTypes: this.categoryApi.getDishTypes(),
      mealTypes: this.categoryApi.getMealTypes(),
      diets: this.categoryApi.getDiets(),
      measuringUnits: this.categoryApi.getMeasuringUnits(),
      preparationTypes: this.categoryApi.getPreparationTypes(),
    });
  }

  private setCategories(categories: {
    dishTypes: CategoryOption[];
    mealTypes: CategoryOption[];
    diets: CategoryOption[];
    measuringUnits: MeasuringUnitData[];
    preparationTypes: PreparationTypeData[];
  }): void {
    this.dishTypes.set(categories.dishTypes);
    this.mealTypes.set(categories.mealTypes);
    this.diets.set(categories.diets);
    this.measuringUnits.set(categories.measuringUnits);
    this.preparationTypes.set(categories.preparationTypes);
    this.steps.controls.forEach((step) => step.updateValueAndValidity({ emitEvent: false }));
  }

  private applyRecipe(recipe: RecipeDetailsData, asRemix: boolean): void {
    this.form.patchValue({
      name: recipe.name,
      description: recipe.description ?? '',
      prepVideo: recipe.prepVideo ?? '',
      dishTypeId: Number(recipe.dishType.id),
      mealTypeIds: this.tagIds(recipe, 'mealType'),
      dietIds: this.tagIds(recipe, 'diet'),
      prepTime: recipe.prepTime ?? null,
      portions: recipe.portions,
    });

    const original = asRemix
      ? { id: recipe.id, name: recipe.name }
      : recipe.isRemix && recipe.originalRecipe
        ? recipe.originalRecipe
        : null;

    this.originalRecipe.set(original);
    this.form.controls.modifyDescription.setValue(asRemix ? '' : (recipe.modifyDescription ?? ''));

    this.prefillLocation(recipe);
    this.setIngredients(recipe);
    this.setSteps(recipe.steps);

    if (asRemix) {
      this.images.set([]);
      this.coverId.set(null);
    } else {
      this.setImages(recipe);
    }
  }

  private tagIds(recipe: RecipeDetailsData, kind: TagKind): number[] {
    return recipe.tags.filter((tag) => tag.kind === kind).map((tag) => Number(tag.id));
  }

  private setIngredients(recipe: RecipeDetailsData): void {
    this.ingredients.clear();
    this.rebuildIngredientSuggestions();

    for (const ingredient of recipe.ingredients) {
      const group = this.createIngredient();
      group.patchValue({
        name: ingredient.name,
        brand: ingredient.brand ?? '',
        quantity: ingredient.amount,
        unitId: this.unitIdFor(ingredient.unit),
      });
      this.ingredients.push(group);
    }

    if (this.ingredients.length === 0) {
      this.addIngredient();
    }
  }

  private setSteps(steps: RecipeStep[]): void {
    this.steps.clear();

    for (const step of steps) {
      const group = this.createStep();
      group.patchValue({
        title: step.title,
        description: step.description ?? '',
        preparationTypeId: this.preparationTypeIdFor(step.preparationType),
        duration: step.duration ?? null,
        photos: step.photos
          .map((photo) => ({ id: this.imageId(photo), url: photo }))
          .filter((photo): photo is EditorImage => photo.id !== null),
      });
      this.steps.push(group);
    }

    if (this.steps.length === 0) {
      this.addStep();
    }
  }

  private createStep(): StepGroup {
    const group = this.fb.group(
      {
        title: this.fb.control('', Validators.maxLength(200)),
        description: this.fb.control('', Validators.maxLength(2000)),
        preparationTypeId: this.fb.control<number | null>(null),
        duration: this.fb.control<number | null>(null, Validators.min(1)),
        photos: this.fb.control<EditorImage[]>([]),
      },
      { validators: this.stepDurationValidator },
    );

    group.controls.preparationTypeId.valueChanges
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => group.updateValueAndValidity({ emitEvent: false }));

    return group;
  }

  private readonly stepDurationValidator: ValidatorFn = (
    control: AbstractControl,
  ): ValidationErrors | null => {
    const preparationTypeId = control.get('preparationTypeId')?.value;
    if (preparationTypeId == null || !this.stepNeedsDuration(Number(preparationTypeId))) {
      return null;
    }

    const duration = control.get('duration')?.value;
    return duration == null || duration < 1 ? { durationRequired: true } : null;
  };

  private preparationTypeIdFor(name: string): number | null {
    const normalized = name.trim().toLowerCase();
    return (
      this.preparationTypes().find((type) => type.name.trim().toLowerCase() === normalized)?.id ??
      null
    );
  }

  private stepHasContent(step: {
    title: string;
    description: string;
    preparationTypeId: number | null;
    duration: number | null;
    photos: EditorImage[];
  }): boolean {
    return (
      !!step.title.trim() ||
      !!step.description.trim() ||
      step.preparationTypeId !== null ||
      step.duration !== null ||
      step.photos.length > 0
    );
  }

  private uploadStepPhoto(group: StepGroup, file: File): void {
    this.error.set(null);
    this.uploading.update((count) => count + 1);

    this.imageApi
      .upload(file)
      .pipe(finalize(() => this.uploading.update((count) => count - 1)))
      .subscribe({
        next: (response) => {
          const url = this.imageApi.url(response.id);
          if (!url || !this.steps.controls.includes(group)) return;

          group.controls.photos.setValue([
            ...group.controls.photos.value,
            { id: response.id, url },
          ]);
          group.markAsDirty();
        },
        error: () => this.error.set('Could not upload the step photo. Please try again.'),
      });
  }

  private createIngredient(): IngredientGroup {
    const group = this.fb.group({
      name: this.fb.control('', Validators.maxLength(200)),
      brand: this.fb.control('', Validators.maxLength(200)),
      quantity: this.fb.control<number | null>(null, Validators.min(0)),
      unitId: this.fb.control<number | null>(null),
    });

    this.watchIngredientName(group);
    return group;
  }

  private watchIngredientName(group: IngredientGroup): void {
    group.controls.name.valueChanges
      .pipe(
        debounceTime(200),
        distinctUntilChanged(),
        switchMap((value) => {
          const name = typeof value === 'string' ? value : ((value as any)?.name ?? '');
          return this.ingredientApi.search(name);
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((suggestions) => {
        const index = this.ingredients.controls.indexOf(group);
        if (index === -1) return;

        this.ingredientSuggestionsByIndex.update((current) => ({
          ...current,
          [index]: suggestions,
        }));
      });
  }

  private rebuildIngredientSuggestions(): void {
    const next: Record<number, IngredientSuggestion[]> = {};
    this.ingredients.controls.forEach((_, index) => {
      next[index] = [];
    });
    this.ingredientSuggestionsByIndex.set(next);
  }

  private unitIdFor(abbreviation: string | undefined): number | null {
    if (!abbreviation) return null;

    const units = this.measuringUnits();
    return units.find((unit) => unit.abbreviation === abbreviation)?.id ?? null;
  }

  private setImages(recipe: RecipeDetailsData): void {
    const images: EditorImage[] = [];

    const coverId = this.imageId(recipe.coverImage);
    if (coverId) {
      images.push({ id: coverId, url: recipe.coverImage });
    }

    for (const photo of recipe.photos) {
      const id = this.imageId(photo);
      if (id && !images.some((image) => image.id === id)) {
        images.push({ id, url: photo });
      }
    }

    this.images.set(images);
    this.coverId.set(coverId ?? images.at(0)?.id ?? null);
  }

  private imageId(url: string): string | null {
    const match = url.match(/\/api\/images\/([0-9a-fA-F-]{36})/);
    return match?.[1] ?? null;
  }

  private upload(file: File): void {
    this.error.set(null);
    this.uploading.update((count) => count + 1);

    this.imageApi
      .upload(file)
      .pipe(finalize(() => this.uploading.update((count) => count - 1)))
      .subscribe({
        next: (response) => {
          const url = this.imageApi.url(response.id);
          if (!url) return;

          this.images.update((images) => [...images, { id: response.id, url }]);
          if (!this.coverId()) {
            this.coverId.set(response.id);
          }
        },
        error: () => this.error.set('Could not upload the image. Please try again.'),
      });
  }

  private initLocationCascade(): void {
    this.locationApi
      .countries()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (countries) => this.countries.set(countries),
        error: () => this.countries.set([]),
      });

    this.form.controls.country.valueChanges
      .pipe(
        tap(() => this.resetRegion()),
        filter((country): country is string => !!country && country.trim().length > 0),
        switchMap((country) => this.locationApi.regions(country)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (regions) => {
          this.regions.set(regions);
          if (regions.length > 0) {
            this.form.controls.region.enable({ emitEvent: false });
          }
        },
        error: () => this.regions.set([]),
      });

    this.form.controls.region.valueChanges
      .pipe(
        tap(() => this.resetCity()),
        filter((region): region is string => !!region && region.trim().length > 0),
        switchMap((region) => {
          const country = this.form.controls.country.value;
          return country ? this.locationApi.cities(country, region) : of<string[]>([]);
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (cities) => {
          this.cities.set(cities);
          if (cities.length > 0) {
            this.form.controls.city.enable({ emitEvent: false });
          }
        },
        error: () => this.cities.set([]),
      });
  }

  private prefillLocation(recipe: RecipeDetailsData): void {
    const location = recipe.location;
    if (!location) {
      this.form.controls.country.setValue(null, { emitEvent: false });
      this.resetRegion();
      return;
    }

    this.form.controls.country.setValue(location.country, { emitEvent: false });

    this.locationApi
      .regions(location.country)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (regions) => {
          this.regions.set(regions);
          if (regions.length > 0) {
            this.form.controls.region.enable({ emitEvent: false });
          }

          if (!location.region) return;

          this.form.controls.region.setValue(location.region, { emitEvent: false });
          this.locationApi
            .cities(location.country, location.region)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe({
              next: (cities) => {
                this.cities.set(cities);
                if (cities.length > 0) {
                  this.form.controls.city.enable({ emitEvent: false });
                  this.form.controls.city.setValue(location.city ?? null, { emitEvent: false });
                }
              },
              error: () => this.cities.set([]),
            });
        },
        error: () => this.regions.set([]),
      });
  }

  private resetRegion(): void {
    this.form.controls.region.reset(null, { emitEvent: false });
    this.form.controls.region.disable({ emitEvent: false });
    this.regions.set([]);
    this.resetCity();
  }

  private resetCity(): void {
    this.form.controls.city.reset(null, { emitEvent: false });
    this.form.controls.city.disable({ emitEvent: false });
    this.cities.set([]);
  }

  private failToLoad(): void {
    this.error.set('Could not load the recipe form. Please try again.');
    this.loading.set(false);
  }

  private errorFor(error: HttpErrorResponse): string {
    if (error.status === 403) return 'You can only edit your own recipes.';
    if (error.status === 404) return 'The recipe or one of its images could not be found.';

    const detail = error.error?.detail ?? error.error?.message;
    if (typeof detail === 'string' && detail.trim()) return detail;

    return 'Could not save the recipe. Please try again.';
  }
}
