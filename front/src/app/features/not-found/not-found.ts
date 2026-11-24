import { Component } from '@angular/core';
import { MatButton } from '@angular/material/button';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink, MatButton],
  templateUrl: './not-found.html',
  host: { class: 'flex min-h-screen p-6' },
})
export class NotFound {}
