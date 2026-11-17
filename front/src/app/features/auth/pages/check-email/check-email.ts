import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { MatButton } from '@angular/material/button';

@Component({
  selector: 'app-check-email',
  imports: [RouterLink, MatButton],
  templateUrl: './check-email.html',
  host: { class: 'block w-full max-w-md animate-fade' },
})
export class CheckEmail {}
