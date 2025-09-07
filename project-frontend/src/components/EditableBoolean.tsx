import React, { useState, useEffect } from 'react';

interface EditableBooleanProps {
  label: string;
  value: boolean;
  onChange: (newValue: boolean) => void; // live update
  editing?: boolean; // controlled editing mode
}

const EditableBoolean: React.FC<EditableBooleanProps> = ({ label, value, onChange, editing: externalEditing }) => {
  const [checked, setChecked] = useState<boolean>(value);

  useEffect(() => {
    setChecked(value);
  }, [value]);

  const isEditing = externalEditing ?? false;

  const handleToggle = () => {
    const newValue = !checked;
    setChecked(newValue);
    onChange(newValue);
  };

  return (
    <div style={{ cursor: isEditing ? 'pointer' : 'default', display: 'flex', alignItems: 'center', gap: 4 }}>
      <input
        type="checkbox"
        checked={checked}
        onChange={isEditing ? handleToggle : undefined}
        disabled={!isEditing}
      />
      {label}
    </div>
  );
};

export default EditableBoolean;
