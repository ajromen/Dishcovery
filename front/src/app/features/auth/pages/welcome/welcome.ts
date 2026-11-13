import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Button } from '../../../../shared/ui/button/button';

@Component({
  selector: 'app-welcome',
  imports: [RouterLink, Button],
  templateUrl: './welcome.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class Welcome {}
