import React, { useEffect, useState } from "react";
import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import api from "./services/api";
import type { User } from "./types/User";
import LoginButton from "./components/LoginButton";
import Navbar from "./components/Navbar";
import Home from "./pages/Home";
import GlobalBooks from "./pages/GlobalBooks";
import SuggestedBooks from "./pages/SuggestedBooks";
import PersonalBooks from "./pages/PersonalBooks";
import BookDetail from "./pages/BookDetail";
import { UserProvider, useUserContext } from "./context/UserContext";
import "./global.css";
import UsersList from "./pages/UsersList";
import SpinningBook from "./pages/SpinningBook"; // ✅ import the new page

const DEFAULT_BG = "#000000";
const DEFAULT_TEXT = "#7fff00"; // hex equivalent of chartreuse

const AppContent: React.FC = () => {
  const { user, loading } = useUserContext();
  const [bgColor, setBgColor] = useState(
    () => localStorage.getItem("bgColor") || DEFAULT_BG
  );
  const [textColor, setTextColor] = useState(
    () => localStorage.getItem("textColor") || DEFAULT_TEXT
  );

  useEffect(() => {
    document.documentElement.style.backgroundColor = bgColor;
    document.documentElement.style.color = textColor;
    document.documentElement.style.setProperty("--text-color", textColor);
    document.documentElement.style.setProperty("--background-color", bgColor);
    document.body.style.backgroundColor = bgColor;
    document.body.style.color = textColor;

    localStorage.setItem("bgColor", bgColor);
    localStorage.setItem("textColor", textColor);
  }, [bgColor, textColor]);

  const resetColors = () => {
    setBgColor(DEFAULT_BG);
    setTextColor(DEFAULT_TEXT);
  };

  if (loading) return <p>Loading...</p>;
  if (!user) return <LoginButton />;

  return (
    <Router>
      <Navbar
        bgColor={bgColor}
        textColor={textColor}
        setBgColor={setBgColor}
        setTextColor={setTextColor}
        resetColors={resetColors}
      />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/global-books" element={<GlobalBooks />} />
        <Route path="/suggested-books" element={<SuggestedBooks />} />
        <Route path="/personal-books" element={<PersonalBooks defaultIdentifier={user.email} />} />
        <Route path="/personal-books/:identifier" element={<PersonalBooks />} />
        <Route path="/book-details/:id" element={<BookDetail />} />
        <Route path="/users-list" element={<UsersList />} />
        <Route path="/spinning-book" element={<SpinningBook />} /> {/* ✅ new route */}
      </Routes>
    </Router>
  );
};

const App: React.FC = () => (
  <UserProvider>
    <AppContent />
  </UserProvider>
);

export default App;
