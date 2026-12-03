import { Component, input } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatError, MatFormField, MatHint, MatLabel } from '@angular/material/form-field';
import { MatOption, MatSelect } from '@angular/material/select';
import { getErrorMessage } from '../form-errors';

@Component({
  selector: 'app-select-input',
  imports: [ReactiveFormsModule, MatFormField, MatLabel, MatHint, MatError, MatSelect, MatOption],
  templateUrl: './select-input.html',
  host: { class: 'block' },
})
export class SelectInput {
  control = input.required<FormControl<string | null>>();
  label = input.required<string>();
  inputId = input<string>();
  hint = input<string>();
  options = input<string[]>([]);
  placeholder = input('Select');

  errorMessage() {
    return getErrorMessage(this.control(), this.label());
  }
}
