import React, { useState, useRef, useEffect } from 'react';
import "../global.css"

interface EditableMultiSelectProps<T> {
  label: string;
  options: T[];
  value: T[];
  onChange: (newValues: T[]) => void; // live update parent (like others)
  editing?: boolean; // controlled editing mode
}

function EditableMultiSelect<T>({ label, options, value, onChange, editing: externalEditing }: EditableMultiSelectProps<T>) {
  const [tempValue, setTempValue] = useState<T[]>(value);
  const dropdownRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    setTempValue(value);
  }, [value]);

  const isEditing = externalEditing ?? false;

  const toggleOption = (option: T) => {
    let newValues: T[];
    if (tempValue.includes(option)) {
      newValues = tempValue.filter(v => v !== option);
    } else {
      newValues = [...tempValue, option];
    }
    setTempValue(newValues);
    onChange(newValues); // live update parent
  };

  return (
    <div style={{ position: 'relative', display: 'inline-block', width: '95%' }}>
      <strong>{label}:</strong>{' '}
      {isEditing ? (
        <div
          ref={dropdownRef}
          className="dropdown-select"
          style={{
            backgroundColor: 'var(--background-color)',
            padding: '8px',
            zIndex: 10,
            maxHeight: '200px',
            overflowY: 'auto',
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fill, minmax(150px, 1fr))',
            gap: '4px',
          }}
        >
          {options.map(option => (
            <label
              key={String(option)}
              style={{
                display: 'flex',
                alignItems: 'center',
              }}
            >
              <input
                type="checkbox"
                checked={tempValue.includes(option)}
                onChange={() => toggleOption(option)}
              />
              {String(option)}
            </label>
          ))}
        </div>
      ) : (
        <span
          style={{
            padding: '2px 4px'
          }}
        >
          {value.length > 0 ? value.join(', ') : <i>Select {label.toLowerCase()}</i>}
        </span>
      )}
    </div>
  );
}

export default EditableMultiSelect;