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
