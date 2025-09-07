package com.example.project_backend.model.enums;

public enum BookLanguage {
    EN("English"),
    ES("Spanish"),
    FR("French"),
    DE("German"),
    IT("Italian"),
    PT("Portuguese");
    // ... add more as needed

    private final String displayName;

    BookLanguage(String displayName) {  // Changed from Language to BookLanguage
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}