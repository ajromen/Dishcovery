export interface AdminItem {
  id: number;
  name: string;
  timeRequired: boolean | undefined;
}

export interface AdminItemData {
  name: string;
  timeRequired: boolean | undefined;
}

export interface AdditionRequest {
  id: number;
  proposedName: string;
  explanation: string;
  requestType: string;
}
