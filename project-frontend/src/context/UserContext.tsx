// src/context/UserContext.tsx
import React, { createContext, useContext, useState, useEffect, useRef } from "react";
import type { User } from "../types/User";
import userApi from "../services/userApi";

type UserContextType = {
  user: User | null;
  setUser: React.Dispatch<React.SetStateAction<User | null>>;
  loading: boolean;
};

const UserContext = createContext<UserContextType | undefined>(undefined);

export const UserProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  const fetchedRef = useRef(false); // <--- ref to block duplicate fetches

  useEffect(() => {
    if (fetchedRef.current) return; // Already fetched, skip
    fetchedRef.current = true;

    userApi.getCurrentUser()
      .then(fetchedUser => setUser(fetchedUser))
      .catch(err => console.error(err))
      .finally(() => setLoading(false));
  }, []);

  return (
    <UserContext.Provider value={{ user, setUser, loading }}>
      {children}
    </UserContext.Provider>
  );
};

export const useUserContext = () => {
  const context = useContext(UserContext);
  if (!context) throw new Error("useUserContext must be used within a UserProvider");
  return context;
};
