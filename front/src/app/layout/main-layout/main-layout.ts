import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Navbar } from '../navbar/navbar';

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, Navbar],
  template: `
    <app-navbar />
    <main class="mx-auto w-full max-w-7xl  px-4 py-8 sm:px-6">
      <router-outlet />
    </main>
  `,
})
export class MainLayout {}
