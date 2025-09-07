package com.example.project_backend.controller;

import com.example.project_backend.dto.*;
import com.example.project_backend.model.PersonalBook;
import com.example.project_backend.model.User;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import com.example.project_backend.repository.PersonalBookRepository;
import com.example.project_backend.repository.UserRepository;
import com.example.project_backend.service.BookOptionsService;
import com.example.project_backend.service.PersonalBookService;
import com.example.project_backend.util.AuthUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/personal-books")
public class PersonalBookController {

    private final PersonalBookService personalBookService;
    private final UserRepository userRepository;
    private final PersonalBookRepository personalBookRepository;
    private final BookOptionsService bookOptionsService;

    @Autowired
    public PersonalBookController(BookOptionsService bookOptionsService, PersonalBookService personalBookService, UserRepository userRepository, PersonalBookRepository personalBookRepository) {
        this.personalBookService = personalBookService;
        this.userRepository = userRepository;
        this.personalBookRepository = personalBookRepository;
        this.bookOptionsService = bookOptionsService;
    }


    // Método auxiliar para autorização simples
    private boolean isNotAuthorized(String bookId) {
        return !AuthUtils.isOwnerOrAdmin(
                bookId,
                personalBookRepository::findById,
                PersonalBook::getUserId,
                userRepository
        );
    }



