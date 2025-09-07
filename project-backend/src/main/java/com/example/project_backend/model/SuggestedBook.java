package com.example.project_backend.model;

import com.example.project_backend.model.enums.BookSuggestionStatus;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "suggestedBooks")
public class SuggestedBook {
    @Id
    private String id;

    private String title;
    private List<String> authors;           // ✅ Now a list
    private String description;
    private String submittedBy;             // user email who suggested
    private Instant submittedAt;            // timestamp of suggestion
    private List<String> keywords;
    private BookSuggestionStatus status;   // PENDING, APPROVED, REJECTED
    private String rejectionReason;

    public SuggestedBook() {
    }

    // ✅ Constructor for creating new suggestions (defaults to PENDING)
    public SuggestedBook(
            String id,
            String title,
            List<String> authors,
            String description,
            String submittedBy,
            Instant submittedAt,
            List<String> keywords
    ) {
        this.id = id;
        this.title = title;
        this.authors = authors;
        this.description = description;
        this.submittedBy = submittedBy;
        this.submittedAt = submittedAt;
        this.keywords = keywords;
        this.status = BookSuggestionStatus.PENDING;            // ✅ Default
        this.rejectionReason = null;        // ✅ Default
    }

    // ==== Getters and Setters ====

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public void setAuthors(List<String> authors) {
        this.authors = authors;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSubmittedBy() {
        return submittedBy;
    }

    public void setSubmittedBy(String submittedBy) {
        this.submittedBy = submittedBy;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public BookSuggestionStatus getStatus() {
        return status;
    }

    public void setStatus(BookSuggestionStatus status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}
