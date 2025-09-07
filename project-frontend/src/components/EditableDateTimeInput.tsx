import React, { useState, useEffect } from 'react';

interface EditableDateTimeInputProps {
  value: string | null;
  onChange: (newValue: string | null) => void;
  label: string;
  editing?: boolean;
}

const EditableDateTimeInput: React.FC<EditableDateTimeInputProps> = ({
  value,
  onChange,
  label,
  editing: externalEditing,
}) => {
  const [tempValue, setTempValue] = useState<string>('');

  useEffect(() => {
    if (value) {
      try {
        const date = new Date(value);
        if (!isNaN(date.getTime())) {
          const yyyy = date.getFullYear();
          const mm = String(date.getMonth() + 1).padStart(2, '0');
          const dd = String(date.getDate()).padStart(2, '0');
          setTempValue(`${yyyy}-${mm}-${dd}`);
        }
      } catch (error) {
        setTempValue('');
      }
    } else {
      setTempValue('');
    }
  }, [value]);

  const isEditing = externalEditing ?? false;

  const handleBlur = () => {
    if (tempValue === '') {
      onChange(null);
      return;
    }

    const dateRegex = /^(\d{4})-(\d{2})-(\d{2})$/;
    const match = tempValue.match(dateRegex);
    
    if (!match) {
      revertToOriginal();
      return;
    }

    const [, year, month, day] = match;
    const yearNum = parseInt(year, 10);
    const monthNum = parseInt(month, 10) - 1;
    const dayNum = parseInt(day, 10);

    if (monthNum < 0 || monthNum > 11 || dayNum < 1 || dayNum > 31) {
      revertToOriginal();
      return;
    }

    const date = new Date(Date.UTC(yearNum, monthNum, dayNum, 12, 0, 0));
    onChange(date.toISOString());
  };

  const revertToOriginal = () => {
    if (value) {
      const date = new Date(value);
      const yyyy = date.getFullYear();
      const mm = String(date.getMonth() + 1).padStart(2, '0');
      const dd = String(date.getDate()).padStart(2, '0');
      setTempValue(`${yyyy}-${mm}-${dd}`);
    } else {
      setTempValue('');
      onChange(null);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter') {
      handleBlur();
    }
  };

  return (
    <div>
      <strong>{label}:</strong>{' '}
      {isEditing ? (
        // In EditableDateTimeInput.tsx, remove autoFocus:
        <input
          type="date"
          value={tempValue}
          onChange={e => setTempValue(e.target.value)}
          onBlur={handleBlur}
          onKeyPress={handleKeyPress}
          style={{
            border: 'none',
            borderBottom: '1px solid var(--text-color, #333)',
            background: 'transparent',
            color: 'var(--text-color, #333)',
            padding: '2px 0',
            outline: 'none'
          }}
          // REMOVE THIS: autoFocus
        />
      ) : (
        <span style={{ padding: '2px 0', color: 'var(--text-color, #333)' }}>
          {value ? new Date(value).toLocaleDateString() : <i>Click to set {label.toLowerCase()}</i>}
        </span>
      )}
    </div>
  );
};

export default EditableDateTimeInput;