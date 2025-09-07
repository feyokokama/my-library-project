import React, { useState, useEffect } from "react";
import type { SuggestedBookRequest } from "../types/SuggestedBook";
import "../global.css"

interface Props {
  onSubmit: (data: SuggestedBookRequest) => Promise<void>;
  onCancel?: () => void;                  // optional cancel callback
  submitLabel?: string;                   // optional button label
  initialData?: Partial<SuggestedBookRequest>;  // optional initial values
}

const SuggestedBookForm: React.FC<Props> = ({
  onSubmit,
  onCancel,
  submitLabel = "Submit",
  initialData = {},
}) => {
  const [title, setTitle] = useState(initialData.title || "");
  const [authors, setAuthors] = useState(initialData.authors?.join(", ") || "");
  const [description, setDescription] = useState(initialData.description || "");
  const [keywords, setKeywords] = useState(initialData.keywords?.join(", ") || "");

  // Update state if initialData changes (e.g. editing different suggestion)
  useEffect(() => {
    setTitle(initialData.title || "");
    setAuthors(initialData.authors?.join(", ") || "");
    setDescription(initialData.description || "");
    setKeywords(initialData.keywords?.join(", ") || "");
  }, [initialData]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    const authorsList = authors.split(",").map((a) => a.trim());
    const keywordsList = keywords.split(",").map((a) => a.trim());

    const errors: string[] = [];

    // Regex patterns
    const titlePattern = /^[A-Za-z0-9À-ÿ ,.'’"()\-:;!?]+$/;
    const authorPattern = /^[A-Za-zÀ-ÿ .'-]+$/;
    const keywordPattern = /^[A-Za-z0-9_-]+$/;

    // Title validation
    if (!title || title.length < 1 || title.length > 150) {
      errors.push("Title must be between 1 and 150 characters");
    } else if (!titlePattern.test(title)) {
      errors.push("Title contains invalid characters");
    }

    // Authors validation
    if (authorsList.length === 0) errors.push("At least one author is required");
    if (authorsList.length > 10) errors.push("You can specify at most 10 authors");
    authorsList.forEach((author, i) => {
      if (!author) errors.push(`Author #${i + 1} cannot be blank`);
      if (author.length > 50) errors.push(`Author #${i + 1} cannot exceed 50 characters`);
      if (!authorPattern.test(author)) errors.push(`Author #${i + 1} contains invalid characters`);
    });

    // Description validation
    if (description.length > 1000) {
      errors.push("Description cannot exceed 1000 characters");
    }

    // Keywords validation
    if (keywordsList.length === 0) errors.push("At least one keyword is required");
    if (keywordsList.length > 15) errors.push("You can specify at most 15 keywords");
    keywordsList.forEach((kw, i) => {
      if (!kw) errors.push(`Keyword #${i + 1} cannot be blank`);
      if (kw.length > 30) errors.push(`Keyword #${i + 1} cannot exceed 30 characters`);
      if (!keywordPattern.test(kw)) errors.push(`Keyword #${i + 1} contains invalid characters`);
    });

    // Show all errors
    if (errors.length > 0) {
      alert(errors.join("\n"));
      return;
    }

    // Submit data
    const data: SuggestedBookRequest = { title, authors: authorsList, description, keywords: keywordsList };
    await onSubmit(data);

    // Optionally clear form
    setTitle("");
    setAuthors("");
    setDescription("");
    setKeywords("");
  };


  return (
    <form
      onSubmit={handleSubmit}
      style={{ display: "flex", flexDirection: "column", gap: "1rem" }}
    >
      <div>
        <label>Title:</label>
        <textarea
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          required
        />
      </div>

      <div>
        <label>Authors (comma separated):</label>
        <textarea
          value={authors}
          onChange={(e) => setAuthors(e.target.value)}
        />
      </div>

      <div>
        <label>Description:</label>
        <textarea
          value={description}
          onChange={(e) => setDescription(e.target.value)}
        />
      </div>

      <div>
        <label>Keywords:</label>
        <textarea
          value={keywords}
          onChange={(e) => setKeywords(e.target.value)}
        />
      </div>

      <div style={{ display: "flex", gap: "1rem" }}>
        <button type="submit">Save</button>
        <button
          type="button"
          onClick={() => {
            setTitle("");
            setAuthors("");
            setDescription("");
            setKeywords("");
          }}
        >
          Reset
        </button>
      </div>
      
    </form>

  );
};

export default SuggestedBookForm;
