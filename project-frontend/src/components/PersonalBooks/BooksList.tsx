// BooksList.tsx
import React, { useEffect, useState, useCallback, useRef } from "react";
import personalBooksApi from "../../services/personalBooksApi";
import { Link } from "react-router-dom";
import type { PersonalBook, SortField, SortDirection } from "../../types/PersonalBook";
import { BOOK_FORMATS, BOOK_CATEGORIES, BOOK_READING_STATUSES, BOOK_LANGUAGES } from "../../types/PersonalBook";
import type { FilteredBooksParams } from "../../services/personalBooksApi";
import { useUserContext } from "../../context/UserContext";

type BooksListProps = {
  identifier: string; // ✅ agora é obrigatório
};

const BooleanFilter = ({
  label,
  value,
  onChange,
}: {
  label: string;
  value: boolean | undefined;
  onChange: (val: boolean | undefined) => void;
}) => (
  <fieldset style={{ marginBottom: "1rem" }} aria-label={`${label} filter`} role="group">
    <legend>{label}</legend>
    <label>
      <input type="radio" checked={value === undefined} onChange={() => onChange(undefined)} /> All
    </label>
    <label style={{ marginLeft: "1rem" }}>
      <input type="radio" checked={value === true} onChange={() => onChange(true)} /> True
    </label>
    <label style={{ marginLeft: "1rem" }}>
      <input type="radio" checked={value === false} onChange={() => onChange(false)} /> False
    </label>
  </fieldset>
);

