export type ReportType = 'RECIPE' | 'REVIEW_COMMENT' | 'IMAGE' | 'USER';
export type ReportStatus = 'NEW' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';
export interface ReportTarget {
  reportType: ReportType;
  recipeId?: string;
  commentId?: number;
  imageId?: string;
  label: string;
}
export interface ContentReport {
  id: number;
  reason: string;
  reportType: ReportType;
  reviewStatus: ReportStatus;
  reportedDate: string;
  recipeId: string | null;
  commentId: number | null;
  imageId: string | null;
  authorId: string;
  username: string;
  targetLabel: string | null;
  contextRecipeId: string | null;
  contentAvailable: boolean;
}
export interface AppNotification { id: number; content: string; createdAt: string; seen: boolean; targetPath?: string | null; }

export const REPORT_STATUS_LABELS: Record<ReportStatus, string> = {
  NEW: 'New', ACCEPTED: 'Accepted', REJECTED: 'Rejected', WITHDRAWN: 'Withdrawn',
};
export const REPORT_TYPE_LABELS: Record<ReportType, string> = {
  RECIPE: 'Recipe', REVIEW_COMMENT: 'Comment', IMAGE: 'Photo', USER: 'User',
};
