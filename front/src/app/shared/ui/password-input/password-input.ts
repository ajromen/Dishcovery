import { Component, input } from '@angular/core';
import { FormControl } from '@angular/forms';
import { TextInput } from '../text-input/text-input';

@Component({
  selector: 'app-password-input',
  imports: [TextInput],
  template: `
    <app-text-input
      type="password"
      [control]="control()"
      [label]="label()"
      [inputId]="inputId()"
      [hint]="hint()"
      [placeholder]="placeholder()"
      [autocomplete]="autocomplete()"
    />
  `,
  host: { class: 'block' },
})
export class PasswordInput {
  control = input.required<FormControl<string>>();
  label = input('Password');
  inputId = input<string>();
  hint = input<string>();
  placeholder = input('Enter your password');
  autocomplete = input('current-password');
}
