package com.example.project_backend.controller;

import com.example.project_backend.service.BookOptionsService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/options")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class OptionsController {

    private final BookOptionsService bookOptionsService;

    public OptionsController(BookOptionsService bookOptionsService) {
        this.bookOptionsService = bookOptionsService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(bookOptionsService.getAllowedCategories());
    }

    @GetMapping("/formats")
    public ResponseEntity<List<String>> getFormats() {
        return ResponseEntity.ok(bookOptionsService.getAllowedFormats());
    }

    @GetMapping("/languages")
    public ResponseEntity<List<String>> getLanguages() {
        return ResponseEntity.ok(bookOptionsService.getAllowedLanguages());
    }

    @GetMapping("/reading-statuses")
    public ResponseEntity<List<String>> getReadingStatuses() {
        return ResponseEntity.ok(bookOptionsService.getAllowedReadingStatuses());
    }
}
