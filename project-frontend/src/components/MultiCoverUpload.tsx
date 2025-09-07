import React, { useState } from 'react';

interface MultiCoverUploadProps {
  onFilesChange?: (files: { front?: File; back?: File; side?: File }) => void;
}

const MultiCoverUpload: React.FC<MultiCoverUploadProps> = ({ onFilesChange }) => {
  const [files, setFiles] = useState<{ front?: File; back?: File; side?: File }>({});
  const [error, setError] = useState<string | null>(null);

  const handleFileChange = (type: 'front' | 'back' | 'side') => (e: React.ChangeEvent<HTMLInputElement>) => {
    if (!e.target.files || e.target.files.length === 0) return;
    
    const file = e.target.files[0];
    
    // Basic validation
    if (!file.type.startsWith('image/')) {
      setError('Please select an image file');
      return;
    }
    
    setError(null);
    
    const newFiles = { ...files, [type]: file };
    setFiles(newFiles);
    
    if (onFilesChange) {
      onFilesChange(newFiles);
    }
  };

  const labelMap = {
    front: 'Front Cover',
    back: 'Back Cover', 
    side: 'Side Cover',
  };

  return (
    <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
      {(['front', 'back', 'side'] as const).map((type) => (
        <div key={type}>
          <label 
            htmlFor={`file-input-${type}`}
            style={{ 
              cursor: 'pointer', 
              display: 'block', 
            }}
          >
            {labelMap[type]}
          </label>
          <input
            id={`file-input-${type}`}
            type="file"
            accept="image/*"
            onChange={handleFileChange(type)}
            style={{ display: 'none' }}
          />
          {files[type] && (
            <div style={{ fontSize: '12px'}}>
              ✓ {files[type]!.name}
            </div>
          )}
        </div>
      ))}
      {error && <span style={{ color: 'red', fontSize: '12px' }}>{error}</span>}
    </div>
  );
};

export default MultiCoverUpload;