import React, { useState, useEffect } from 'react';

interface EditableSelectProps<T extends string> {
  label: string;
  value: T | '';
  options: T[];
  onChange: (newValue: T) => void; // live update like others
  editing?: boolean; // external editing mode
  displayFn?: (val: T) => string;
}

function EditableSelect<T extends string>({
  label,
  value,
  options,
  onChange,
  editing: externalEditing,
  displayFn,
}: EditableSelectProps<T>) {
  const [tempValue, setTempValue] = useState<T | ''>(value);

  useEffect(() => {
    setTempValue(value);
  }, [value]);

  const isEditing = externalEditing ?? false;

  const handleChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const newValue = e.target.value as T;
    setTempValue(newValue);
    onChange(newValue);
  };

  return (
    <div>
      <strong>{label}:</strong>{' '}
      {isEditing ? (
        <select value={tempValue} onChange={handleChange} autoFocus>
          <option value="">-- Select {label} --</option>
          {options.map(opt => (
            <option key={opt} value={opt}>
              {displayFn ? displayFn(opt) : opt}
            </option>
          ))}
        </select>
      ) : (
        <span
          style={{
            padding: '2px 4px',
          }}
        >
          {value ? (displayFn ? displayFn(value) : value) : <i>Click to edit {label.toLowerCase()}</i>}
        </span>
      )}
    </div>
  );
}

export default EditableSelect;
