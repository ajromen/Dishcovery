import { Component, inject } from '@angular/core';
import { Auth } from '../../core/auth/auth';
import { Button } from '../../shared/ui/button/button';

@Component({
  selector: 'app-home',
  imports: [Button],
  templateUrl: './home.html',
})
export class Home {
  protected auth = inject(Auth);
}
