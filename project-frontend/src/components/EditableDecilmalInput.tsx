import React, { useState, useEffect } from 'react';

interface EditableNumberInputProps {
  value: number;
  onChange: (newValue: number) => void; // live-update parent
  label: string;
  min?: number;
  max?: number;
  editing?: boolean; // controlled editing mode
}

const EditableNumberInput: React.FC<EditableNumberInputProps> = ({
  value,
  onChange,
  label,
  min = 0,
  max = 100,
  editing: externalEditing,
}) => {
  const [tempValue, setTempValue] = useState<string>(String(value));

  useEffect(() => {
    setTempValue(String(value));
  }, [value]);

  const isEditing = externalEditing ?? false;

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = e.target.value;

    // Allow only digits
    if (!/^\d*$/.test(val)) return;

    if (val === '') {
      setTempValue('');
      return;
    }

    const num = parseInt(val, 10);
    if (!isNaN(num) && num >= min && num <= max) {
      setTempValue(val);
      onChange(num);
    }
  };

  const handleBlur = () => {
    let num = parseInt(tempValue, 10);
    if (isNaN(num) || num < min) num = min;
    if (num > max) num = max;
    setTempValue(String(num));
    onChange(num);
  };

  return (
    <div>
      <strong>{label}:</strong>{' '}
      {isEditing ? (
        <input
          type="text"
          value={tempValue}
          onChange={handleChange}
          onBlur={handleBlur}
          style={{ width: 60 }}
          autoFocus
        />
      ) : (
        <span
          onDoubleClick={() => {}}
          style={{ padding: '2px 4px' }}
        >
          {value}
        </span>
      )}
    </div>
  );
};

export default EditableNumberInput;