    @PatchMapping("/{id}/title")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateTitle(
            @PathVariable String id,
            @RequestBody String title) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateTitle(id, title);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/authors")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateAuthors(
            @PathVariable String id,
            @RequestBody List<String> authors) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateAuthors(id, authors);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publisher")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updatePublisher(
            @PathVariable String id,
            @RequestBody String publisher) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updatePublisher(id, publisher);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/description")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateDescription(
            @PathVariable String id,
            @RequestBody String description) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateDescription(id, description);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/keywords")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateKeywords(
            @PathVariable String id,
            @RequestBody List<String> keywords) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateKeywords(id, keywords);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/started-at")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateStartedAt(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startedAt) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateStartedAt(id, startedAt);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/finished-at")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateFinishedAt(
            @PathVariable String id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant finishedAt) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateFinishedAt(id, finishedAt);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/total-pages")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateTotalPages(
            @PathVariable String id,
            @RequestParam Integer totalPages) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateTotalPages(id, totalPages);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/current-page")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateCurrentPage(
            @PathVariable String id,
            @RequestParam Integer currentPage) {
        if (isNotAuthorized(id)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        personalBookService.updateCurrentPage(id, currentPage);
        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{id}/notes")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateNotes(
            @PathVariable String id,
            @RequestBody String newNotes) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        personalBookService.updateNotes(id, newNotes);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/rating")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateRating(
            @PathVariable String id,
            @RequestParam Double value) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            personalBookService.updateRating(id, value);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PatchMapping("/{id}/shared")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateSharedStatus(
            @PathVariable String id,
            @RequestParam boolean value) {  // Changed from @RequestBody to @RequestParam

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        personalBookService.updateSharedStatus(id, value);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/global-stats")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateGlobalStatsStatus(
            @PathVariable String id,
            @RequestParam boolean value) {
        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        try {
            personalBookService.updateIncludeInGlobalStats(id, value);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PatchMapping("/{id}/right-to-left")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateRightToLeft(
            @PathVariable String id,
            @RequestParam boolean value) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            personalBookService.updateRightToLeft(id, value);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }


    @PatchMapping("/{id}/favorite")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateFavoriteStatus(
            @PathVariable String id,
            @RequestParam boolean value) {
        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            personalBookService.updateFavoriteStatus(id, value);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @PatchMapping("/{id}/categories")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateCategories(
            @PathVariable String id,
            @RequestBody List<String> newCategories) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (!bookOptionsService.areValidCategoryStrings(newCategories)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        personalBookService.updateCategories(id, newCategories);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/format")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateFormat(
            @PathVariable String id,
            @RequestParam String newFormat) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (!bookOptionsService.isValidFormat(newFormat)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        personalBookService.updateFormat(id, newFormat);  // PASSA A STRING DIRETO

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reading-status")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateReadingStatus(
            @PathVariable String id,
            @RequestParam String newStatus) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (!bookOptionsService.isValidReadingStatus(newStatus)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        personalBookService.updateReadingStatus(id, newStatus);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/language")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updateLanguage(
            @PathVariable String id,
            @RequestParam String newLanguage) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        if (!bookOptionsService.isValidLanguage(newLanguage)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        personalBookService.updateLanguage(id, newLanguage);

        return ResponseEntity.noContent().build();
    }




    @PatchMapping("/{id}/page-color")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> updatePageColor(
            @PathVariable String id,
            @RequestBody String pageColor) {

        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Validate the color (hex or rgb)
        String hexRegex = "^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$";
        String rgbRegex = "^rgb\\((\\s*\\d+\\s*,){2}\\s*\\d+\\s*\\)$";

        if (!pageColor.matches(hexRegex) && !pageColor.matches(rgbRegex)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        try {
            personalBookService.updatePageColor(id, pageColor);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }



    @DeleteMapping("/{id}/remove")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> removePersonalBook
            (@PathVariable String id) {
        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        personalBookService.deletePersonalBook(id);
        return ResponseEntity.noContent().build();
    }




    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<PersonalBook> updatePersonalBook(
            @PathVariable String id,
            @Valid @RequestPart("request") PersonalBookUpdateRequest request,
            @RequestPart(value="frontCover", required=false) MultipartFile frontCover,
            @RequestPart(value="backCover", required=false) MultipartFile backCover,
            @RequestPart(value="sideCover", required=false) MultipartFile sideCover
    ) {
        if (isNotAuthorized(id)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            PersonalBook updatedBook = personalBookService.updatePersonalBook(id, request, frontCover, backCover, sideCover);
            return ResponseEntity.ok(updatedBook);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }







    private User getAuthorizedTargetUser(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifier is required");
        }

        final String decodedIdentifier = URLDecoder.decode(identifier, StandardCharsets.UTF_8).trim();
        final String decodedIdentifierLower = decodedIdentifier.toLowerCase(); // normaliza para lowercase

        // ✅ Debug: print do identifier decodificado
        System.out.println("Decoded identifier: " + decodedIdentifier);
        System.out.println("Decoded identifier (lowercase): " + decodedIdentifierLower);

        String loggedEmail = AuthUtils.getLoggedUserEmail();
        if (loggedEmail == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        String loggedEmailLower = loggedEmail.toLowerCase();

        // Case 1: self lookup → always allowed
        if (loggedEmailLower.equals(decodedIdentifierLower)) {
            return userRepository.findByIdIgnoreCase(decodedIdentifier)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        }

        // Fetch logged user for role checks
        User loggedUser = userRepository.findByIdIgnoreCase(loggedEmailLower)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));

        // Case 2: admin → can find by email OR nickname
        if (loggedUser.isAdmin()) {
            return userRepository.findByIdIgnoreCase(decodedIdentifierLower)
                    .or(() -> userRepository.findByNicknameIgnoreCase(decodedIdentifier))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        }

        // Normal user → only search by nickname (case-sensitive now)
        // Normal user → search by ID/email OR nickname
        User targetUser = userRepository.findByIdIgnoreCase(decodedIdentifierLower)
                .or(() -> userRepository.findByNicknameIgnoreCase(decodedIdentifier))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Block if books are hidden, unless the logged user is the owner or an admin
        if (!targetUser.isBooksVisible()) {
            boolean isOwner = loggedEmailLower.equals(targetUser.getId().toLowerCase());
            if (!isOwner && !loggedUser.isAdmin()) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This user's books are not visible");
            }
        }


        return targetUser;
    }

    @GetMapping({"/filtered/{identifier}", "/filtered"})
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<PersonalBook>> getFilteredBooksByUser(
            @PathVariable(value = "identifier", required = false) String identifier,

            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,

            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) Boolean shared,
            @RequestParam(required = false) Boolean includeInGlobalStats,

            @RequestParam(required = false) List<String> format,
            @RequestParam(required = false) List<String> language,
            @RequestParam(required = false) List<String> readingStatus,

            @RequestParam(required = false) List<String> categoriesInclude,
            @RequestParam(required = false) List<String> authors,

            @RequestParam(defaultValue = "false") boolean includeAllUsers
    ) {
        String loggedUserEmail = AuthUtils.getLoggedUserEmail();
        boolean isAdmin = AuthUtils.userIsAdmin(userRepository);

        String userId;

        if (includeAllUsers && isAdmin) {
            userId = null;
        } else if (identifier == null || identifier.isBlank()) {
            // /filtered → logged user
            userId = loggedUserEmail;
        } else {
            User targetUser = getAuthorizedTargetUser(identifier);
            userId = targetUser.getId();
        }

        boolean isOwner = (userId != null && userId.equals(loggedUserEmail));
        boolean isOwnerOrAdmin = isOwner || isAdmin;

        // Chama o service com filtros
        List<PersonalBook> books = personalBookService.getBooksFilteredAndSorted(
                userId,
                sortBy, direction,
                favorite, shared, includeInGlobalStats,
                format, language, readingStatus,
                categoriesInclude,
                authors,
                isOwnerOrAdmin   // 👈 pass here
        );

        return ResponseEntity.ok(books);
    }





    @GetMapping("/authors/{identifier}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<String>> getAuthorsByIdentifier(@PathVariable String identifier) {
        // Busca o usuário pelo email ou nickname
        Optional<User> targetUserOpt = userRepository.findById(identifier);
        if (targetUserOpt.isEmpty()) {
            targetUserOpt = userRepository.findByNicknameIgnoreCase(identifier);
        }

        if (targetUserOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Collections.emptyList());
        }

        User targetUser = targetUserOpt.get();

        // Verifica se dashboard e livros estão visíveis
        if (!targetUser.isDashboardVisible() || !targetUser.isBooksVisible()) {
            return ResponseEntity.status(403).body(Collections.emptyList());
        }

        // Busca livros do usuário alvo que estão compartilhados (shared = true)
        List<PersonalBook> books = personalBookRepository.findAllByUserId(targetUser.getId())
                .stream()
                .filter(PersonalBook::isShared) // só pega livros compartilhados
                .collect(Collectors.toList());

        // Coleta autores únicos
        Set<String> authors = books.stream()
                .flatMap(book -> book.getAuthors() != null ? book.getAuthors().stream() : Stream.empty())
                .collect(Collectors.toSet());

        return ResponseEntity.ok(new ArrayList<>(authors));
    }

    @GetMapping("/authors/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<String>> getAllAuthors() {
        // Busca todos os livros de todos os usuários
        List<PersonalBook> allBooks = personalBookRepository.findAll()
                .stream()
                // Filtra apenas livros que são compartilhados
                .filter(PersonalBook::isShared)
                .collect(Collectors.toList());

        // Coleta autores únicos
        Set<String> authors = allBooks.stream()
                .flatMap(book -> book.getAuthors() != null ? book.getAuthors().stream() : Stream.empty())
                .collect(Collectors.toSet());

        return ResponseEntity.ok(new ArrayList<>(authors));
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<PersonalBookResponse> getPersonalBookById(
            @PathVariable String id) {
        Optional<PersonalBook> optionalBook = personalBookRepository.findById(id);

        if (optionalBook.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }

        PersonalBook book = optionalBook.get();
        String currentUserId = AuthUtils.getLoggedUserEmail();
        boolean isAdmin = AuthUtils.userIsAdmin(userRepository);
        boolean isOwner = book.getUserId().equals(currentUserId);

        if (book.isShared() || isOwner || isAdmin) {
            return ResponseEntity.ok(new PersonalBookResponse(book));
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
        }
    }

    @GetMapping("/count-by-global/{globalBookId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Long> countPersonalBooksByGlobalBook(@PathVariable String globalBookId) {
        String userId = AuthUtils.getLoggedUserEmail(); // assuming userId = email here
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        long count = personalBookService.countUserPersonalBooksByGlobalBook(userId, globalBookId);
        return ResponseEntity.ok(count);
    }








    // ====================
    // ADMIN ENDPOINTS
    // ====================

    @PostMapping("/admin/batch-create")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> adminBatchCreatePersonalBooks(
            @Valid @RequestBody List<AdminPersonalBookBatchRequest> batchRequests) {

        try {
            List<PersonalBook> createdBooks = personalBookService.adminBatchCreatePersonalBooks(batchRequests);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdBooks);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(new ErrorResponse("Failed to create books"));
        }
    }

    // Simple error response class
    public record ErrorResponse(String message) {}

}
