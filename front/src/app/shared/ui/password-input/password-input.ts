import { Component, input, signal } from '@angular/core';
import { FormControl } from '@angular/forms';
import { TextInput } from '../text-input/text-input';

@Component({
  selector: 'app-password-input',
  imports: [TextInput],
  templateUrl: './password-input.html',
  host: { class: 'block' },
})
export class PasswordInput {
  control = input.required<FormControl<string>>();
  inputId = input.required<string>();
  placeholder = input('Enter your password');
  autocomplete = input('current-password');

  visible = signal(false);
}
