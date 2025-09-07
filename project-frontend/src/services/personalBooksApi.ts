import api from './api';
import type { 
  PersonalBook, 
  PersonalBookRequest, 
  PersonalBookResponse,
  BookCategory, 
  BookFormat, 
  BookLanguage, 
  BookReadingStatus,
  SortField,
  SortDirection 
} from '../types/PersonalBook';

// Interface for admin batch creation
export interface AdminPersonalBookBatchRequest {
  userId: string;
  personalBookRequest: PersonalBookRequest;
}

// Interface for error responses
export interface ErrorResponse {
  message: string;
}

// Interface for filtered books query parameters
export interface FilteredBooksParams {
  identifier?: string; // <-- this is the new field
  sortBy?: SortField;
  direction?: SortDirection;
  favorite?: boolean;
  shared?: boolean;
  includeInGlobalStats?: boolean;
  format?: BookFormat[];
  language?: BookLanguage[];
  readingStatus?: BookReadingStatus[];
  categoriesInclude?: BookCategory[];
  authors?: string[];
  includeAllUsers?: boolean;
}


const personalBooksApi = {

  
  updatePersonalBook: async (
    id: string,
    personalBookRequest: PersonalBookRequest,
    frontCover?: File,
    backCover?: File, 
    sideCover?: File
  ): Promise<PersonalBook> => {
    const formData = new FormData();
    
    // Add JSON data as a Blob
    formData.append('request', new Blob([JSON.stringify(personalBookRequest)], { type: 'application/json' }));

    // Add cover files if provided
    if (frontCover) formData.append('frontCover', frontCover);
    if (backCover) formData.append('backCover', backCover);
    if (sideCover) formData.append('sideCover', sideCover);

    const response = await api.patch<PersonalBook>(
      `/personal-books/${id}`,
      formData
      // Remove headers: Axios will set them correctly
    );
    return response.data;
  },

  // personalBooksApi.ts (exemplo)
  updateCover: async (id: string, file: File, coverType: 'front' | 'back' | 'side') => {
    const formData = new FormData();
    formData.append('file', file);

    await api.patch(`/personal-books/${id}/${coverType}-cover`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },
  
  // DELETE /{id}/remove - Remove personal book
  removePersonalBook: async (id: string): Promise<void> => {
    await api.delete(`/personal-books/${id}/remove`);
  },

  // GET /filtered/{identifier} - Get filtered books for a specific user
  getFilteredBooksByUser: async (
    identifier?: string, // ✅ optional
    params: FilteredBooksParams = {}
  ): Promise<PersonalBook[]> => {
    const queryParams = new URLSearchParams();

    queryParams.append('sortBy', params.sortBy || 'title');
    queryParams.append('direction', params.direction || 'asc');

    if (params.favorite !== undefined) queryParams.append('favorite', params.favorite.toString());
    if (params.shared !== undefined) queryParams.append('shared', params.shared.toString());
    if (params.includeInGlobalStats !== undefined) queryParams.append('includeInGlobalStats', params.includeInGlobalStats.toString());

    if (params.format && params.format.length > 0) params.format.forEach(f => queryParams.append('format', f));
    if (params.language && params.language.length > 0) params.language.forEach(l => queryParams.append('language', l));
    if (params.readingStatus && params.readingStatus.length > 0) params.readingStatus.forEach(rs => queryParams.append('readingStatus', rs));
    if (params.categoriesInclude && params.categoriesInclude.length > 0) params.categoriesInclude.forEach(c => queryParams.append('categoriesInclude', c));
    if (params.authors && params.authors.length > 0) params.authors.forEach(a => queryParams.append('authors', a));

    if (params.includeAllUsers !== undefined) queryParams.append('includeAllUsers', params.includeAllUsers.toString());

    // Conditionally build URL
    const url = identifier
      ? `/personal-books/filtered/${encodeURIComponent(identifier)}?${queryParams.toString()}`
      : `/personal-books/filtered?${queryParams.toString()}`;

    const response = await api.get<PersonalBook[]>(url);
    return response.data;
  },

  // GET /personal-books/authors/{identifier} - Get authors for a specific user
  getAuthorsByIdentifier: async (identifier: string): Promise<string[]> => {
    const url = `/personal-books/authors/${encodeURIComponent(identifier)}`;
    const response = await api.get<string[]>(url);
    return response.data;
  },

  // GET /personal-books/{id} - Get personal book by ID
  getPersonalBookById: async (id: string): Promise<PersonalBookResponse> => {
    const response = await api.get<PersonalBookResponse>(`/personal-books/${id}`);
    return response.data;
  },

  // ADMIN ENDPOINTS

  // POST /admin/batch-create - Admin batch create personal books
  adminBatchCreatePersonalBooks: async (batchRequests: AdminPersonalBookBatchRequest[]): Promise<PersonalBook[]> => {
    const response = await api.post<PersonalBook[]>('/personal-books/admin/batch-create', batchRequests);
    return response.data;
  }

  
};


export default personalBooksApi;