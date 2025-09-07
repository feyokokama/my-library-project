package com.example.project_backend.controller;

import com.example.project_backend.dto.RejectionReasonRequest;
import com.example.project_backend.dto.SuggestedBookRequest;
import com.example.project_backend.model.SuggestedBook;
import com.example.project_backend.model.enums.BookSuggestionStatus;
import com.example.project_backend.repository.SuggestedBookRepository;
import com.example.project_backend.repository.UserRepository;
import com.example.project_backend.service.SuggestedBookService;
import com.example.project_backend.util.AuthUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suggested-books")
public class SuggestedBookController {

    private final SuggestedBookService suggestedBookService;
    private final UserRepository userRepository;
    private final SuggestedBookRepository suggestedBookRepository;

    @Autowired
    public SuggestedBookController(
            SuggestedBookService suggestedBookService,
            UserRepository userRepository,
            SuggestedBookRepository suggestedBookRepository) {
        this.suggestedBookService = suggestedBookService;
        this.userRepository = userRepository;
        this.suggestedBookRepository = suggestedBookRepository;
    }

    // ====================
    // HELPER METHODS
    // ====================

    private boolean isNotAuthorized(String bookId) {
        return !AuthUtils.isOwnerOrAdmin(
                bookId,
                suggestedBookRepository::findById,
                SuggestedBook::getSubmittedBy,
                userRepository
        );
    }


    // ====================
    // USER ENDPOINTS
    // ====================

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<SuggestedBook> suggestBook(
            @Valid @RequestBody SuggestedBookRequest request) {
        String userEmail = AuthUtils.getLoggedUserEmail();
        if (userEmail == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SuggestedBook saved = suggestedBookService.suggestBookFromDto(request, userEmail);
        return ResponseEntity.ok(saved);
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<SuggestedBook> updateSuggestion(
            @PathVariable String id,
            @Valid @RequestBody SuggestedBookRequest dto) {

        SuggestedBook existing = suggestedBookRepository.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        // Only allow if owner or admin
        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Only pending books can be updated
        if (existing.getStatus() != BookSuggestionStatus.PENDING) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        SuggestedBook updated = suggestedBookService.updateSuggestion(id, dto);
        return ResponseEntity.ok(updated);
    }



    @DeleteMapping("/{id}/remove")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<Void> removeSuggestion(@PathVariable String id) {

        SuggestedBook existing = suggestedBookRepository.findById(id).orElse(null);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        // Only allow if owner or admin
        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Only pending books can be deleted
        if (existing.getStatus() != BookSuggestionStatus.PENDING) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        suggestedBookService.deleteSuggestion(id);
        return ResponseEntity.noContent().build();
    }







    // ====================
    // ADMIN-ONLY ENDPOINTS
    // ====================


    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{id}/approve")
    public ResponseEntity<SuggestedBook> approveSuggestion(@PathVariable String id) {
        try {
            SuggestedBook approved = suggestedBookService.approveSuggestion(id);
            return ResponseEntity.ok(approved);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }



    @PatchMapping("/admin/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SuggestedBook> rejectSuggestion(
            @PathVariable String id,
            @RequestBody RejectionReasonRequest request) {

        SuggestedBook rejected = suggestedBookService.rejectSuggestion(id, request.getReason());
        return ResponseEntity.ok(rejected);
    }

    @GetMapping("/admin/user/{userId}/suggestions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SuggestedBook>> getSuggestionsByUserId(@PathVariable String userId) {
        List<SuggestedBook> suggestions = suggestedBookService.getSuggestionsByUserId(userId);
        return ResponseEntity.ok(suggestions);
    }


    // ====================
    // USER + ADMIN ENDPOINTS
    // ====================

    @GetMapping("/filtered")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<List<SuggestedBook>> getFilteredSuggestions(
            @RequestParam(defaultValue = "submittedAt") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,

            // Optional filters
            @RequestParam(required = false) String submittedBy,         // explicit user filter
            @RequestParam(defaultValue = "false") boolean onlyMine,     // quick self filter
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) List<String> keywords,
            @RequestParam(required = false) BookSuggestionStatus status
    ) {
        String currentUserEmail = AuthUtils.getLoggedUserEmail();
        if (onlyMine) {
            submittedBy = currentUserEmail; // overrides any other submittedBy
        }

        List<SuggestedBook> books = suggestedBookService.getSuggestionsFilteredAndSorted(
                submittedBy,
                authors,
                keywords,
                status,
                sortBy,
                direction
        );

        return ResponseEntity.ok(books);
    }

    // ====================
    // ADMIN BATCH OPERATIONS
    // ====================
    @PostMapping("/admin/batch")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SuggestedBook>> bulkInsertSuggestions(@RequestBody List<SuggestedBook> suggestions) {
        List<SuggestedBook> saved = suggestedBookService.saveAll(suggestions);
        return ResponseEntity.ok(saved);
    }
}
