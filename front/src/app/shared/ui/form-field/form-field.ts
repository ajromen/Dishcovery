import { Component, computed, effect, input, signal } from '@angular/core';
import { AbstractControl } from '@angular/forms';

@Component({
  selector: 'app-form-field',
  templateUrl: './form-field.html',
  host: { class: 'mb-4 block' },
})
export class FormField {
  label = input.required<string>();
  inputId = input.required<string>();
  hint = input<string>();
  control = input<AbstractControl | null>(null);

  private changes = signal(0);

  constructor() {
    effect((onCleanup) => {
      const control = this.control();
      if (!control) return;
      const sub = control.events.subscribe(() => this.changes.update((n) => n + 1));
      onCleanup(() => sub.unsubscribe());
    });
  }

  error = computed(() => {
    this.changes();
    const control = this.control();
    if (!control || !control.touched || !control.errors) return '';

    const errors = control.errors;
    const name = this.label();

    if (errors['required']) return `${name} is required`;
    if (errors['email']) return 'Enter a valid email address';
    if (errors['minlength']) {
      return `${name} must be at least ${errors['minlength'].requiredLength} characters`;
    }
    return `${name} is not valid`;
  });
}
