import React, { useState, useEffect } from 'react';

interface EditablePageInfoProps {
  currentPage: number;
  totalPages: number;
  onChangeCurrent: (newCurrent: number) => void;
  onChangeTotal: (newTotal: number) => void;
  editing?: boolean;
  minCurrent?: number;
  maxCurrent?: number;
  minTotal?: number;
  maxTotal?: number;
}

const EditablePageInfo: React.FC<EditablePageInfoProps> = ({
  currentPage,
  totalPages,
  onChangeCurrent,
  onChangeTotal,
  editing: externalEditing,
  minCurrent = 0,
  maxCurrent = 99999,
  minTotal = 1,
  maxTotal = 99999,
}) => {
  const [tempCurrent, setTempCurrent] = useState<number | ''>(currentPage);
  const [tempTotal, setTempTotal] = useState<number | ''>(totalPages);

  useEffect(() => {
    setTempCurrent(currentPage);
  }, [currentPage]);

  useEffect(() => {
    setTempTotal(totalPages);
  }, [totalPages]);

  const isEditing = externalEditing ?? false;

  const handleCurrentChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = e.target.value;
    if (val === '') {
      setTempCurrent('');
      return;
    }
    const num = parseInt(val, 10);
    if (!isNaN(num) && num >= minCurrent && num <= (tempTotal as number)) {
      setTempCurrent(num);
      onChangeCurrent(num);
    }
  };

  const handleTotalChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = e.target.value;
    if (val === '') {
      setTempTotal('');
      return;
    }
    const num = parseInt(val, 10);
    if (!isNaN(num) && num >= minTotal && num <= maxTotal) {
      setTempTotal(num);
      if ((tempCurrent as number) > num) onChangeCurrent(num);
      onChangeTotal(num);
    }
  };

  const handleCurrentBlur = () => {
    if (tempCurrent === '') {
      setTempCurrent(currentPage);
    }
  };

  const handleTotalBlur = () => {
    if (tempTotal === '') {
      setTempTotal(totalPages);
    }
  };

  return (
    <div>
      {isEditing ? (
        <>
          <input
            type="number"
            value={tempCurrent}
            min={minCurrent}
            max={tempTotal as number}
            onChange={handleCurrentChange}
            onBlur={handleCurrentBlur}
            style={{
              border: 'none',
              borderBottom: '1px solid var(--text-color, #333)',
              background: 'transparent',
              color: 'var(--text-color, #333)',
              paddingRight: '0'
            }}
            onWheel={(e) => e.currentTarget.blur()}
          />
          <span>/</span>
          <input
            type="number"
            value={tempTotal}
            min={minTotal}
            max={maxTotal}
            onChange={handleTotalChange}
            onBlur={handleTotalBlur}
            style={{
              border: 'none',
              borderBottom: '1px solid var(--text-color, #333)',
              background: 'transparent',
              color: 'var(--text-color, #333)',
              paddingRight: '0'
            }}
            onWheel={(e) => e.currentTarget.blur()}
          />
        </>
      ) : (
        <span>
          {currentPage} / {totalPages}
        </span>
      )}
      <span> pages</span>
    </div>
  );
};

export default EditablePageInfo;