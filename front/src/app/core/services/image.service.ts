import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, from, switchMap, throwError } from 'rxjs';
import { API_URL } from '../api/api-config';

export interface ImageResponse {
  id: string;
  fileName: string | null;
  contentType: string;
  sizeBytes: number;
  uploadedAt: string;
}

export interface ImageConstraints {
  maxSizeBytes?: number;
  allowedTypes?: string[];
  minWidth?: number;
  minHeight?: number;
  maxWidth?: number;
  maxHeight?: number;
  square?: boolean;
}

const MB = 1024 * 1024;

export const DEFAULT_IMAGE_CONSTRAINTS: ImageConstraints = {
  maxSizeBytes: 5 * MB,
  allowedTypes: ['image/jpeg', 'image/png', 'image/webp'],
};

export const PROFILE_PICTURE_CONSTRAINTS: ImageConstraints = {
  maxSizeBytes: MB,
  minWidth: 128,
  minHeight: 128,
};

export const RECIPE_PHOTO_CONSTRAINTS: ImageConstraints = {
  maxSizeBytes: 5 * MB,
  minWidth: 400,
  minHeight: 300,
};

export class ImageValidationError extends Error {}

const TYPE_LABELS: Record<string, string> = {
  'image/jpeg': 'JPEG',
  'image/png': 'PNG',
  'image/webp': 'WebP',
};

@Injectable({ providedIn: 'root' })
export class ImageService {
  private http = inject(HttpClient);
  private baseUrl = `${API_URL}/images`;

  url(id: string | null | undefined): string | null {
    return id ? `${this.baseUrl}/${id}` : null;
  }

  accept(constraints: ImageConstraints = {}): string {
    return this.merge(constraints).allowedTypes!.join(',');
  }

  async validate(file: File, constraints: ImageConstraints = {}): Promise<string | null> {
    const c = this.merge(constraints);

    if (!c.allowedTypes!.includes(file.type)) {
      const names = c.allowedTypes!.map((t) => TYPE_LABELS[t] ?? t).join(', ');
      return `Unsupported file type. Allowed: ${names}.`;
    }

    if (c.maxSizeBytes !== undefined && file.size > c.maxSizeBytes) {
      return `Image is too large. Maximum size is ${this.formatBytes(c.maxSizeBytes)}.`;
    }

    const needsDimensions = c.minWidth || c.minHeight || c.maxWidth || c.maxHeight || c.square;
    if (!needsDimensions) return null;

    let width: number;
    let height: number;
    try {
      const bitmap = await createImageBitmap(file);
      width = bitmap.width;
      height = bitmap.height;
      bitmap.close();
    } catch {
      return 'Could not read the image.';
    }

    if (c.minWidth && width < c.minWidth)
      return `Image is too narrow (minimum ${c.minWidth}px wide).`;
    if (c.minHeight && height < c.minHeight)
      return `Image is too short (minimum ${c.minHeight}px high).`;
    if (c.maxWidth && width > c.maxWidth) return `Image is too wide (maximum ${c.maxWidth}px).`;
    if (c.maxHeight && height > c.maxHeight) return `Image is too tall (maximum ${c.maxHeight}px).`;
    if (c.square && width !== height) return 'Image must be square.';

    return null;
  }

  upload(file: File, constraints: ImageConstraints = {}): Observable<ImageResponse> {
    return from(this.validate(file, constraints)).pipe(
      switchMap((problem) => {
        if (problem) return throwError(() => new ImageValidationError(problem));
        const body = new FormData();
        body.append('file', file);
        return this.http.post<ImageResponse>(this.baseUrl, body);
      }),
    );
  }

  private merge(c: ImageConstraints): ImageConstraints {
    return { ...DEFAULT_IMAGE_CONSTRAINTS, ...c };
  }

  private formatBytes(bytes: number): string {
    return bytes >= MB ? `${+(bytes / MB).toFixed(1)} MB` : `${Math.round(bytes / 1024)} KB`;
  }
}
