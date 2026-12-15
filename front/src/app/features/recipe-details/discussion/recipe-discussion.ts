import { Component, DestroyRef, ElementRef, computed, effect, inject, input, signal, untracked, viewChild } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { MatDialog } from '@angular/material/dialog';
import { Auth } from '../../../core/auth/auth';
import { RecipeInteractionApi, interactionError } from '../../../core/recipe/recipe-interaction-api';
import { CommentNode, CommentOrder, CommentPhoto, RecipeComment } from '../../../core/recipe/recipe-interactions';
import { ConfirmDialog, ConfirmDialogData } from '../../../shared/ui/confirm-dialog/confirm-dialog';
import { CommentItem } from './comment-item';

interface PendingPhoto { file: File; url: string; }

@Component({
  selector: 'app-recipe-discussion',
  imports: [ReactiveFormsModule, RouterLink, CommentItem],
  templateUrl: './recipe-discussion.html',
  styleUrl: './recipe-discussion.css',
})
export class RecipeDiscussion {
  readonly recipeId = input.required<string>();
  readonly currentUserRating = input<number | null | undefined>(undefined);
  protected readonly auth = inject(Auth);
  private readonly api = inject(RecipeInteractionApi);
  private readonly dialog = inject(MatDialog);
  private readonly destroyRef = inject(DestroyRef);
  private readonly reload = signal(0);
  private readonly textarea = viewChild<ElementRef<HTMLTextAreaElement>>('commentText');
  private currentRecipe: string | null = null;

