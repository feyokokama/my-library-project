import React from "react";
import { Link } from "react-router-dom";
import "../styles/Navbar.css";

type Props = {
  bgColor: string;          // current background color
  textColor: string;        // current text color
  setBgColor: (color: string) => void;
  setTextColor: (color: string) => void;
  resetColors: () => void;
};

const Navbar: React.FC<Props> = ({
  bgColor,
  textColor,
  setBgColor,
  setTextColor,
  resetColors
}) => {
  return (
    <nav className="navbar">
      <Link to="/" className="nav-link">Home</Link>
      <Link to="/global-books" className="nav-link">Global Books</Link>
      <Link to="/personal-books" className="nav-link">Personal Books</Link>
      <Link to="/suggested-books" className="nav-link">Suggested Books</Link>
      <Link to="/users-list" className="nav-link">Users List</Link>

      <label className="color-label">
        BG:
        <input
          type="color"
          value={bgColor}           // controlled input
          onChange={(e) => setBgColor(e.target.value)}
          className="color-input"
          style={{marginLeft: "5px"}}
        />
      </label>

      <label className="color-label">
        Text:
        <input
          type="color"
          value={textColor}         // controlled input
          onChange={(e) => setTextColor(e.target.value)}
          className="color-input"
          style={{marginLeft: "5px"}}
        />
      </label>

      <button onClick={resetColors}>
        Reset Colors
      </button>
    </nav>
  );
};

export default Navbar;
