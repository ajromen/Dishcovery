import { Component, input } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-select-input',
  imports: [ReactiveFormsModule],
  templateUrl: './select-input.html',
  host: { class: 'block' },
})
export class SelectInput {
  control = input.required<FormControl<string | null>>();
  inputId = input.required<string>();
  options = input<string[]>([]);
  placeholder = input('Select');
}
