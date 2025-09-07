import React, { useEffect, useState, useCallback, useRef } from "react";
import { suggestedBooksApi } from "../services/suggestedBooksApi";
import type { SuggestedBook, SuggestedBookRequest } from "../types/SuggestedBook";
import SuggestedBookForm from "../components/SuggestedBookForm";
import { useUserContext } from "../context/UserContext";
import { Link } from "react-router-dom";

const SuggestedBooks: React.FC = () => {
  const { user } = useUserContext();
  const isAdmin = user?.isAdmin ?? false;

  const [suggestions, setSuggestions] = useState<SuggestedBook[]>([]);
  const [editingSuggestion, setEditingSuggestion] = useState<SuggestedBook | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Filters
  const [view, setView] = useState<"mine" | "all">(isAdmin ? "all" : "mine");
  const [status, setStatus] = useState<"all" | "pending" | "approved" | "rejected">("all");
  const [sortBy, setSortBy] = useState<string>("submittedAt");
  const [direction, setDirection] = useState<"asc" | "desc">("desc");

  // único fetchSuggestions
  const didFetch = useRef(false);

  const fetchSuggestions = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await suggestedBooksApi.filterSuggestions({
        view: view === "mine" ? "my" : "all",
        status,
        sortBy,
        direction,
      });
      setSuggestions(response.data);
    } catch {
      setError("Failed to load suggestions");
    } finally {
      setLoading(false);
    }
  }, [view, status, sortBy, direction]);

  useEffect(() => {
    if (didFetch.current) return; // prevent second call in StrictMode
    didFetch.current = true;
    fetchSuggestions();
  }, [fetchSuggestions]);

  const [advice, setAdvice] = useState<string | null>(null);

  const handleApprove = (id: string) => {
    suggestedBooksApi
      .approveSuggestion(id)
      .then(() => {
        setAdvice("✅ Suggestion approved!");
        setTimeout(() => setAdvice(null), 4000);
        // Optionally refetch the list of suggestions
        fetchSuggestions();
      })
      .catch(() => {
        setAdvice("❌ Failed to approve suggestion.");
        setTimeout(() => setAdvice(null), 4000);
      });
  };


  const handleNewSuggestion = async (data: SuggestedBookRequest) => {
    try {
      await suggestedBooksApi.suggestBook(data);
      fetchSuggestions();
    } catch {
      alert("Failed to submit suggestion");
    }
  };

  const handleUpdateSuggestion = async (data: SuggestedBookRequest) => {
    if (!editingSuggestion) return;
    try {
      await suggestedBooksApi.updateSuggestion(editingSuggestion.id, data);
      setEditingSuggestion(null);
      fetchSuggestions();
    } catch {
      alert("Failed to update suggestion");
    }
  };

  const handleDeleteSuggestion = async (id: string) => {
    if (!window.confirm("Are you sure you want to delete this suggestion?")) return;
    try {
      await suggestedBooksApi.deleteSuggestion(id);
      if (editingSuggestion?.id === id) setEditingSuggestion(null);
      fetchSuggestions();
    } catch {
      alert("Failed to delete suggestion");
    }
  };

  const canEditOrDelete = (suggestion: SuggestedBook) => {
    if (!user) return false;
    if (isAdmin) return suggestion.status === "PENDING";
    return user.email === suggestion.submittedBy && suggestion.status === "PENDING";
  };

  return (
    <div className="container">


      <div className="column" style={{ flex: 1.25 }}>


        <p className="font-big">Suggested Books</p>

        {loading && <p>Loading suggestions...</p>}
        {error && <p style={{ color: "red" }}>{error}</p>}
        {!loading && !error && suggestions.length === 0 && <p>No suggestions found.</p>}
        
      
        <ul>
          {suggestions.map((s) => (
            <li key={s.id}>
              <details>
                <summary>
                  <span className="font-medium">{s.title}</span><span className="font-small"> by {s.authors?.join(", ") || "Unknown"}</span>
                </summary>

                <div className="spacer"/>


                {canEditOrDelete(s) && (
                  <>
                    <button onClick={() => setEditingSuggestion(s)}>Edit</button>
                    <button onClick={() => handleDeleteSuggestion(s.id)}>Delete</button>
                  </>
                )}

                {isAdmin && s.status === "PENDING" && (
                  <button onClick={() => handleApprove(s.id)}>Approve</button>
                )}

                <p className="font-small"><strong>Status:</strong> {s.status}</p>
                <p className="font-small"><strong>Submitted at:</strong> {new Date(s.submittedAt).toLocaleString()}</p>
                <p className="font-small"><strong>Submitted by: </strong>
                  <Link
                    to={`/personal-books/${encodeURIComponent(s.submittedBy ?? '')}`}
                    className="nav-link"
                  >
                    {s.submittedBy ?? 'Unknown'}
                  </Link>
                </p>
                <p className="font-small"><strong>Description:</strong> {s.description}</p>
                <p className="font-small"><strong>Keywords:</strong> {s.keywords?.join(", ") || "Unknown"}</p>

                {s.status === "REJECTED" && s.rejectionReason && (
                  <p><strong>Reason for rejection:</strong> {s.rejectionReason}</p>
                )}

                <div className="hr-spacer"/>

              </details>
            </li>
          ))}
        </ul>
      </div>

      <div className="column" style={{ flex: 0.75 }}>

        <div className="spacer"/>

        <details>
          <summary>
            {editingSuggestion ? "Update Suggestion" : "Add New Suggestion"}
          </summary>


          <div className="spacer"/>

          {editingSuggestion ? (
            <SuggestedBookForm
              initialData={{
                title: editingSuggestion.title,
                authors: editingSuggestion.authors || [],
                description: editingSuggestion.description || "",
                keywords: editingSuggestion.keywords || [],
              }}
              onSubmit={handleUpdateSuggestion}
              onCancel={() => setEditingSuggestion(null)}
              submitLabel="Update Suggestion"
            />
          ) : (
            <SuggestedBookForm
              initialData={{ title: "", authors: [], description: "", keywords: [] }}
              onSubmit={handleNewSuggestion}
              submitLabel="Add Suggestion"
            />
          )}
        </details>
      
        <div className="spacer"/>
        <div className="spacer"/>

        <div>
          <details>
            <summary>Filters & Sorting</summary>
            <fieldset>
              <legend>View & Status</legend>
              {isAdmin && (
                <p>
                  <label>
                    View:{" "}
                    <select value={view} onChange={(e) => setView(e.target.value as any)}>
                      <option value="all">All Suggestions</option>
                      <option value="mine">My Suggestions</option>
                    </select>
                  </label>
                </p>
              )}

              <p>
                <label>
                  Status:{" "}
                  <select value={status} onChange={(e) => setStatus(e.target.value as any)}>
                    <option value="all">All</option>
                    <option value="pending">Pending</option>
                    <option value="approved">Approved</option>
                    <option value="rejected">Rejected</option>
                  </select>
                </label>
              </p>

            </fieldset>

            <fieldset>
              <legend>Sorting</legend>
              <p>
                <label>
                  Sort by:{" "}
                  <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                    <option value="submittedAt">Submission Date</option>
                    <option value="title">Title</option>
                    <option value="author">Author</option>
                  </select>
                </label>
              </p>

              <p>
                <label>
                  Direction:{" "}
                  <select value={direction} onChange={(e) => setDirection(e.target.value as any)}>
                    <option value="asc">Ascending</option>
                    <option value="desc">Descending</option>
                  </select>
                </label>
              </p>

            </fieldset>
          </details>
        </div>

      </div>


      

    </div>
  );
};

export default SuggestedBooks;
