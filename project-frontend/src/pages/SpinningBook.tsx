// SpinningBook.tsx
import React from "react";
import { useLocation } from "react-router-dom";
import Book3D from "../components/Book3D"; // make sure path is correct
import "../global.css"

interface CoverState {
  frontCover?: string;
  backCover?: string;
  sideCover?: string;
  pageColor?: string;
  rightToLeft?: boolean;
}

const SpinningBook: React.FC = () => {
  const location = useLocation();
  const { frontCover, backCover, sideCover, pageColor, rightToLeft } = location.state as CoverState;

  const maxCoverHeight = 700;
  const minCoverHeight = 600;

  return (
    <div
      style={{
        height: `${minCoverHeight + 600}px`,  // container taller than max book height
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
      }}
    >
      <Book3D
        frontCoverUrl={frontCover}
        backCoverUrl={backCover}
        sideCoverUrl={sideCover}
        rightToLeft={rightToLeft ?? false}
        pageColor={pageColor ?? '#ffffff'}
        maxCoverHeight={maxCoverHeight}
        minCoverHeight={minCoverHeight}
      />
    </div>
  );
};

export default SpinningBook;
