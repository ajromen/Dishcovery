import { Component, computed, input } from '@angular/core';

const base =
  'h-12 w-full cursor-pointer rounded-xl text-base font-semibold transition ' +
  'disabled:pointer-events-none disabled:opacity-50';

const variants = {
  primary: 'bg-primary text-white hover:-translate-y-px hover:bg-green-700 hover:shadow-lg',
  ghost: 'border-2 border-primary bg-surface text-primary hover:bg-tag-primary-bg',
};

@Component({
  selector: 'button[appButton]',
  template: '<ng-content />',
  host: { '[class]': 'classes()' },
})
export class Button {
  variant = input<'primary' | 'ghost'>('primary');
  classes = computed(() => `${base} ${variants[this.variant()]}`);
}
