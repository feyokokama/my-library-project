import api from "./api";
import type { GlobalBook, GlobalBookUpdateRequest } from "../types/GlobalBook";

export type GlobalBookStatus = "all" | "available" | "unavailable";

export const globalBooksApi = {
  // USER + ADMIN
  addGlobalBookToUserCollection: (id: string) =>
    api.patch<GlobalBook>(`/global-books/${id}/add`),

  getUserAddedBookIds: () =>
    api.get<string[]>("/global-books/my-added"),

  countPersonalBooksByGlobalBook: (globalBookId: string) =>
    api.get<number>(`/personal-books/count-by-global/${globalBookId}`),

  getAuthors: () =>
    api.get<string[]>("/global-books/authors"),

  // Filter books with repeated query parameters like personalBooksApi
  filterBooks: async (params: {
    view?: "my" | "all";
    status?: GlobalBookStatus;
    sortBy?: string;
    direction?: "asc" | "desc";
    authors?: string[];
    keywords?: string[];
    submittedBy?: string[];
    approvedBy?: string[];
  }): Promise<GlobalBook[]> => {
    const queryParams = new URLSearchParams();

    queryParams.append("view", params.view || "all");
    queryParams.append("status", params.status || "all");
    queryParams.append("sortBy", params.sortBy || "title");
    queryParams.append("direction", params.direction || "asc");

    if (params.authors && params.authors.length > 0)
      params.authors.forEach(a => queryParams.append("authors", a));
    if (params.keywords && params.keywords.length > 0)
      params.keywords.forEach(k => queryParams.append("keywords", k));
    if (params.submittedBy && params.submittedBy.length > 0)
      params.submittedBy.forEach(s => queryParams.append("submittedBy", s));
    if (params.approvedBy && params.approvedBy.length > 0)
      params.approvedBy.forEach(a => queryParams.append("approvedBy", a));

    const response = await api.get<GlobalBook[]>(`/global-books/filtered?${queryParams.toString()}`);
    return response.data;
  },

  // ADMIN-ONLY
  editGlobalBook: (id: string, data: GlobalBookUpdateRequest) =>
    api.put<GlobalBook>(`/global-books/admin/${id}`, data),

  removeGlobalBook: (id: string) =>
    api.delete<void>(`/global-books/admin/${id}/remove`),

  addGlobalBooksBatch: (requests: GlobalBookUpdateRequest[]) =>
    api.post<GlobalBook[]>("/global-books/admin/batch", requests),
};
