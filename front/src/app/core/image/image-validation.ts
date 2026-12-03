import { ImageConstraints } from './image';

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
  minWidth: 1800,
  minHeight: 2600,
};

const TYPE_LABELS: Record<string, string> = {
  'image/jpeg': 'JPEG',
  'image/png': 'PNG',
  'image/webp': 'WebP',
};

export function imageAccept(constraints: ImageConstraints = {}): string {
  return mergeConstraints(constraints).allowedTypes!.join(',');
}

export async function validateImage(
  file: File,
  constraints: ImageConstraints = {},
): Promise<string | null> {
  const c = mergeConstraints(constraints);

  if (!c.allowedTypes!.includes(file.type)) {
    const names = c.allowedTypes!.map((type) => TYPE_LABELS[type] ?? type).join(', ');
    return `Unsupported file type. Allowed: ${names}.`;
  }

  if (c.maxSizeBytes !== undefined && file.size > c.maxSizeBytes) {
    return `Image is too large. Maximum size is ${formatBytes(c.maxSizeBytes)}.`;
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

function mergeConstraints(constraints: ImageConstraints): ImageConstraints {
  return { ...DEFAULT_IMAGE_CONSTRAINTS, ...constraints };
}

function formatBytes(bytes: number): string {
  return bytes >= MB ? `${+(bytes / MB).toFixed(1)} MB` : `${Math.round(bytes / 1024)} KB`;
}
