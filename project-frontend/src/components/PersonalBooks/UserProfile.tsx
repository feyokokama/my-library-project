import React, { useState, useEffect, useRef } from "react";
import type { User } from "../../types/User";
import { useUserContext } from "../../context/UserContext";
import userApi from "../../services/userApi";
import { useNavigate } from "react-router-dom";
import "../../global.css"

interface UserProfileProps {
  identifier: string;
}

const UserProfile: React.FC<UserProfileProps> = ({ identifier }) => {
  const { user: loggedUser, setUser } = useUserContext();
  const [user, setLocalUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const navigate = useNavigate(); // ← Add this

  const [editing, setEditing] = useState(false);
  const [tempSettings, setTempSettings] = useState({
    nickname: "",
    dashboardVisible: false,
    booksVisible: false,
    profileVisible: false
  });
  
  const lastFetchedIdentifier = useRef<string | null>(null);
  const abortControllerRef = useRef<AbortController | null>(null);

  useEffect(() => {
    const fetchUser = async () => {
      if (abortControllerRef.current) {
        abortControllerRef.current.abort();
      }

      if (lastFetchedIdentifier.current === identifier) {
        return;
      }

      lastFetchedIdentifier.current = identifier;
      
      setLoading(true);
      setError(null);
      setLocalUser(null);

      abortControllerRef.current = new AbortController();

      try {
        const fetchedUser = await userApi.getUserInfo(identifier);
        setLocalUser(fetchedUser);

        if (fetchedUser.email === loggedUser?.email) {
          setTempSettings({
            nickname: fetchedUser.nickname || "",
            dashboardVisible: fetchedUser.dashboardVisible,
            booksVisible: fetchedUser.booksVisible,
            profileVisible: fetchedUser.profileVisible
          });
        }
      } catch (err: any) {
        if (err.name === 'AbortError') return;
        if (err.response?.status === 404) setError("User not found.");
        else setError("Erro ao buscar usuário");
      } finally {
        setLoading(false);
        abortControllerRef.current = null;
      }
    };

    if (identifier) {
      fetchUser();
    }

    return () => {
      if (abortControllerRef.current) {
        abortControllerRef.current.abort();
        abortControllerRef.current = null;
      }
    };
  }, [identifier]);

  useEffect(() => {
    if (user && loggedUser && user.email === loggedUser.email) {
      setTempSettings({
        nickname: user.nickname || "",
        dashboardVisible: user.dashboardVisible,
        booksVisible: user.booksVisible,
        profileVisible: user.profileVisible
      });
    }
  }, [user, loggedUser]);

  const isLoggedUser = user?.email === loggedUser?.email;

  const handleSave = async () => {
    if (!isLoggedUser || !user) return;
    
    // Frontend validation before sending to backend
    if (tempSettings.nickname) {
      // Check length
      if (tempSettings.nickname.length < 1 || tempSettings.nickname.length > 30) {
        alert("Nickname must be between 1 and 30 characters");
        return;
      }
      
      // Check characters
      if (!/^[A-Za-z0-9_-]+$/.test(tempSettings.nickname)) {
        alert("Nickname can only contain letters, numbers, underscores, and hyphens");
        return;
      }
    }

    try {
      const updatedUser: User = await userApi.updateUserSettings({
        userId: user.email,
        nickname: tempSettings.nickname,
        dashboardVisible: tempSettings.dashboardVisible,
        booksVisible: tempSettings.booksVisible,
        profileVisible: tempSettings.profileVisible
      });

      const userWithOriginalEmail = { ...updatedUser, email: user.email };
      setLocalUser(userWithOriginalEmail);
      setUser(userWithOriginalEmail);
      setEditing(false);

      if (updatedUser.nickname && updatedUser.nickname !== user.nickname) {
        navigate(`/personal-books/${encodeURIComponent(updatedUser.nickname)}`, {
          replace: true
        });
      }
      
    } catch (err: any) {
      console.error("Failed to update settings", err);

      if (err.response?.data?.error) {
        alert(err.response.data.error);
      } else if (err.response?.data?.message) {
        alert(err.response.data.message);
      } else {
        alert("Failed to update settings. Please try again.");
      }
    }

  };


  const handleCancel = () => {
    if (!user) return;
    setTempSettings({
      nickname: user.nickname || "",
      dashboardVisible: user.dashboardVisible,
      booksVisible: user.booksVisible,
      profileVisible: user.profileVisible
    });
    setEditing(false);
  };

  const handleToggle = (field: "dashboardVisible" | "booksVisible" | "profileVisible") => {
    setTempSettings(prev => ({
      ...prev,
      [field]: !prev[field]
    }));
  };

  const handleLogout = () => {
    window.location.href = "http://localhost:8080/logout";
  };

  if (loading) {
    return <div>Carregando perfil do usuário...</div>;
  }

  return (
    <div className="container" style={{ display: "flex" }}>
      <div className="column" style={{ flex: 1.25 }}>
        {error && <p style={{ color: "red" }}>{error}</p>}

        {user && (
          <>
            <div style={{ marginTop: "1em", display: "flex", alignItems: "center", gap: "0.5em" }}>
              <strong>Nickname:</strong>
              {editing && isLoggedUser ? (
                <input 
                  type="text" 
                  value={tempSettings.nickname} 
                  onChange={(e) => setTempSettings(prev => ({ ...prev, nickname: e.target.value }))} 
                />
              ) : (
                <span>{user.nickname || "(none)"}</span>
              )}
            </div>

            <p><strong>Email:</strong> {user.email}</p>
            <p><strong>Name:</strong> {user.name}</p>
            <p><strong>Admin:</strong> {user.isAdmin ? "Yes" : "No"}</p>
            {user.joinedAt && <p><strong>Joined At:</strong> {new Date(user.joinedAt).toLocaleDateString()}</p>}
          </>
        )}
      </div>

      {user && isLoggedUser && (
        <div className="column" style={{ flex: 0.75 }}>
          {/* Edit/Save/Cancel Buttons */}
          <div style={{ marginBottom: "1rem" }}>
            {!editing ? (
              <button onClick={() => setEditing(true)}>Edit</button>
            ) : (
              <>
                <button onClick={handleSave}>Save</button>
                <button onClick={handleCancel}>Cancel</button>
              </>
            )}
          </div>

          <details open={editing}>
            <summary>Visibility Settings</summary>
            <fieldset style={{ marginTop: "0.5rem" }}>
              <label>
                <input
                  type="checkbox"
                  checked={editing ? tempSettings.dashboardVisible : user.dashboardVisible}
                  onChange={() => handleToggle("dashboardVisible")}
                  disabled={!editing}
                />
                Dashboard Visible for others
              </label>
              <br />
              <label>
                <input
                  type="checkbox"
                  checked={editing ? tempSettings.booksVisible : user.booksVisible}
                  onChange={() => handleToggle("booksVisible")}
                  disabled={!editing}
                />
                Books Visible for others
              </label>
              <br />
              <label>
                <input
                  type="checkbox"
                  checked={editing ? tempSettings.profileVisible : user.profileVisible}
                  onChange={() => handleToggle("profileVisible")}
                  disabled={!editing}
                />
                Profile Visible for others
              </label>
            </fieldset>
          </details>
          <div className="spacer" />
          <button onClick={handleLogout}>Logout</button>
        </div>
      )}
    </div>
  );
};

export default UserProfile;