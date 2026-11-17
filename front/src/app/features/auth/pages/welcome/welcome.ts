import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButton } from '@angular/material/button';

@Component({
  selector: 'app-welcome',
  imports: [RouterLink, MatButton],
  templateUrl: './welcome.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class Welcome {}
