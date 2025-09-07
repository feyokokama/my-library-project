import React, { useState } from 'react';
import personalBooksApi from '../services/personalBooksApi';

interface CoverUploadProps {
  bookId: string;
  coverType: 'front' | 'back' | 'side';
  onUploadSuccess?: () => void;
}

const CoverUpload: React.FC<CoverUploadProps> = ({ bookId, coverType, onUploadSuccess }) => {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files.length > 0) {
      const file = e.target.files[0];
      setError(null);
      setLoading(true);

      try {
        await personalBooksApi.updateCover(bookId, file, coverType);
        if (onUploadSuccess) onUploadSuccess();
      } catch (err) {
        console.error(err);
        setError('Failed to upload cover.');
      } finally {
        setLoading(false);
      }
    }
  };

  const labelMap = {
    front: 'Frontcover',
    back: 'Backcover',
    side: 'Sidecover',
  };

  return (
    <div>
      <label 
        htmlFor={`file-input-${coverType}`}
      >
        {loading ? 'Uploading...' : labelMap[coverType]}
      </label>
      <input 
        id={`file-input-${coverType}`}
        type="file" 
        accept="image/*" 
        onChange={handleFileChange}
        disabled={loading}
        style={{ display: 'none'}}
      />
      {error && <span style={{ color: 'red', fontSize: '12px' }}>{error}</span>}
    </div>
  );
};

export default CoverUpload;