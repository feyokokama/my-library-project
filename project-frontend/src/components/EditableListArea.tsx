import React, { useState, useEffect } from 'react';

interface EditableListAreaProps {
  label: string;
  values: string[];
  onChange: (newValues: string[]) => void; // updates parent
  editing?: boolean;
}

const EditableListArea: React.FC<EditableListAreaProps> = ({
  label,
  values,
  onChange,
  editing: externalEditing
}) => {
  const [tempValue, setTempValue] = useState(values.join(', '));

  useEffect(() => {
    setTempValue(values.join(', '));
  }, [values]);

  const isEditing = externalEditing ?? false;

  const handleBlur = () => {
    const newValues = tempValue
      .split(',')
      .map(s => s.trim())
      .filter(s => s.length > 0);
    onChange(newValues);
  };

  return (
    <div>
      <strong>{label}</strong>
      {isEditing ? (
        <textarea
          value={tempValue}
          onChange={(e) => setTempValue(e.target.value)} // local typing
          onBlur={handleBlur} // commit when user leaves
          rows={3}
          placeholder={`Enter ${label.toLowerCase()} separated by commas`}
          autoFocus
        />
      ) : (
        <span
          style={{
            flex: 1,
          }}
        >
          {values.length > 0 ? values.join(', ') : <i>No {label.toLowerCase()} set</i>}
        </span>
      )}
    </div>
  );
};

export default EditableListArea;
