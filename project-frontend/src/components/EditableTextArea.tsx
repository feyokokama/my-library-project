import React, { useState, useEffect } from 'react';

interface EditableTextAreaProps {
  label: string;
  value: string;
  onChange: (newValue: string) => void;
  editing?: boolean;
}

const EditableTextArea: React.FC<EditableTextAreaProps> = ({
  label,
  value,
  onChange,
  editing: externalEditing
}) => {
  const [tempValue, setTempValue] = useState(value);

  useEffect(() => {
    setTempValue(value);
  }, [value]);

  const isEditing = externalEditing ?? false;

  // Function to decode HTML entities
  const decodeHtmlEntities = (str: string) => {
    const textarea = document.createElement('textarea');
    textarea.innerHTML = str;
    return textarea.value;
  };

  return (
    <div>
      <strong>{label}</strong>
      {isEditing ? (
        <textarea
          value={tempValue}
          onChange={(e) => {
            setTempValue(e.target.value);
            onChange(e.target.value); // live update parent
          }}
          rows={5}
          placeholder={`Enter ${label.toLowerCase()}`}
          style={{
            width: '100%',
            resize: 'vertical',
          }}
        />
      ) : (
        <span
          style={{
            flex: 1,
            whiteSpace: 'pre-line',
          }}
        >
          {value}
        </span>
      )}
    </div>
  );
};

export default EditableTextArea;
