import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatSnackBar } from '@angular/material/snack-bar';

import { Auth } from '../../../../core/auth/auth';
import { User } from '../../../../core/models/user.model';
import { UserService } from '../../../../core/services/user.service';
import { ImageService, PROFILE_PICTURE_CONSTRAINTS } from '../../../../core/services/image.service';
import { EditLocationDialog } from '../../components/edit-location-dialog/edit-location-dialog';

@Component({
  selector: 'app-info',
  imports: [
    FormsModule,
    MatButtonModule,
    MatFormFieldModule,
    MatInputModule,
    MatProgressSpinnerModule,
    MatIconModule,
    MatMenuModule,
  ],
  styleUrl: './info.css',
  templateUrl: './info.html',
})
export class Info {
  private userService = inject(UserService);
  private auth = inject(Auth);
  private dialog = inject(MatDialog);
  private router = inject(Router);
  private snackBar = inject(MatSnackBar);
  private images = inject(ImageService);

  id = input<string>();

  profileId = computed(() => this.id() ?? this.auth.currentUserId());

  editable = computed(() => {
    const me = this.auth.currentUserId();
    return me !== null && me === this.profileId();
  });

  user = signal<User | null>(null);
  loading = signal(true);
  error = signal<string | null>(null);

  editingBio = signal(false);
  bioDraft = signal('');
  savingBio = signal(false);

  uploadingPicture = signal(false);

  username = computed(() => this.user()?.username ?? '');
  biography = computed(() => this.user()?.biography ?? '');
  initials = computed(() => this.username().slice(0, 2).toUpperCase());

  locationText = computed(() => {
    const l = this.user()?.location;
    if (!l) return '';

    return [l.city, l.region, l.country].filter(Boolean).join(', ');
  });

  readonly pictureAccept = this.images.accept(PROFILE_PICTURE_CONSTRAINTS);

  pictureUrl = computed(() => this.images.url(this.user()?.profilePictureId));

  constructor() {
    effect(() => {
      const id = this.profileId();

      if (id) {
        this.load(id);
      } else {
        this.loading.set(false);
        this.error.set('Profile not found.');
      }
    });
  }

  private load(id: string) {
    this.loading.set(true);
    this.error.set(null);

    this.userService.getById(id).subscribe({
      next: (u) => {
        this.user.set(u);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Could not load profile.');
        this.loading.set(false);
      },
    });
  }

  async onPictureSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    input.value = '';

    const u = this.user();

    if (!file || !u || this.uploadingPicture()) return;

    const problem = await this.images.validate(file, PROFILE_PICTURE_CONSTRAINTS);

    if (problem) {
      this.error.set(problem);
      return;
    }

    this.error.set(null);
    this.uploadingPicture.set(true);

    this.userService.setProfilePicture(u.id, file).subscribe({
      next: (updated) => {
        this.user.set(updated);
        this.uploadingPicture.set(false);
      },
      error: () => {
        this.error.set('Could not upload the picture.');
        this.uploadingPicture.set(false);
      },
    });
  }

  deletePicture() {
    const u = this.user();

    if (!u || !u.profilePictureId || this.uploadingPicture()) return;

    this.error.set(null);
    this.uploadingPicture.set(true);

    this.userService.deleteProfilePicture(u.id).subscribe({
      next: (updated) => {
        this.user.set(updated);
        this.uploadingPicture.set(false);
      },
      error: () => {
        this.error.set('Could not delete the picture.');
        this.uploadingPicture.set(false);
      },
    });
  }

  async share() {
    const id = this.profileId();

    if (!id) return;

    const path = this.router.serializeUrl(this.router.createUrlTree(['/users', id, 'info']));

    const url = window.location.origin + path;

    try {
      await navigator.clipboard.writeText(url);
      this.snackBar.open('Profile link copied', undefined, {
        duration: 2000,
      });
    } catch {
      this.snackBar.open('Could not copy the link', undefined, {
        duration: 2000,
      });
    }
  }

  startEditBio() {
    this.bioDraft.set(this.biography());
    this.editingBio.set(true);
  }

  cancelEditBio() {
    this.editingBio.set(false);
  }

  saveBio() {
    const u = this.user();

    if (!u) return;

    this.savingBio.set(true);
    this.error.set(null);

    this.userService
      .update(u.id, {
        username: u.username,
        biography: this.bioDraft().trim() || null,
        profilePictureId: u.profilePictureId,
        locationId: u.locationId,
      })
      .subscribe({
        next: (updated) => {
          this.user.set(updated);
          this.editingBio.set(false);
          this.savingBio.set(false);
        },
        error: () => {
          this.error.set('Could not save biography.');
          this.savingBio.set(false);
        },
      });
  }

  openLocationDialog() {
    const u = this.user();

    if (!u) return;

    this.dialog
      .open<EditLocationDialog, unknown, User>(EditLocationDialog, {
        width: '480px',
        data: {
          userId: u.id,
          country: u.location?.country ?? null,
          region: u.location?.region ?? null,
          city: u.location?.city ?? null,
        },
      })
      .afterClosed()
      .subscribe((updated) => {
        if (updated) this.user.set(updated);
      });
  }

  logout() {
    this.auth.logout();
  }
}
