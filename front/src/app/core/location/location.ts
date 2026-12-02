export interface LocationApiResponse<T> {
  error: boolean;
  msg: string;
  data: T;
}
