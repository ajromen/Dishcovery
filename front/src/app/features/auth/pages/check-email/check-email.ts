import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Button } from '../../../../shared/ui/button/button';

@Component({
  selector: 'app-check-email',
  imports: [RouterLink, Button],
  templateUrl: './check-email.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class CheckEmail {}
