import { Component, computed, input } from '@angular/core';
import { HlmProgressImports } from '@spartan-ng/helm/progress';

@Component({
  selector: 'app-step-indicator',
  imports: [HlmProgressImports],
  templateUrl: './step-indicator.html',
  host: { class: 'mb-6 block' },
})
export class StepIndicator {
  step = input.required<number>();
  total = input(2);

  steps = computed(() => Array.from({ length: this.total() }, (_, i) => i + 1));

  percent = computed(() => (this.step() / this.total()) * 100);
}
