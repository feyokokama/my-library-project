export interface GlobalBook {
  id: string;
  title: string;
  authors?: string[];   // <-- array of authors, optional
  description?: string;      
  coverUrl?: string | null;  
  keywords?: string[];       
  submittedBy?: string;
  approvedBy?: string;
  submittedAt?: string;      

  addedCount?: number;  // optional property
}

export interface GlobalBookUpdateRequest {
  title: string;
  authors: string[];      // At least one author required
  description?: string;   // Optional, max 1000 chars
  coverUrl?: string;      // Optional URL string
  keywords: string[];     // At least one keyword required
}
