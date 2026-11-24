import { AbstractControl } from '@angular/forms';

export function getErrorMessage(control: AbstractControl | null, label: string): string {
  const errors = control?.errors;
  if (!errors) return '';
  if (errors['required']) return `${label} is required`;
  if (errors['email']) return 'Enter a valid email address';
  if (errors['minlength']) {
    return `${label} must be at least ${errors['minlength'].requiredLength} characters`;
  }
  return `${label} is not valid`;
}
