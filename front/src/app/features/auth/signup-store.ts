import { Injectable, signal } from '@angular/core';

export interface SignupCredentials {
  username: string;
  email: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class SignupStore {
  readonly credentials = signal<SignupCredentials | null>(null);

  setCredentials(value: SignupCredentials) {
    this.credentials.set(value);
  }

  reset() {
    this.credentials.set(null);
  }
}
