// src/components/UsersList.tsx
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import userApi from "../services/userApi";
import type { User } from "../types/User";

const UsersList: React.FC = () => {
  const [users, setUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Filters that user edits
  const [pendingSortBy, setPendingSortBy] = useState<"nickname" | "joinedAt">("joinedAt");
  const [pendingDirection, setPendingDirection] = useState<"asc" | "desc">("asc");

  // Filters actually applied
  const [appliedSortBy, setAppliedSortBy] = useState<"nickname" | "joinedAt">("joinedAt");
  const [appliedDirection, setAppliedDirection] = useState<"asc" | "desc">("asc");

  const fetchUsers = async (sortBy: "nickname" | "joinedAt", direction: "asc" | "desc") => {
    try {
      setLoading(true);
      const usersData = await userApi.getAllUsers(sortBy, direction);
      setUsers(usersData);
    } catch (err) {
      console.error(err);
      setError("Failed to fetch users");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers(appliedSortBy, appliedDirection);
  }, [appliedSortBy, appliedDirection]);

  if (loading) return <p>Loading users...</p>;
  if (error) return <p>{error}</p>;
  if (!users.length) return <p>No users found.</p>;

  return (
    <div className="container">
      {/* Users list */}
      <div className="column" style={{ flex: 1.25 }}>
        <p className="font-big">Users List</p>
        <ul>
          {users.map((user) => (
            <li key={user.email}>
              <Link
                to={`/personal-books/${encodeURIComponent(user.nickname || user.email)}`}
                className="nav-link"
              >
                {user.nickname || user.email}
              </Link>
            </li>
          ))}
        </ul>
      </div>

      {/* Sorting controls */}
      <div className="column" style={{ flex: 0.75 }}>

        {/* Apply / Reset */}
        <div>
          <button
            type="button"
            onClick={() => {
              setAppliedSortBy(pendingSortBy);
              setAppliedDirection(pendingDirection);
            }}
          >
            Apply Filters
          </button>
          <button
            type="button"
            onClick={() => {
              // Reset only the UI filters (does not fetch)
              setPendingSortBy("joinedAt");
              setPendingDirection("asc");
            }}
          >
            Reset Filters
          </button>
        </div>

        <div className="spacer" />

        <div>
          <label>Sort by: </label>
          <select
            value={pendingSortBy}
            onChange={(e) => setPendingSortBy(e.target.value as "nickname" | "joinedAt")}
          >
            <option value="nickname">Nickname</option>
            <option value="joinedAt">Joined At</option>
          </select>
        </div>

        <div className="spacer" />

        <div>
          <label>Direction: </label>
          <select
            value={pendingDirection}
            onChange={(e) => setPendingDirection(e.target.value as "asc" | "desc")}
          >
            <option value="asc">Ascending</option>
            <option value="desc">Descending</option>
          </select>
        </div>
      </div>
    </div>
  );
};

export default UsersList;
