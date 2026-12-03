import { Component, input, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatError, MatFormField, MatHint, MatLabel, MatSuffix } from '@angular/material/form-field';
import { MatInput } from '@angular/material/input';
import { MatIconButton } from '@angular/material/button';
import { getErrorMessage } from '../form-errors';

@Component({
  selector: 'app-text-input',
  imports: [
    ReactiveFormsModule,
    MatFormField,
    MatLabel,
    MatHint,
    MatError,
    MatSuffix,
    MatInput,
    MatIconButton,
  ],
  templateUrl: './text-input.html',
  host: { class: 'block' },
})
export class TextInput {
  control = input.required<FormControl<string>>();
  label = input.required<string>();
  inputId = input<string>();
  hint = input<string>();
  type = input<'text' | 'email' | 'password'>('text');
  placeholder = input('');
  autocomplete = input('off');

  visible = signal(false);

  errorMessage() {
    return getErrorMessage(this.control(), this.label());
  }
}
