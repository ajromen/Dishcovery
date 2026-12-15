import { Component, computed, input, output } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ReportButton } from '../../../shared/ui/report-button/report-button';
import { CommentNode, RecipeComment } from '../../../core/recipe/recipe-interactions';

@Component({
  selector: 'app-comment-item',
  imports: [DatePipe, RouterLink, ReportButton],
  templateUrl: './comment-item.html',
  styleUrl: './comment-item.css',
})
export class CommentItem {
  readonly comment = input.required<CommentNode>();
  readonly currentUserId = input<string | null>(null);
  readonly busy = input(false);
  readonly depth = input(0);
  readonly reply = output<RecipeComment>();
  readonly edit = output<RecipeComment>();
  readonly remove = output<RecipeComment>();
  protected readonly own = computed(() => !this.comment().deleted && this.comment().authorId === this.currentUserId());
}
