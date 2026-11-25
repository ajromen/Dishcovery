import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Navbar } from '../navbar/navbar';
import { Footer } from '../footer/footer';

@Component({
  selector: 'app-main-layout',
  imports: [RouterOutlet, Navbar, Footer],
  styles: ':host { display: flex; flex-direction: column; min-height: 100dvh; }',
  template: `
    <app-navbar />
    <main class="mx-auto w-full max-w-7xl flex-1 p-4 sm:px-6">
      <router-outlet />
    </main>
    <app-footer />

  `,
})
export class MainLayout {}
