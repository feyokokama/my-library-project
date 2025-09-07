// Change your User type to match the actual API response
export type User = {
  email: string;       // ← Backend returns "email" field, not "id"
  name: string;
  nickname?: string;
  isAdmin: boolean;
  joinedAt?: string;
  dashboardVisible: boolean;
  booksVisible: boolean;
  profileVisible: boolean;
  _class?: string;
};