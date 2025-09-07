package com.example.project_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public class GlobalBookUpdateRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 150, message = "Title must be between 1 and 150 characters")
    @Pattern(
            regexp = "^[A-Za-z0-9À-ÿ ,.'’\"()\\-:;!?]+$",
            message = "Title contains invalid characters"
    )
    private String title;

    @NotEmpty(message = "At least one author is required")
    @Size(max = 10, message = "You can specify at most 10 authors")
    private List<
            @NotBlank(message = "Author name cannot be blank")
            @Size(max = 50, message = "Author name cannot exceed 50 characters")
            @Pattern(
                    regexp = "^[A-Za-zÀ-ÿ .'-]+$",
                    message = "Author name contains invalid characters"
            )
                    String
            > authors;

    @Size(max = 1000, message = "Description can't exceed 1000 characters")
    private String description;

    private String coverUrl;

    @NotEmpty(message = "At least one keyword is required")
    @Size(max = 15, message = "You can specify at most 15 keywords")
    private List<
            @NotBlank(message = "Keyword cannot be blank")
            @Size(max = 30, message = "Keyword cannot exceed 30 characters")
            @Pattern(
                    regexp = "^[A-Za-z0-9_-]+$",
                    message = "Keyword can only contain letters, numbers, underscores, and hyphens"
            )
                    String
            > keywords;

    // Getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getAuthors() { return authors; }
    public void setAuthors(List<String> authors) { this.authors = authors; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
}
