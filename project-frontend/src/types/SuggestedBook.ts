export interface SuggestedBook {
  id: string;
  title: string;
  authors: string[]; // changed from author: string
  description?: string;
  submittedBy: string;          // user email who suggested
  submittedAt: string;          // ISO date string, e.g. "2023-01-01T12:00:00Z"
  keywords?: string[];          // optional list of keywords
  status: "PENDING" | "APPROVED" | "REJECTED";
  rejectionReason?: string | null;
}

export type SuggestedBookRequest = {
  title: string;
  authors: string[];
  description?: string;
  keywords?: string[];
};