  protected readonly text = new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(2200)] });
  protected readonly sort = signal<CommentOrder>('newest');
  protected readonly comments = signal<RecipeComment[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly deleting = signal(false);
  protected readonly busy = computed(() => this.saving() || this.deleting());
  protected readonly loadError = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly message = signal<string | null>(null);
  protected readonly editing = signal<RecipeComment | null>(null);
  protected readonly replyingTo = signal<RecipeComment | null>(null);
  protected readonly retainedPhotos = signal<CommentPhoto[]>([]);
  protected readonly pendingPhotos = signal<PendingPhoto[]>([]);
  protected readonly commentCount = computed(() => this.comments().filter(comment => !comment.deleted).length);
  protected readonly threads = computed(() => {
    const nodes = new Map<number, CommentNode>();
    const userId = this.auth.currentUserId();
    const currentRating = this.currentUserRating();
    for (const comment of this.comments()) {
      nodes.set(comment.id, {
        ...comment,
        authorRating: comment.authorId === userId && currentRating !== undefined ? currentRating : comment.authorRating,
        replies: [],
      });
    }
    const roots: CommentNode[] = [];
    for (const node of nodes.values()) {
      const parent = node.parentId === null ? null : nodes.get(node.parentId);
      if (parent) parent.replies.push(node);
      else roots.push(node);
    }
    const pruneDeleted = (items: CommentNode[]): CommentNode[] => items
      .map(item => ({ ...item, replies: pruneDeleted(item.replies) }))
      .filter(item => !item.deleted || item.replies.length > 0);
    return pruneDeleted(roots);
  });

  constructor() {
    this.destroyRef.onDestroy(() => this.revokePreviews());
    effect(cleanup => {
      const recipeId = this.recipeId();
      const order = this.sort();
      this.reload();
      if (recipeId !== this.currentRecipe) {
        this.currentRecipe = recipeId;
        this.comments.set([]);
        this.saving.set(false);
        this.deleting.set(false);
        untracked(() => this.cancelEdit());
        this.message.set(null);
      }
      this.loading.set(true);
      this.loadError.set(null);
      const subscription = this.api.comments(recipeId, order).subscribe({
        next: comments => { this.comments.set(comments); this.loading.set(false); },
        error: error => {
          this.loadError.set(interactionError(error, 'Could not load the discussion.'));
          this.loading.set(false);
        },
      });
      cleanup(() => subscription.unsubscribe());
    });
  }

  protected retry(): void { this.reload.update(value => value + 1); }

  protected changeSort(value: string): void {
    this.sort.set(value === 'oldest' ? 'oldest' : 'newest');
  }

  protected replyTo(comment: RecipeComment): void {
    this.cancelEdit();
    this.replyingTo.set(comment);
    this.focusComposer();
  }

  protected editComment(comment: RecipeComment): void {
    this.cancelEdit();
    this.editing.set(comment);
    this.text.setValue(comment.text);
    this.retainedPhotos.set([...comment.photos]);
    this.focusComposer();
  }

  protected cancelEdit(): void {
    this.editing.set(null);
    this.replyingTo.set(null);
    this.text.reset('');
    this.retainedPhotos.set([]);
    this.revokePreviews();
    this.pendingPhotos.set([]);
    this.actionError.set(null);
  }

  protected chooseFiles(input: HTMLInputElement): void {
    this.addFiles(input.files);
    input.value = '';
  }

  protected dropPhotos(event: DragEvent): void {
    event.preventDefault();
    if (!this.busy()) this.addFiles(event.dataTransfer?.files ?? null);
  }

  protected removePending(index: number): void {
    const photo = this.pendingPhotos()[index];
    if (photo) URL.revokeObjectURL(photo.url);
    this.pendingPhotos.update(photos => photos.filter((_, i) => i !== index));
  }

  protected removeRetained(id: string): void {
    this.retainedPhotos.update(photos => photos.filter(photo => photo.id !== id));
  }

  protected saveComment(): void {
    if (this.busy()) return;
    this.text.markAsTouched();
    const text = this.text.value.trim();
    if (!text || this.text.invalid) {
      this.actionError.set('Write a comment of up to 2200 characters.');
      return;
    }
    const recipeId = this.recipeId();
    const editing = this.editing();
    const parentId = editing ? editing.parentId : (this.replyingTo()?.id ?? null);
    this.saving.set(true);
    this.actionError.set(null);
    this.message.set(null);
    this.api.saveComment(recipeId, editing?.id ?? null, text, parentId,
      this.retainedPhotos().map(photo => photo.id), this.pendingPhotos().map(photo => photo.file))
      .pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          if (recipeId !== this.recipeId()) return;
          this.saving.set(false);
          this.cancelEdit();
          this.message.set(editing ? 'Comment updated.' : 'Comment posted.');
          this.reload.update(value => value + 1);
        },
        error: error => {
          if (recipeId !== this.recipeId()) return;
          this.saving.set(false);
          this.actionError.set(interactionError(error, 'Could not save your comment. Your draft has been kept.'));
        },
      });
  }

  protected deleteComment(comment: RecipeComment): void {
    const recipeId = this.recipeId();
    this.dialog.open<ConfirmDialog, ConfirmDialogData, boolean>(ConfirmDialog, {
      width: '420px',
      data: {
        title: 'Delete comment?',
        message: 'Your text and photos will be removed. Replies from other users will remain.',
        confirmLabel: 'Delete', destructive: true,
      },
    }).afterClosed().pipe(takeUntilDestroyed(this.destroyRef)).subscribe(confirmed => {
      if (!confirmed || recipeId !== this.recipeId() || this.busy()) return;
      this.deleting.set(true);
      this.actionError.set(null);
      this.message.set(null);
      this.api.deleteComment(recipeId, comment.id).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: () => {
          if (recipeId !== this.recipeId()) return;
          this.deleting.set(false);
          if (this.editing()?.id === comment.id) this.cancelEdit();
          this.message.set('Comment deleted.');
          this.reload.update(value => value + 1);
        },
        error: error => {
          if (recipeId !== this.recipeId()) return;
          this.deleting.set(false);
          this.actionError.set(interactionError(error, 'Could not delete your comment.'));
        },
      });
    });
  }

  private addFiles(files: FileList | null): void {
    if (!files || this.busy()) return;
    const selected = Array.from(files);
    if (selected.length + this.pendingPhotos().length + this.retainedPhotos().length > 6) {
      this.actionError.set('Choose up to 6 photos per comment.');
      return;
    }
    if (selected.some(file => !['image/jpeg', 'image/png', 'image/webp'].includes(file.type))) {
      this.actionError.set('Only JPEG, PNG and WebP photos are supported.');
      return;
    }
    if (selected.some(file => file.size === 0 || file.size > 5 * 1024 * 1024)) {
      this.actionError.set('Each photo must be nonempty and at most 5 MB.');
      return;
    }
    this.actionError.set(null);
    this.pendingPhotos.update(photos => [...photos, ...selected.map(file => ({ file, url: URL.createObjectURL(file) }))]);
  }

  private revokePreviews(): void {
    this.pendingPhotos().forEach(photo => URL.revokeObjectURL(photo.url));
  }

  private focusComposer(): void {
    this.textarea()?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'center' });
    this.textarea()?.nativeElement.focus({ preventScroll: true });
  }
}
