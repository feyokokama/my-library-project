// types/PersonalBook.ts

// --- TIPOS ---

export type BookCategory =
  | "FICTION"
  | "NON_FICTION"
  | "MYSTERY"
  | "ROMANCE"
  | "SCIENCE_FICTION"
  | "FANTASY"
  | "BIOGRAPHY"
  | "HISTORY"
  | "SELF_HELP"
  | "BUSINESS"
  | "TECHNOLOGY"
  | "COOKING"
  | "TRAVEL"
  | "CHILDREN"
  | "YOUNG_ADULT"
  | "POETRY"
  | "DRAMA"
  | "REFERENCE";

export type BookFormat =
  | "HARDCOVER"
  | "PAPERBACK"
  | "EBOOK"
  | "AUDIOBOOK"
  | "PDF"
  | "KINDLE"
  | "AUDIOBOOK_CD"
  | "AUDIOBOOK_MP3";

export type BookLanguage =
  | "EN"  // English
  | "ES"  // Spanish
  | "FR"  // French
  | "DE"  // German
  | "IT"  // Italian
  | "PT"; // Portuguese

export type BookReadingStatus =
  | "TO_READ"
  | "READING"
  | "COMPLETED"
  | "ON_HOLD"
  | "DROPPED"
  | "DNF"; // Did Not Finish

export type SortField =
  | "title"
  | "createdAt"
  | "rating"
  | "publisher"
  | "importedAt"
  | "lastUpdatedAt"
  | "totalPages";

export type SortDirection = "asc" | "desc";

// --- ARRAYS PARA ITERAÇÃO ---

export const BOOK_CATEGORIES: BookCategory[] = [
  "FICTION", "NON_FICTION", "MYSTERY", "ROMANCE", "SCIENCE_FICTION", "FANTASY",
  "BIOGRAPHY", "HISTORY", "SELF_HELP", "BUSINESS", "TECHNOLOGY", "COOKING",
  "TRAVEL", "CHILDREN", "YOUNG_ADULT", "POETRY", "DRAMA", "REFERENCE"
];

export const BOOK_FORMATS: BookFormat[] = [
  "HARDCOVER", "PAPERBACK", "EBOOK", "AUDIOBOOK", "PDF", "KINDLE",
  "AUDIOBOOK_CD", "AUDIOBOOK_MP3"
];

export const BOOK_LANGUAGES: BookLanguage[] = [
  "EN", "ES", "FR", "DE", "IT", "PT"
];

export const BOOK_READING_STATUSES: BookReadingStatus[] = [
  "TO_READ", "READING", "COMPLETED", "ON_HOLD", "DROPPED", "DNF"
];

export const SORT_FIELDS: SortField[] = [
  "title", "createdAt", "rating", "publisher", "importedAt", "lastUpdatedAt", "totalPages"
];

export const SORT_DIRECTIONS: SortDirection[] = [
  "asc", "desc"
];

// --- INTERFACES ---

export interface PersonalBook {
  id: string;
  userId: string;
  globalBookId: string;

  title: string;
  authors: string[];
  publisher?: string;
  description?: string;

  frontCoverUrl?: string;
  backCoverUrl?: string;
  sideCoverUrl?: string;

  keywords?: string[];
  rating?: number;

  categories?: BookCategory[];
  notes?: string;

  importedAt?: string;  // ISO date string
  startedAt?: string;
  finishedAt?: string;
  lastUpdatedAt?: string;

  readingStatus?: BookReadingStatus;
  favorite: boolean;
  totalPages?: number;
  currentPage?: number;
  format?: BookFormat;
  language?: BookLanguage;
  shared: boolean;
  includeInGlobalStats: boolean;
  rightToLeft: boolean;

  pageColor: string;
}

export interface PersonalBookRequest {
  title: string;
  authors: string[];

  publisher?: string;
  description?: string;

  frontCoverUrl?: string;
  backCoverUrl?: string;
  sideCoverUrl?: string;

  keywords?: string[];
  rating?: number;

  categories?: BookCategory[];
  notes?: string;

  startedAt?: string;
  finishedAt?: string;
  lastUpdatedAt?: string;

  readingStatus?: BookReadingStatus;
  favorite?: boolean;
  format?: BookFormat;
  language?: BookLanguage;
  shared?: boolean;
  includeInGlobalStats?: boolean;
  rightToLeft?: boolean;
  pageColor?: string;

  totalPages?: number;
  currentPage?: number;
}



export interface PersonalBookResponse {
  id: string;
  globalBookId?: string;
  userId?: string;
  title: string;
  authors: string[];
  publisher?: string;
  description?: string;
  frontCoverUrl?: string;
  backCoverUrl?: string;
  sideCoverUrl?: string;
  keywords?: string[];
  rating?: number;
  categories?: BookCategory[];
  notes?: string;
  importedAt?: string; // ISO date string
  startedAt?: string;
  finishedAt?: string;
  lastUpdatedAt?: string;
  readingStatus?: BookReadingStatus;
  favorite?: boolean;
  totalPages?: number;
  currentPage?: number;
  format?: BookFormat;
  language?: BookLanguage;
  shared?: boolean;
  includeInGlobalStats?: boolean;
  rightToLeft: boolean;


  pageColor: string;
}
