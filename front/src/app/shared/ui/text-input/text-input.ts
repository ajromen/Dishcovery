import { booleanAttribute, Component, input } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-text-input',
  imports: [ReactiveFormsModule],
  templateUrl: './text-input.html',
  host: { class: 'block' },
})
export class TextInput {
  control = input.required<FormControl<string>>();
  inputId = input.required<string>();
  type = input<'text' | 'email' | 'password'>('text');
  placeholder = input('');
  autocomplete = input('off');

  hasTrailing = input(false, { transform: booleanAttribute });
}
