import React, { useEffect, useState, useRef } from "react";
import { globalBooksApi } from "../services/globalBooksApi";
import type { GlobalBook, GlobalBookUpdateRequest } from "../types/GlobalBook";
import GlobalBookForm from "../components/GlobalBookForm";
import { useUserContext } from "../context/UserContext";

type FilteredBooksParams = {
  authors?: string[];
  genre?: string;
  sortBy?: string;
  direction?: string;
};

const defaultFilters: FilteredBooksParams = {
  authors: [],
  genre: "",
  sortBy: "title",
  direction: "asc",
};

const GlobalBooks: React.FC = () => {
  const { user } = useUserContext();
  const isAdmin = user?.isAdmin ?? false;

  // --- Data ---
  const [books, setBooks] = useState<GlobalBook[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // --- Editing ---
  const [editingBook, setEditingBook] = useState<GlobalBook | null>(null);

  // --- Filters and Sorting ---
  const [sortBy, setSortBy] = useState<string>("title");
  const [direction, setDirection] = useState<"asc" | "desc">("asc");
  const [filters, setFilters] = useState<FilteredBooksParams>(defaultFilters);
  const [searchInput, setSearchInput] = useState("");

  // --- UI State ---
  const [availableAuthors, setAvailableAuthors] = useState<string[]>([]);
  const [openDetails, setOpenDetails] = useState<{ sort?: boolean; authors?: boolean }>({
    sort: true,
    authors: true,
  });

  // --- Prevent duplicate calls ---
  const authorsFetched = useRef(false);
  const booksFetched = useRef(false);

  // Fetch authors once
  useEffect(() => {
    if (authorsFetched.current) return;
    authorsFetched.current = true;

    globalBooksApi
      .getAuthors()
      .then((res) => setAvailableAuthors(res.data))
      .catch(() => setAvailableAuthors([]));
  }, []);

  // Fetch books once
  useEffect(() => {
    if (booksFetched.current) return;
    booksFetched.current = true;

    handleSearch();
  }, []);

  // --- Search books (manual trigger) ---
  const handleSearch = () => {
    setLoading(true);
    setError(null);

    globalBooksApi
      .filterBooks({
        view: "all",
        status: "all",
        sortBy,
        direction,
        authors: filters.authors,
      })
      .then((books) => setBooks(books))
      .catch(() => setError("Failed to load books."))
      .finally(() => setLoading(false));
  };

  const handleReset = () => {
    setFilters(defaultFilters);
    setSearchInput("");
    setSortBy(defaultFilters.sortBy || "title");
    setDirection((defaultFilters.direction as "asc" | "desc") || "asc");
  };


  const isAddingRef = useRef(false);

  const handleAddBook = (id: string) => {
    if (isAddingRef.current) return; // prevent duplicate call
    isAddingRef.current = true;

    globalBooksApi
      .addGlobalBookToUserCollection(id)
      .then(() => {
        alert("Book added to Personal Collection!");
      })
      .catch(() => alert("You can have 5 out of each Global Book!"))
      .finally(() => {
        isAddingRef.current = false; // reset after request finishes
      });
  };

  const handleUpdateBook = async (data: GlobalBookUpdateRequest) => {
    if (!editingBook) return;

    const errors: string[] = [];

    const authorsList = data.authors;
    const keywordsList = data.keywords;

    // --- Validation ---
    if (!data.title || data.title.length < 1 || data.title.length > 150) {
      errors.push("Title must be between 1 and 150 characters");
    }
    if (!/^[A-Za-z0-9À-ÿ ,.'’\"()\-\:;!?]+$/.test(data.title)) {
      errors.push("Title contains invalid characters");
    }

    if (!authorsList || authorsList.length === 0) errors.push("At least one author is required");
    if (authorsList.length > 10) errors.push("You can specify at most 10 authors");
    authorsList.forEach((author, i) => {
      if (!author) errors.push(`Author #${i + 1} cannot be blank`);
      if (author.length > 50) errors.push(`Author #${i + 1} cannot exceed 50 characters`);
      if (!/^[A-Za-zÀ-ÿ .'-]+$/.test(author)) {
        errors.push(`Author #${i + 1} contains invalid characters`);
      }
    });

    if (data.description && data.description.length > 1000) {
      errors.push("Description cannot exceed 1000 characters");
    }

    if (!keywordsList || keywordsList.length === 0) errors.push("At least one keyword is required");
    if (keywordsList.length > 15) errors.push("You can specify at most 15 keywords");
    keywordsList.forEach((kw, i) => {
      if (!kw) errors.push(`Keyword #${i + 1} cannot be blank`);
      if (kw.length > 30) errors.push(`Keyword #${i + 1} cannot exceed 30 characters`);
      if (!/^[A-Za-z0-9_-]+$/.test(kw)) {
        errors.push(`Keyword #${i + 1} contains invalid characters`);
      }
    });

    // --- Show errors and STOP if any ---
    if (errors.length > 0) {
      alert(errors.join("\n"));
      return; // <--- DO NOT clear the form
    }

    // --- Submit only if valid ---
    try {
      await globalBooksApi.editGlobalBook(editingBook.id, data);
      setEditingBook(null);
      handleSearch(); // refresh the list
    } catch {
      alert("Failed to update book.");
    }
  };



  // --- Render ---
  return (
    <div className="container">
      {/* Left Column */}
      <div className="column" style={{ flex: 1.25 }}>
        <p className="font-big">All Global Books</p>

        {loading && <p>Loading...</p>}
        {error && <p style={{ color: "red" }}>{error}</p>}
        {!loading && books.length === 0 && <p>No books found.</p>}

        <ul>
          {books.map((book) => (
            <li key={book.id}>
              <details>
                <summary>
                  <span className="font-normal">{book.title}</span>{" "}
                  <span className="font-small">
                    - {book.authors?.join(", ") || "Unknown"}
                  </span>
                </summary>

                <div className="spacer"/>

                <button onClick={() => handleAddBook(book.id)}>Add</button>
                {isAdmin && (
                  <button
                    onClick={(e) => {
                      e.stopPropagation();
                      setEditingBook(book);
                    }}
                  >
                    Edit
                  </button>
                )}
                <p className="font-small">
                  <strong>Submission Date:</strong>{" "}
                  {book.submittedAt
                    ? new Date(book.submittedAt).toLocaleDateString()
                    : "Unknown"}
                </p>
                <p className="font-small">{book.description}</p>
                <hr className="hr-spacer" />
              </details>
            </li>
          ))}
        </ul>
      </div>

      {/* Right Column */}
      <div className="column" style={{ flex: 0.75 }}>
        {!editingBook && (
          <>
            <button onClick={handleSearch}>
              Search
            </button>
            <button onClick={handleReset}>Reset</button>
          </>
        )}

        <div className="spacer" />

        {editingBook ? (
          <GlobalBookForm
            initialData={{
              title: editingBook.title,
              authors: editingBook.authors || [],
              description: editingBook.description || "",
              keywords: editingBook.keywords || [],
              coverUrl: editingBook.coverUrl || "",
            }}
            onSubmit={handleUpdateBook}
            onCancel={() => setEditingBook(null)}
            submitLabel="Update Book"
          />
        ) : (
          <>
            {/* Sort */}
            <details
              open={openDetails.sort}
              onToggle={(e) =>
                setOpenDetails((prev) => ({
                  ...prev,
                  sort: (e.target as HTMLDetailsElement).open,
                }))
              }
            >
              <summary>Sort</summary>
              <fieldset>
                <div>
                  <label>Sort by: </label>
                  <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                    <option value="title">Title</option>
                    <option value="author">Author</option>
                    <option value="submittedAt">Submission Date</option>
                    <option value="approvedBy">Approved By</option>
                  </select>
                </div>

                <div className="spacer" />

                <div>
                  <label>Direction: </label>
                  <select
                    value={direction}
                    onChange={(e) => setDirection(e.target.value as "asc" | "desc")}
                  >
                    <option value="asc">Ascending</option>
                    <option value="desc">Descending</option>
                  </select>
                </div>
              </fieldset>
            </details>

            {/* Authors Filter */}
            <details
              open={openDetails.authors}
              onToggle={(e) =>
                setOpenDetails((prev) => ({
                  ...prev,
                  authors: (e.target as HTMLDetailsElement).open,
                }))
              }
            >
              <summary>Filter by Authors</summary>
              <fieldset>
                <div>
                  <button
                    type="button"
                    onClick={() =>
                      setFilters((prev) => ({ ...prev, authors: [...availableAuthors] }))
                    }
                  >
                    Mark All
                  </button>
                  <button
                    type="button"
                    onClick={() => setFilters((prev) => ({ ...prev, authors: [] }))}
                  >
                    Unmark All
                  </button>
                </div>
                <div className="spacer" />
                {availableAuthors.map((author) => (
                  <label key={author} style={{ display: "block" }}>
                    <input
                      type="checkbox"
                      value={author}
                      checked={filters.authors?.includes(author)}
                      onChange={(e) => {
                        const checked = e.target.checked;
                        setFilters((prev) => {
                          const current = prev.authors ?? [];
                          return {
                            ...prev,
                            authors: checked
                              ? [...current, author]
                              : current.filter((a) => a !== author),
                          };
                        });
                      }}
                    />
                    {author}
                  </label>
                ))}
              </fieldset>
            </details>
          </>
        )}
      </div>
    </div>
  );
};

export default GlobalBooks;
