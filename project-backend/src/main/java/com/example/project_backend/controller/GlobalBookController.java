package com.example.project_backend.controller;

import com.example.project_backend.dto.GlobalBookUpdateRequest;
import com.example.project_backend.model.GlobalBook;
import com.example.project_backend.service.GlobalBookService;
import com.example.project_backend.util.AuthUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/global-books")
public class GlobalBookController {

    private final GlobalBookService globalBookService;

    @Autowired
    public GlobalBookController(GlobalBookService globalBookService) {
        this.globalBookService = globalBookService;
    }

    // ====================
    // USER + ADMIN ENDPOINTS
    // ====================

    // Add a global book to the logged-in user's collection
    @PatchMapping("/{id}/add")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> addGlobalBook(@PathVariable String id) {
        try {
            GlobalBook added = globalBookService.addGlobalBook(id);
            return ResponseEntity.ok(added);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Get filtered/sorted global books (used by frontend)
    @GetMapping("/filtered")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<GlobalBook>> filterGlobalBooks(
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) List<String> keywords,
            @RequestParam(required = false) List<String> submittedBy,
            @RequestParam(required = false) List<String> approvedBy
    ) {
        List<GlobalBook> filtered = globalBookService.getGlobalBooksFilteredAndSorted(
                sortBy, direction, authors, keywords, submittedBy, approvedBy
        );
        return ResponseEntity.ok(filtered);
    }



    @GetMapping("/authors")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<String>> getAllAuthors() {
        List<String> authors = globalBookService.getAllAuthors();
        return ResponseEntity.ok(authors);
    }

    // ====================
    // ADMIN-ONLY ENDPOINTS
    // ====================

    // Edit a global book
    @PutMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GlobalBook> editGlobalBook(
            @PathVariable String id,
            @Valid @RequestBody GlobalBookUpdateRequest dto
    ) {
        try {
            GlobalBook edited = globalBookService.editGlobalBook(id, dto);
            return ResponseEntity.ok(edited);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }


    // Delete a global book
    @DeleteMapping("/admin/{id}/remove")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> removeGlobalBook(@PathVariable String id) {
        try {
            globalBookService.removeGlobalBook(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    // Batch add multiple global books
    @PostMapping("/admin/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<GlobalBook>> addGlobalBooksBatch(
            @Valid @RequestBody List<GlobalBookUpdateRequest> requests) {
        List<GlobalBook> savedBooks = globalBookService.addGlobalBooksBatch(requests);
        return ResponseEntity.ok(savedBooks);
    }


}
