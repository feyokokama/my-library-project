import api from './api';
import type { 
  BookCategory, 
  BookFormat, 
  BookLanguage, 
  BookReadingStatus 
} from '../types/PersonalBook';

export interface DashboardStats {
  totalBooks: number;
  statusCount: Record<BookReadingStatus, number>;
  languageCount: Record<BookLanguage, number>;
  formatCount: Record<BookFormat, number>;
  categoryCount: Record<BookCategory, number>;
  authorCount: Record<string, number>;
  meanRating: number;
  medianRating: number;
  favoriteCount?: number;
}

export interface DashboardFilters {
  status?: BookReadingStatus[];
  format?: BookFormat[];
  language?: BookLanguage[];
  categories?: BookCategory[];
  authors?: string[];
  favorite?: boolean;
}




export const personalBooksDashboardApi = {
  // GET /api/dashboard/{identifier} - dashboard for a specific user
  getDashboard: async (identifier: string, filters: DashboardFilters = {}): Promise<DashboardStats> => {
    const queryParams = new URLSearchParams();

    filters.status?.forEach(s => queryParams.append('status', s));
    filters.format?.forEach(f => queryParams.append('format', f));
    filters.language?.forEach(l => queryParams.append('language', l));
    filters.categories?.forEach(c => queryParams.append('categories', c));
    filters.authors?.forEach(a => queryParams.append('authors', a));

    // Add favorite filter
    if (filters.favorite !== undefined) {
      queryParams.append('favorite', String(filters.favorite));
    }

    const url = `/dashboard/${encodeURIComponent(identifier)}?${queryParams.toString()}`;
    const response = await api.get<DashboardStats>(url);
    return response.data;
  },

  getGlobalDashboard: async (filters: DashboardFilters = {}): Promise<DashboardStats> => {
    const queryParams = new URLSearchParams();

    filters.status?.forEach(s => queryParams.append('status', s));
    filters.format?.forEach(f => queryParams.append('format', f));
    filters.language?.forEach(l => queryParams.append('language', l));
    filters.categories?.forEach(c => queryParams.append('categories', c));
    filters.authors?.forEach(a => queryParams.append('authors', a));

    // Add favorite filter
    if (filters.favorite !== undefined) {
      queryParams.append('favorite', String(filters.favorite));
    }

    const url = `/dashboard/global?${queryParams.toString()}`;
    const response = await api.get<DashboardStats>(url);
    return response.data;
  },

};

export default personalBooksDashboardApi;
