import api from "./api";
import type { SuggestedBook } from "../types/SuggestedBook";

export const suggestedBooksApi = {
  // Submit a new suggestion (USER)
  suggestBook: (data: {
    title: string;
    authors: string[];
    description?: string;
    keywords?: string[];
  }) => api.post<SuggestedBook>("/suggested-books", data),

  // Unified filter endpoint (USER and ADMIN)
  filterSuggestions: (params: {
    view: "my" | "all";
    status: "all" | "pending" | "approved" | "rejected";
    sortBy?: string;
    direction?: "asc" | "desc";
    authors?: string[];
    keywords?: string[];
    onlyMine?: boolean;
  }) =>
    api.get<SuggestedBook[]>("/suggested-books/filtered", {
      params: {
        view: params.view,
        status:
          params.status === "all"
            ? undefined
            : params.status.toUpperCase(), // map to enum
        sortBy: params.sortBy || "submittedAt",
        direction: params.direction || "asc",
        authors: params.authors,
        keywords: params.keywords,
        onlyMine: params.onlyMine || false,
      },
    }),

  // Update a suggestion (USER or ADMIN)
  updateSuggestion: (id: string, data: Partial<SuggestedBook>) =>
    api.put<SuggestedBook>(`/suggested-books/${id}`, data),

  // Delete a suggestion (USER or ADMIN)
  deleteSuggestion: (id: string) =>
    api.delete(`/suggested-books/${id}/remove`),

  // Admin approve (ADMIN only)
  approveSuggestion: (id: string) =>
    api.patch<SuggestedBook>(`/suggested-books/admin/${id}/approve`),

  // Admin reject (ADMIN only)
  rejectSuggestion: (id: string, reason: string) =>
    api.patch<SuggestedBook>(`/suggested-books/admin/${id}/reject`, { reason }),

  // Get suggestions by user id (ADMIN only)
  getSuggestionsByUserId: (userId: string) =>
    api.get<SuggestedBook[]>(`/suggested-books/admin/user/${userId}/suggestions`),

  // Batch insert suggestions (ADMIN only)
  bulkInsertSuggestions: (suggestions: SuggestedBook[]) =>
    api.post<SuggestedBook[]>("/suggested-books/admin/batch", suggestions),
};
