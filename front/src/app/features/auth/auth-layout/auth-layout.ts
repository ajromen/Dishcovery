import { Component } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { Logo } from '../../../shared/ui/logo/logo';
import { NgOptimizedImage } from '@angular/common';

@Component({
  selector: 'app-auth-layout',
  imports: [RouterOutlet, Logo, NgOptimizedImage, RouterLink],
  templateUrl: './auth-layout.html',
})
export class AuthLayout {}
