import React, { useEffect, useState } from "react";
import { useUserContext } from "../context/UserContext";
import userApi from "../services/userApi";
import "../global.css";

const Home: React.FC = () => {
  const { user, setUser } = useUserContext();
  const [loading, setLoading] = useState(false);
  const [editingNickname, setEditingNickname] = useState(false);
  const [nickname, setNickname] = useState("");

  // keep nickname state in sync with user when it loads
  useEffect(() => {
    if (user?.nickname) {
      setNickname(user.nickname);
    }
  }, [user]);

  if (!user) return <p>Loading...</p>;

  const handleLogout = () => {
    window.location.href = "http://localhost:8080/logout";
  };

  const handleNicknameSave = async () => {
    if (!nickname.trim()) return;
    try {
      setLoading(true);
      await userApi.updateNickname(nickname);
      const updatedUser = await userApi.getCurrentUser();
      setUser(updatedUser);
      setEditingNickname(false);
    } catch (err) {
      console.error("Failed to update nickname", err);
    } finally {
      setLoading(false);
    }
  };

  const handleDashboardToggle = async () => {
    try {
      setLoading(true);
      await userApi.updateDashboardVisibility(!user.dashboardVisible);
      const updatedUser = await userApi.getCurrentUser();
      setUser(updatedUser);
    } catch (err) {
      console.error("Failed to update dashboard visibility", err);
    } finally {
      setLoading(false);
    }
  };

  const handleBooksToggle = async () => {
    try {
      setLoading(true);
      await userApi.updateBooksVisibility(!user.booksVisible);
      const updatedUser = await userApi.getCurrentUser();
      setUser(updatedUser);
    } catch (err) {
      console.error("Failed to update books visibility", err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container" style={{ display: "flex"}}>
      {/* Left Column */}
      <div className="column" style={{ flex: 1.25 }}>

        <div style={{ marginTop: "1em", display: "flex", alignItems: "center", gap: "0.5em" }}>
          <strong>Nickname:</strong>
          {editingNickname ? (
            <>
              <input
                type="text"
                value={nickname}
                onChange={(e) => setNickname(e.target.value)}
              />
              <button onClick={handleNicknameSave} disabled={loading}>
                Save
              </button>
            </>
          ) : (
            <>
              <span>{user.nickname || "(none)"}</span>
              <button onClick={() => setEditingNickname(true)}>Edit</button>
            </>
          )}
        </div>

        <p><strong>Email:</strong> {user.email}</p>
        <p><strong>Admin:</strong> {user.isAdmin ? "Yes" : "No"}</p>
        {user.joinedAt && (
          <p><strong>Joined At:</strong> {new Date(user.joinedAt).toLocaleDateString()}</p>
        )}
      </div>

      {/* Right Column */}
      <div className="column" style={{ flex: 0.75, display: "flex", flexDirection: "column"}}>
        <details>
          <summary>Settings</summary>
          <fieldset style={{ marginTop: "0.5rem" }}>
            <label>
              <input
                type="checkbox"
                checked={!!user.dashboardVisible}
                onChange={handleDashboardToggle}
                disabled={loading}
              />
              Dashboard Visible for others
            </label>
            <br />
            <label>
              <input
                type="checkbox"
                checked={!!user.booksVisible}
                onChange={handleBooksToggle}
                disabled={loading}
              />
              Books Visible for others
            </label>
          </fieldset>
        </details>

        <div className="spacer"/>

        <button onClick={handleLogout}>Logout</button>
      </div>
    </div>
  );

};

export default Home;