const BooksList: React.FC<BooksListProps> = ({ identifier }) => {
  const { user } = useUserContext();
  const isAdmin = user?.isAdmin ?? false;

  const [books, setBooks] = useState<PersonalBook[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  // ✅ sempre inicializa com identifier vindo de prop
  const [filters, setFilters] = useState<FilteredBooksParams>(() => ({
    includeAllUsers: isAdmin,
    readingStatus: [],
    sortBy: "title",
    direction: "asc",
    favorite: undefined,
    shared: undefined,
    includeInGlobalStats: undefined,
    categoriesInclude: [],
    format: [],
    language: [],
    authors: [],
    identifier, // obrigatório agora
  }));

  // Reset filters mantendo identifier
  const resetFilters = () => {
    setFilters((prev) => ({
      ...prev,
      includeAllUsers: isAdmin,
      identifier, // mantém sempre o prop
      readingStatus: [],
      favorite: undefined,
      shared: undefined,
      includeInGlobalStats: undefined,
      categoriesInclude: [],
      format: [],
      language: [],
      authors: [],
    }));
  };

  // Handlers
  const handleSortByChange = useCallback(
    (e: React.ChangeEvent<HTMLSelectElement>) =>
      setFilters((prev) => ({ ...prev, sortBy: e.target.value as SortField })),
    []
  );
  const handleDirectionChange = useCallback(
    (e: React.ChangeEvent<HTMLSelectElement>) =>
      setFilters((prev) => ({ ...prev, direction: e.target.value as SortDirection })),
    []
  );

  
  // 1️⃣ Keep a separate appliedFilters state
  const [appliedFilters, setAppliedFilters] = useState<FilteredBooksParams>({
    ...filters,
  });





  // Only update appliedFilters when identifier changes
useEffect(() => {
  setAppliedFilters((prev) => {
    if (prev.identifier === identifier) return prev;
    return { ...prev, identifier };
  });
}, [identifier]);

const hasFetchedOnce = useRef(false);

useEffect(() => {
  if (!appliedFilters.identifier) return;

  // Skip first mount double-fetch in Strict Mode
  if (!hasFetchedOnce.current) {
    hasFetchedOnce.current = true;
    return;
  }

  let isCancelled = false;
  setLoading(true);

  personalBooksApi.getFilteredBooksByUser(appliedFilters.identifier, appliedFilters)
    .then((data) => {
      if (!isCancelled) {
        setBooks(data);
        setError(null);
      }
    })
    .catch((err: any) => {
      if (!isCancelled) {
        setBooks([]);
        setError(err.response?.status === 404 ? "Books owner not found." : "Failed to load books.");
      }
    })
    .finally(() => {
      if (!isCancelled) setLoading(false);
    });

  return () => { isCancelled = true; };
}, [appliedFilters]);







  // Autores disponíveis
  const [availableAuthors, setAvailableAuthors] = useState<string[]>([]);

  useEffect(() => {
    if (books.length > 0) {
      const authorsSet = new Set<string>();
      books.forEach((book) => {
        book.authors.forEach((author) => {
          if (author?.trim()) authorsSet.add(author.trim());
        });
      });
      setAvailableAuthors(Array.from(authorsSet).sort());
    } else {
      setAvailableAuthors([]); // clear authors if no books
    }
  }, [books, identifier]); // ✅ depend on books AND identifier

    


  

  return (
    <div className="container">




      {/* Books List */}
      <div className="column" style={{ flex: 1.25 }}>

        {loading && <p>Loading...</p>}
        {error && <p style={{ color: "red" }}>{error}</p>}
        {!loading && !error && books.length === 0 && (
          <p>No books found with current filters.</p>
        )}

        <ul>
          {books.map((book) => (
            <li key={book.id}>
              <Link to={`/book-details/${book.id}`}>
                <span className="font-medium">{book.title}</span>
              </Link>
              <span className="font-small"> by {book.authors.join(", ")}</span>
            </li>
          ))}
          
        </ul>
      </div>



      {/* Filters Column */}
      {!loading && !error && (

        <div className="column" style={{ flex: 0.75 }}>
        
          {isAdmin && (
            <details style={{ marginBottom: "1rem" }} open>
              <summary>🛠️ Include All Users (Admin only)</summary>
              <div>
                <label>
                  <input
                    type="radio"
                    name="includeAllUsers"
                    checked={filters.includeAllUsers === true}
                    onChange={() =>
                      setFilters((prev) => ({ ...prev, includeAllUsers: true }))
                    }
                  />
                  Yes (All Users)
                </label>
                <label style={{ marginLeft: "1rem" }}>
                  <input
                    type="radio"
                    name="includeAllUsers"
                    checked={filters.includeAllUsers === false}
                    onChange={() =>
                      setFilters((prev) => ({ ...prev, includeAllUsers: false }))
                    }
                  />
                  No (Only Mine)
                </label>
              </div>
            </details>
          )}

          <button type="button" onClick={() => setAppliedFilters(filters)}>
            Apply Filters
          </button>
          <button type="button" onClick={resetFilters}>Reset Filters</button>

          <div className="spacer"/>

          <details>
            <summary style={{ cursor: "pointer" }}>Sort</summary>

            <fieldset style={{ marginTop: "0.5rem" }}>
              <legend>Sort Options</legend>

              <div>
                <label htmlFor="sortBy">Sort by: </label>
                <select
                  id="sortBy"
                  value={filters.sortBy}
                  onChange={handleSortByChange}
                >
                  <option value="title">Title</option>
                  <option value="createdAt">Created Date</option>
                  <option value="rating">Rating</option>
                  <option value="publisher">Publisher</option>
                  <option value="importedAt">Import at</option>
                  <option value="lastUpdatedAt">Last updated</option>
                  <option value="totalPages">Total pages</option>
                </select>
              </div>
              
              <div className="spacer" />

              <div>
                <label>Direction:{" "}</label>
                <select
                  id="direction"
                  value={filters.direction}
                  onChange={handleDirectionChange}
                >
                  <option value="asc">Ascending</option>
                  <option value="desc">Descending</option>
                </select>
              </div>
            </fieldset>
          </details>

          {/* Boolean filters */}
          <details>
            <summary>Boolean Filters</summary>
            <BooleanFilter
              label="Favorite"
              value={filters.favorite}
              onChange={(val) => setFilters((prev) => ({ ...prev, favorite: val }))}
            />
            <BooleanFilter
              label="Shared"
              value={filters.shared}
              onChange={(val) => setFilters((prev) => ({ ...prev, shared: val }))}
            />
            <BooleanFilter
              label="Include In Global Stats"
              value={filters.includeInGlobalStats}
              onChange={(val) => setFilters((prev) => ({ ...prev, includeInGlobalStats: val }))}
            />
          </details>

          {/* Categories */}
          <details>
            <summary>Filter by Categories</summary>
            <fieldset>
              <div style={{ marginBottom: "0.5rem" }}>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      categoriesInclude: [...BOOK_CATEGORIES],
                    }))
                  }
                  style={{ marginRight: "0.5rem" }}
                >
                  Mark All
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      categoriesInclude: [],
                    }))
                  }
                >
                  Unmark All
                </button>
              </div>
              {BOOK_CATEGORIES.map((category) => (
                <label key={category} style={{ display: "block" }}>
                  <input
                    type="checkbox"
                    value={category}
                    checked={filters.categoriesInclude?.includes(category)}
                    onChange={(e) => {
                      const checked = e.target.checked;
                      setFilters((prev) => {
                        const current = prev.categoriesInclude ?? [];
                        return {
                          ...prev,
                          categoriesInclude: checked
                            ? [...current, category]
                            : current.filter((c) => c !== category),
                        };
                      });
                    }}
                  />
                  {" " + category}
                </label>
              ))}
            </fieldset>
          </details>


          {/* Format */}
          <details>
            <summary>Filter by Format</summary>
            <fieldset>
              <div style={{ marginBottom: "0.5rem" }}>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      format: [...BOOK_FORMATS],
                    }))
                  }
                  style={{ marginRight: "0.5rem" }}
                >
                  Mark All
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      format: [],
                    }))
                  }
                >
                  Unmark All
                </button>
              </div>
              {BOOK_FORMATS.map((format) => (
                <label key={format} style={{ display: "block" }}>
                  <input
                    type="checkbox"
                    value={format}
                    checked={filters.format?.includes(format)}
                    onChange={(e) => {
                      const checked = e.target.checked;
                      setFilters((prev) => {
                        const current = prev.format ?? [];
                        return {
                          ...prev,
                          format: checked
                            ? [...current, format]
                            : current.filter((f) => f !== format),
                        };
                      });
                    }}
                  />
                  {" " + format}
                </label>
              ))}
            </fieldset>
          </details>


          {/* Reading Status */}
          <details>
            <summary>Filter by Reading Status</summary>
            <fieldset>
              <div style={{ marginBottom: "0.5rem" }}>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      readingStatus: [...BOOK_READING_STATUSES],
                    }))
                  }
                  style={{ marginRight: "0.5rem" }}
                >
                  Mark All
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      readingStatus: [],
                    }))
                  }
                >
                  Unmark All
                </button>
              </div>
              {BOOK_READING_STATUSES.map((status) => (
                <label key={status} style={{ display: "block" }}>
                  <input
                    type="checkbox"
                    value={status}
                    checked={filters.readingStatus?.includes(status)}
                    onChange={(e) => {
                      const checked = e.target.checked;
                      setFilters((prev) => {
                        const current = prev.readingStatus ?? [];
                        return {
                          ...prev,
                          readingStatus: checked
                            ? [...current, status]
                            : current.filter((s) => s !== status),
                        };
                      });
                    }}
                  />
                  {" " + status}
                </label>
              ))}
            </fieldset>
          </details>


          {/* Language */}
          <details>
            <summary>Filter by Language</summary>
            <fieldset>
              <div style={{ marginBottom: "0.5rem" }}>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      language: [...BOOK_LANGUAGES],
                    }))
                  }
                  style={{ marginRight: "0.5rem" }}
                >
                  Mark All
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      language: [],
                    }))
                  }
                >
                  Unmark All
                </button>
              </div>
              {BOOK_LANGUAGES.map((lang) => (
                <label key={lang} style={{ display: "block" }}>
                  <input
                    type="checkbox"
                    value={lang}
                    checked={filters.language?.includes(lang)}
                    onChange={(e) => {
                      const checked = e.target.checked;
                      setFilters((prev) => {
                        const current = prev.language ?? [];
                        return {
                          ...prev,
                          language: checked
                            ? [...current, lang]
                            : current.filter((l) => l !== lang),
                        };
                      });
                    }}
                  />
                  {" " + lang}
                </label>
              ))}
            </fieldset>
          </details>


          {/* Authors */}
          <details>
            <summary>Filter by Authors</summary>
            <fieldset>
              <div style={{ marginBottom: "0.5rem" }}>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      authors: [...availableAuthors],
                    }))
                  }
                  style={{ marginRight: "0.5rem" }}
                >
                  Mark All
                </button>
                <button
                  type="button"
                  onClick={() =>
                    setFilters((prev) => ({
                      ...prev,
                      authors: [],
                    }))
                  }
                >
                  Unmark All
                </button>
              </div>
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
        </div>

      )}



    </div>
  );
};

export default BooksList;
