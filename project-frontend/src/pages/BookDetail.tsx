import React, { useEffect, useRef, useState } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import personalBooksApi from '../services/personalBooksApi';
import type { PersonalBookResponse, PersonalBookRequest, BookFormat, BookCategory, BookReadingStatus, BookLanguage } from '../types/PersonalBook';
import { BOOK_FORMATS, BOOK_CATEGORIES, BOOK_READING_STATUSES, BOOK_LANGUAGES } from '../types/PersonalBook';
import { useUserContext } from '../context/UserContext';

import EditableTextArea from '../components/EditableTextArea';
import EditableSelect from '../components/EditableSelect';
import EditableBoolean from '../components/EditableBoolean';
import CoverUpload from '../components/CoverUpload';
import EditableNumberInput from '../components/EditableDecilmalInput';
import EditableMultiSelect from '../components/EditableMultiSelect';
import EditableListArea from '../components/EditableListArea';
import EditablePositiveIntInput from '../components/EditablePositiveIntInput';
import EditableDateTimeInput from '../components/EditableDateTimeInput';
import MultiCoverUpload from '../components/MultiCoverUpload';


import '../global.css';
import '../styles/BookDetails.css';
import Book3D from '../components/Book3D';
import EditablePageInfo from '../components/EditablePositiveIntInput';

const BookDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user } = useUserContext();
  const isAdmin = user?.isAdmin ?? false;

  // Replace your current state declarations with these:
  const [book, setBook] = useState<PersonalBookResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [editing, setEditing] = useState(false);
  const [tempBook, setTempBook] = useState<PersonalBookResponse | null>(null);
  const [coverFiles, setCoverFiles] = useState<{
    front?: File;
    back?: File;
    side?: File;
  }>({});

  const fetchedRef = useRef(false);

  useEffect(() => {
    if (!id) return;
    if (fetchedRef.current) return;
    fetchedRef.current = true;

    personalBooksApi.getPersonalBookById(id)
      .then(data => {
        setBook(data);
        setTempBook({ ...data });
      })
      .catch(() => setError('Failed to load book'))
      .finally(() => setLoading(false));
  }, [id]);

  // Save
  const [saving, setSaving] = useState(false);

  // Replace your handleSave function with this:
  const handleSave = async () => {
    if (!book || !tempBook || saving) return;

    const errors: string[] = [];

    // --- Title ---
    if (!tempBook.title?.trim()) errors.push('Title is required.');
    else {
      if (tempBook.title.length > 150) errors.push('Title must be between 1 and 150 characters.');
      if (!/^[A-Za-z0-9À-ÿ ,.'’"()\-\:;!?]+$/.test(tempBook.title))
        errors.push('Title contains invalid characters.');
    }

    // --- Authors ---
    if (!tempBook.authors || tempBook.authors.length === 0) errors.push('At least one author is required.');
    else {
      if (tempBook.authors.length > 10) errors.push('You can specify at most 10 authors.');
      tempBook.authors.forEach((author, idx) => {
        if (!author.trim()) errors.push(`Author ${idx + 1} name cannot be blank.`);
        if (author.length > 50) errors.push(`Author ${idx + 1} cannot exceed 50 characters.`);
        if (!/^[A-Za-zÀ-ÿ .'-]+$/.test(author)) errors.push(`Author ${idx + 1} contains invalid characters.`);
      });
    }

    // --- Publisher ---
    if (tempBook.publisher && tempBook.publisher.length > 100)
      errors.push('Publisher cannot exceed 100 characters.');

    // --- Description ---
    if (tempBook.description && tempBook.description.length > 1000)
      errors.push("Description can't exceed 1000 characters.");

    // --- Keywords ---
    if (!tempBook.keywords || tempBook.keywords.length === 0) errors.push('At least one keyword is required.');
    else {
      if (tempBook.keywords.length > 15) errors.push('You can specify at most 15 keywords.');
      tempBook.keywords.forEach((keyword, idx) => {
        if (!keyword.trim()) errors.push(`Keyword ${idx + 1} cannot be blank.`);
        if (keyword.length > 30) errors.push(`Keyword ${idx + 1} cannot exceed 30 characters.`);
        if (!/^[A-Za-z0-9_-]+$/.test(keyword)) errors.push(`Keyword ${idx + 1} contains invalid characters.`);
      });
    }

    // --- Rating ---
    if (tempBook.rating !== undefined && (tempBook.rating < 0 || tempBook.rating > 100))
      errors.push('Rating must be between 0 and 100.');

    // --- Pages ---
    if ((tempBook.totalPages ?? 0) < 1) errors.push('Total pages must be positive.');
    if ((tempBook.currentPage ?? 0) < 0) errors.push('Current page cannot be negative.');
    if ((tempBook.currentPage ?? 0) > (tempBook.totalPages ?? 0)) errors.push('Current page cannot be greater than total pages.');

    // --- Dates ---
    if (tempBook.startedAt && tempBook.finishedAt && new Date(tempBook.startedAt) > new Date(tempBook.finishedAt))
      errors.push('Start date cannot be after finish date.');

    // --- Required selects ---
    if (!tempBook.readingStatus) errors.push('Reading status is required.');
    if (!tempBook.format) errors.push('Format is required.');
    if (!tempBook.language) errors.push('Language is required.');

    // --- Page color ---
    if (tempBook.pageColor && !/^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$|^rgb\((\s*\d{1,3}\s*,){2}\s*\d{1,3}\s*\)$/.test(tempBook.pageColor))
      errors.push('Page color must be a valid hex (#RRGGBB or #RGB) or rgb(r,g,b).');

    // If there are validation errors, show alert and abort save
    if (errors.length > 0) {
      alert('Cannot save the book due to the following errors:\n\n' + errors.join('\n'));
      return;
    }

    // --- All validations passed, proceed with save ---
    setSaving(true);
    try {
      const bookRequest: PersonalBookRequest = {
        title: tempBook.title,
        authors: tempBook.authors,
        publisher: tempBook.publisher,
        description: tempBook.description,
        keywords: tempBook.keywords,
        startedAt: tempBook.startedAt,
        finishedAt: tempBook.finishedAt,
        totalPages: tempBook.totalPages,
        currentPage: tempBook.currentPage,
        notes: tempBook.notes,
        rating: tempBook.rating,
        shared: tempBook.shared,
        favorite: tempBook.favorite,
        rightToLeft: tempBook.rightToLeft,
        includeInGlobalStats: tempBook.includeInGlobalStats,
        categories: tempBook.categories,
        format: tempBook.format,
        readingStatus: tempBook.readingStatus,
        language: tempBook.language,
        pageColor: tempBook.pageColor,
      };

      const updatedBook = await personalBooksApi.updatePersonalBook(
        book.id,
        bookRequest,
        coverFiles.front,
        coverFiles.back,
        coverFiles.side
      );

      setBook(updatedBook);
      setTempBook(updatedBook);
      setEditing(false);
      setCoverFiles({});
      alert('Book updated successfully!');
    } catch (error) {
      console.error('Failed to update book:', error);
      alert('Failed to update the book. Please try again.');
    } finally {
      setSaving(false);
    }
  };


  // Cancel
  const handleCancel = () => {
    setTempBook(book);   // discard changes
    setEditing(false);
  };



  const handleRemoveBook = async () => {
    if (!book) return;
    try {
      const confirmDelete = window.confirm(`Are you sure you want to remove "${book.title}"?`);
      if (!confirmDelete) return;

      await personalBooksApi.removePersonalBook(book.id);
      alert('Book removed successfully.');
      navigate('/personal-books');
    } catch (err) {
      console.error(err);
      alert('Failed to remove the book.');
    }
  };

  if (loading) return <div>Loading...</div>;
  if (error) return <div>{error}</div>;
  if (!book) return <div>Book not found</div>;

  return (
    <div className="container" style={{ display: 'flex', gap: '20px' }}>
      {/* Left column */}
      <div className="column" style={{ flex: 1, position: 'relative' }}> {/* ← Add position: relative */}
        <div style={{ position: 'absolute', top: 0, right: 0, margin: 0 }}>
          {!editing && (user?.email === book.userId || isAdmin) && (
            <button
              onClick={() => setEditing(true)}
              style={{ borderTop: 'none', borderRight: 'none' }}
            >
              Edit
            </button>
          )}
          {editing && (
            <>
              <button
                onClick={handleSave}
                style={{ borderTop: 'none', borderRight: 'none' }}
              >
                Save
              </button>
              <button
                onClick={handleCancel}
                style={{ borderTop: 'none', borderRight: 'none' }}
              >
                Cancel
              </button>
            </>
          )}
        </div>

        <div className="spacer2" />

        <details>
          <summary className="font-small">Book Meta</summary>

          <div className="spacer2" />

          <div className="font-small">
            <strong>Owner:</strong>{" "}
            <Link
              to={`/personal-books/${encodeURIComponent(book.userId ?? '')}`}
              className="nav-link"
            >
              {book.userId ?? 'Unknown'}
            </Link>
          </div>

          <div className="spacer2" />

          <div className='font-small'>
            <strong>Imported at:</strong>{' '}
            {book.importedAt
              ? new Date(book.importedAt).toLocaleString('en-US', {
                  year: 'numeric',
                  month: 'short',
                  day: '2-digit',
                  hour: '2-digit',
                  minute: '2-digit',
                  second: '2-digit',
                  hour12: false,
                })
              : 'No import date'}
          </div>

          <div className="spacer2" />

          <div className='font-small'>
            <strong>Last update:</strong>{' '}
            {book.lastUpdatedAt
              ? new Date(book.lastUpdatedAt).toLocaleString('en-US', {
                  year: 'numeric',
                  month: 'short',
                  day: '2-digit',
                  hour: '2-digit',
                  minute: '2-digit',
                  second: '2-digit',
                  hour12: false,
                })
              : 'No update date'}
          </div>

          <div className="spacer2" />

          <div className="font-small">
            <EditableListArea
              label="Keywords: "
              values={tempBook?.keywords ?? []}
              editing={editing}
              onChange={(newKeywords) =>
                setTempBook({ ...tempBook!, keywords: newKeywords })
              }
            />
          </div>

          <div className="spacer2" />

          <div className="font-small">
            <EditableMultiSelect
              label="Categories"
              options={BOOK_CATEGORIES}
              value={tempBook?.categories ?? []}
              editing={editing}
              onChange={(newCategories) =>
                setTempBook({ ...tempBook!, categories: newCategories })
              }
            />
          </div>

          <div className="spacer2" />

          <div className="font-small">
            <EditableTextArea
              label="Publisher: "
              value={tempBook?.publisher ?? ''}
              editing={editing}
              onChange={(newPublisher) =>
                setTempBook({ ...tempBook!, publisher: newPublisher })
              }
            />
          </div>

          <div className="spacer2" />
        </details>


        <div className='spacer' />
        <div className='spacer' />

        <details>
          <summary className="font-small">Book</summary>

          <div className="spacer2" />

          <div className='font-big'>
            <span className='font-small'><strong>Title:</strong></span>
            <EditableTextArea
              label=""
              value={tempBook?.title ?? ''}
              editing={editing}
              onChange={(newTitle) =>
                setTempBook({ ...tempBook!, title: newTitle })
              }
            />
          </div>

          <div className='font-small'>
            <EditableListArea
              label=""
              values={tempBook?.authors ?? []}
              editing={editing}
              onChange={(newAuthors) =>
                setTempBook({ ...tempBook!, authors: newAuthors })
              }
            />
          </div>

          <div className="spacer2" />

          <div>
            <span className='font-small'><strong>Description:</strong></span>
            <EditableTextArea
              label=""
              value={tempBook?.description ?? ''}
              editing={editing}
              onChange={(newDescription) =>
                setTempBook({ ...tempBook!, description: newDescription })
              }
            />
          </div>

          <div className="spacer2" />
        </details>

        <div className='spacer' />
        <div className='spacer' />

        <details>
          <summary className="font-small">Notes</summary>

          <div className="spacer2" />

          <div>
            <span className='font-small'><strong>Notes:</strong></span>
            <EditableTextArea
              label=""
              value={tempBook?.notes ?? ''}
              editing={editing}
              onChange={(newNotes) =>
                setTempBook({ ...tempBook!, notes: newNotes })
              }
            />
          </div>

          <div className="spacer2" />
        </details>

      </div>

      {/* Right column */}
      <div
        className="column"
        style={{
          flex: 1,            // keep the old flex behavior
          position: 'relative',// keep relative positioning
          height: 'auto',      // allow height to adapt to content
          alignSelf: 'flex-start', // prevents stretching in parent flex
        }}
      >
        {/* Cover upload buttons */}

        <div
          style={{ position: 'absolute', top: 0, left: 0, margin: 0 }}
        >
          <label>
            <input
              type="color"
              value={tempBook?.pageColor ?? '#ffffff'}
              disabled={!editing} // ✅ only editable if editing
              onChange={(e) => {
                const newColor = e.target.value;
                setTempBook((prev) =>
                  prev ? { ...prev, pageColor: newColor } : prev
                );
              }}
            />
          </label>
        </div>

        
        <div
          className='font-small'

          style={{
            position: 'absolute',
            top: '10px',           // distance from top
            left: '50%',            // start at horizontal center
            transform: 'translateX(-50%)', // center it horizontally
            display: 'flex',
            gap: '15px',
            justifyContent: 'center',
            flexWrap: 'wrap',
            width: '100%'
          }}
        >
          {editing ? (
            <MultiCoverUpload
              onFilesChange={(files) => {
                setCoverFiles(files);
                setTempBook(prev =>
                  prev
                    ? {
                        ...prev,
                        frontCoverUrl: files.front ? URL.createObjectURL(files.front) : prev.frontCoverUrl,
                        backCoverUrl: files.back ? URL.createObjectURL(files.back) : prev.backCoverUrl,
                        sideCoverUrl: files.side ? URL.createObjectURL(files.side) : prev.sideCoverUrl,
                      }
                    : prev
                );
              }}
            />
          ) : (
            <span
              className="font-small"
              style={{ cursor: 'pointer', textDecoration: 'underline' }}
              onClick={() =>
                navigate("/spinning-book", {
                  state: {
                    frontCover: book?.frontCoverUrl,
                    backCover: book?.backCoverUrl,
                    sideCover: book?.sideCoverUrl,
                    pageColor: book?.pageColor ?? '#ffffff', // default to white if undefined
                    rightToLeft: book?.rightToLeft ?? false, // pass rightToLeft, default to false
                  },
                })
              }
            >
              click here!
            </span>


          )}
        </div>

        

        {/* Remove button */}
        {(user?.email === book.userId || isAdmin) && (
          <div className="font-small" style={{ position: 'absolute', top: 0, right: 0, margin: 0 }}>
            <button
              style={{
                fontSize: '0.7rem',
                padding: '2px 6px',
                cursor: 'pointer',
                borderTop: 'none',
                borderRight: 'none'
              }}
              onClick={handleRemoveBook}
            >
              Remove
            </button>
          </div>

        )}

        <div className='spacer'/>

        {/* 3D book preview */}
        <Book3D
          frontCoverUrl={book.frontCoverUrl}
          backCoverUrl={book.backCoverUrl}
          sideCoverUrl={book.sideCoverUrl}
          rightToLeft={book.rightToLeft}
          pageColor={book.pageColor ?? '#ffffff'}
          maxCoverHeight={450}
          minCoverHeight={400}
        />

        <div className='spacer'/>

        <details>
          <summary className="font-small">Reading Info</summary>

          <div className="spacer2" />

          <div>
            <EditableSelect
              label="Status"
              value={tempBook?.readingStatus ?? ''}
              options={BOOK_READING_STATUSES}
              editing={editing}
              onChange={(newreadingStatus) =>
                setTempBook({ ...tempBook!, readingStatus: newreadingStatus })
              }
            />
          </div>

          <div className="spacer2" />

          <div>
            <EditablePageInfo
              currentPage={tempBook?.currentPage ?? 0}
              totalPages={tempBook?.totalPages ?? 0}
              editing={editing}
              onChangeCurrent={(newCurrent) =>
                setTempBook({ ...tempBook!, currentPage: newCurrent })
              }
              onChangeTotal={(newTotal) =>
                setTempBook({ ...tempBook!, totalPages: newTotal })
              }
            />
          </div>

          <div className="spacer2" />

          <EditableNumberInput
            label="Rating"
            value={tempBook?.rating ?? 0}
            onChange={(newRating) =>
              setTempBook(prev => prev ? { ...prev, rating: newRating } : prev)
            }
            editing={editing}
          />

          <div className="spacer2" />

          <div>
            <EditableSelect
              label="Format"
              value={tempBook?.format ?? ''}
              options={BOOK_FORMATS}
              editing={editing}
              onChange={(newformat) =>
                setTempBook({ ...tempBook!, format: newformat })
              }
            />
          </div>

          <div className="spacer2" />

          <div>
            <EditableSelect
              label="Language"
              value={tempBook?.language ?? ''}
              options={BOOK_LANGUAGES}
              editing={editing}
              onChange={(newlanguage) =>
                setTempBook({ ...tempBook!, language: newlanguage })
              }
            />
          </div>

          <div className="spacer2" />

          <div>
            <EditableDateTimeInput
              label="Started At"
              value={tempBook?.startedAt ?? null}
              onChange={(newValue) =>
                setTempBook({ ...tempBook!, startedAt: newValue ?? undefined })
              }
              editing={editing}
            />
          </div>

          <div className="spacer2" />

          <div>
            <EditableDateTimeInput
              label="Finished At"
              value={tempBook?.finishedAt ?? null}
              onChange={(newValue) =>
                setTempBook({ ...tempBook!, finishedAt: newValue ?? undefined })
              }
              editing={editing}
            />
          </div>

          <div className="spacer2" />

          <EditableBoolean
            label="Favorite"
            value={tempBook?.favorite ?? false}
            onChange={(newValue) =>
              setTempBook(prev => prev ? { ...prev, favorite: newValue } : prev)
            }
            editing={editing}
          />

          <EditableBoolean
            label="Include in Global Stats"
            value={tempBook?.includeInGlobalStats ?? false}
            onChange={(newValue) =>
              setTempBook(prev => prev ? { ...prev, includeInGlobalStats: newValue } : prev)
            }
            editing={editing}
          />

          <EditableBoolean
            label="Shared"
            value={tempBook?.shared ?? false}
            onChange={(newValue) =>
              setTempBook(prev => prev ? { ...prev, shared: newValue } : prev)
            }
            editing={editing}
          />

          <EditableBoolean
            label="Right to Left"
            value={tempBook?.rightToLeft ?? false}
            onChange={(newValue) =>
              setTempBook(prev => prev ? { ...prev, rightToLeft: newValue } : prev)
            }
            editing={editing}
          />

          <div className="spacer2" />
        </details>


      </div>
    </div>
  );

};

export default BookDetail;