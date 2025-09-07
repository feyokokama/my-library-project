import React, { useState, useEffect } from "react";
import type { GlobalBookUpdateRequest } from "../types/GlobalBook";

interface Props {
  onSubmit: (data: GlobalBookUpdateRequest) => Promise<void>;
  onCancel?: () => void;
  submitLabel?: string;
  initialData?: Partial<GlobalBookUpdateRequest>;
}

const GlobalBookForm: React.FC<Props> = ({
  onSubmit,
  onCancel,
  submitLabel = "Submit",
  initialData = {},
}) => {
  const [title, setTitle] = useState(initialData.title || "");
  const [authors, setAuthors] = useState(initialData.authors?.join(", ") || "");
  const [description, setDescription] = useState(initialData.description || "");
  const [keywords, setKeywords] = useState(initialData.keywords?.join(", ") || "");
  const [coverUrl, setCoverUrl] = useState(initialData.coverUrl || "");

  useEffect(() => {
    setTitle(initialData.title || "");
    setAuthors(initialData.authors?.join(", ") || "");
    setDescription(initialData.description || "");
    setKeywords(initialData.keywords?.join(", ") || "");
    setCoverUrl(initialData.coverUrl || "");
  }, [initialData]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();

    const data: GlobalBookUpdateRequest = {
      title,
      authors: authors.split(",").map((a) => a.trim()),
      description,
      keywords: keywords.split(",").map((k) => k.trim()),
      coverUrl,
    };

    await onSubmit(data);

  };

  return (
    <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column", gap: "1rem" }}>
      <div>
        <label>Title:</label>
        <textarea
          value={title}
          onChange={(e) => setTitle(e.target.value)}
          required
          rows={2}
        />
      </div>

      <div>
        <label>Authors (comma separated):</label>
        <textarea
          value={authors}
          onChange={(e) => setAuthors(e.target.value)}
          rows={2}
        />
      </div>

      <div>
        <label>Description:</label>
        <textarea
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          rows={5}
        />
      </div>

      <div>
        <label>Keywords (comma separated):</label>
        <textarea
          value={keywords}
          onChange={(e) => setKeywords(e.target.value)}
          rows={2}
        />
      </div>

      <div>
        <label>Cover URL:</label>
        <input
          type="text"
          value={coverUrl}
          onChange={(e) => setCoverUrl(e.target.value)}
        />
      </div>

      <div style={{ display: "flex", gap: "1rem" }}>
        <button type="submit">{submitLabel}</button>
        {onCancel && (
          <button type="button" onClick={onCancel}>
            Cancel
          </button>
        )}
      </div>
    </form>
  );
};

export default GlobalBookForm;
