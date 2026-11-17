import { Component, inject } from '@angular/core';
import { Auth } from '../../core/auth/auth';
import { MatButton } from '@angular/material/button';

@Component({
  selector: 'app-home',
  imports: [ MatButton],
  templateUrl: './home.html',
})
export class Home {
  protected auth = inject(Auth);
}
