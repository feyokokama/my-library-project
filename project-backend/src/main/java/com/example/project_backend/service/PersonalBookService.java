package com.example.project_backend.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.project_backend.dto.AdminPersonalBookBatchRequest;
import com.example.project_backend.dto.PersonalBookRequest;
import com.example.project_backend.dto.PersonalBookUpdateRequest;
import com.example.project_backend.model.GlobalBook;
import com.example.project_backend.model.PersonalBook;
import com.example.project_backend.model.User;
import com.example.project_backend.model.enums.BookCategory;
import com.example.project_backend.model.enums.BookFormat;
import com.example.project_backend.model.enums.BookLanguage;
import com.example.project_backend.model.enums.BookReadingStatus;
import com.example.project_backend.repository.GlobalBookRepository;
import com.example.project_backend.repository.PersonalBookRepository;
import com.example.project_backend.repository.UserRepository;
import com.example.project_backend.util.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.data.mongodb.core.query.Query;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PersonalBookService {

    private final PersonalBookRepository personalBookRepository;
    private final GlobalBookRepository globalBookRepository;
    private final MongoTemplate mongoTemplate;
    private final BookOptionsService bookOptionsService;  // Use apenas este

    private final UserRepository userRepository;

    private final Cloudinary cloudinary;

    @Autowired
    public PersonalBookService(
            PersonalBookRepository personalBookRepository,
            GlobalBookRepository globalBookRepository,
            MongoTemplate mongoTemplate,
            BookOptionsService bookOptionsService,  // Injete só um
            Cloudinary cloudinary,
            UserRepository userRepository
    ) {
        this.personalBookRepository = personalBookRepository;
        this.globalBookRepository = globalBookRepository;
        this.mongoTemplate = mongoTemplate;
        this.bookOptionsService = bookOptionsService;  // Atribua só este
        this.cloudinary = cloudinary;
        this.userRepository = userRepository;
    }

    public List<PersonalBook> getAllBooksSorted(String sortBy, String direction) {
        String userEmail = AuthUtils.getLoggedUserEmail();

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        // Whitelist fields allowed to sort by (adjust based on PersonalBook fields)
        if (!List.of("title", "author", "submittedAt", "published").contains(sortBy)) {
            sortBy = "title"; // default fallback
        }

        Sort sort = Sort.by(sortDirection, sortBy);
        return personalBookRepository.findByUserId(userEmail, sort);
    }

    public Map<String, List<PersonalBook>> getBooksGroupedByCategory(String sortBy, String direction) {
        // 1. Get authenticated user
        String userEmail = AuthUtils.getLoggedUserEmail();
        if (userEmail == null) {
            throw new SecurityException("User not authenticated");
        }

        // 2. Validate and parse sorting parameters
        Sort.Direction sortDirection = Sort.Direction.fromOptionalString(direction)
                .orElse(Sort.Direction.ASC);

        sortBy = List.of("title", "author").contains(sortBy) ? sortBy : "title";

        // 3. Fetch books with sorting
        Sort sort = Sort.by(sortDirection, sortBy);
        List<PersonalBook> books = personalBookRepository.findByUserId(userEmail, sort);

        // 4. Group by category (using enum names)
        Map<String, List<PersonalBook>> grouped = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (PersonalBook book : books) {
            List<BookCategory> categories = book.getCategories();

            if (categories == null || categories.isEmpty()) {
                grouped.computeIfAbsent("Uncategorized", k -> new ArrayList<>()).add(book);
            } else {
                for (BookCategory category : categories) {
                    grouped.computeIfAbsent(category.name(), k -> new ArrayList<>()).add(book);
                }
            }
        }

        return grouped;
    }

    public List<PersonalBook> getAllBooksForAdminSorted(String sortBy, String direction) {
        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        // Whitelist fields allowed to sort by
        if (!List.of("title", "author", "submittedAt", "published").contains(sortBy)) {
            sortBy = "title"; // default fallback
        }

        Sort sort = Sort.by(sortDirection, sortBy);
        return personalBookRepository.findAll(sort);
    }

    public boolean isOwner(String bookId, String userEmail) {
        PersonalBook book = personalBookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));
        return AuthUtils.isOwner(book.getUserId(), userEmail);
    }

    public long countUserPersonalBooksByGlobalBook(String userId, String globalBookId) {
        return personalBookRepository.countByUserIdAndGlobalBookId(userId, globalBookId);
    }

    public PersonalBook updatePersonalBookFromRequest(String id, PersonalBookRequest dto) {
        // 1. Buscar livro existente ou lançar exceção
        PersonalBook existing = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found with ID: " + id));

        // 2. Validar e atualizar categorias (se fornecidas)
        if (dto.getCategories() != null && !dto.getCategories().isEmpty()) {
            if (!bookOptionsService.areValidCategories(dto.getCategories())) {
                throw new RuntimeException("Invalid categories provided: " + dto.getCategories());
            }
            existing.setCategories(dto.getCategories()); // já é List<BookCategory>
        }

        // 3. Validar e atualizar formato (se fornecido)
        if (dto.getFormat() != null) {
            try {
                BookFormat format = BookFormat.valueOf(dto.getFormat().name());
                existing.setFormat(format);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid book format: " + dto.getFormat());
            }
        }

        // 4. Validar e atualizar status de leitura (se fornecido)
        if (dto.getReadingStatus() != null) {
            try {
                BookReadingStatus status = BookReadingStatus.valueOf(dto.getReadingStatus().name());
                existing.setReadingStatus(status);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid reading status: " + dto.getReadingStatus());
            }
        }

        // 5. Validar e atualizar linguagem (se fornecida)
        if (dto.getLanguage() != null) {
            try {
                BookLanguage language = BookLanguage.valueOf(dto.getLanguage().name());
                existing.setLanguage(language);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid language: " + dto.getLanguage());
            }
        }

        // 6. Validar e atualizar rating (se fornecido)
        if (dto.getRating() != null) {
            BigDecimal bd = BigDecimal.valueOf(dto.getRating());
            if (bd.scale() > 2) {
                throw new RuntimeException("Rating must have max 2 decimal places");
            }
            existing.setRating(dto.getRating());
        }

        // 7. Validar includeInGlobalStats (se for true e antes estava false)
        if (dto.isIncludeInGlobalStats() && !existing.isIncludeInGlobalStats()) {
            boolean conflict = personalBookRepository.existsByUserIdAndGlobalBookIdAndIncludeInGlobalStatsTrue(
                    existing.getUserId(), existing.getGlobalBookId());
            if (conflict) {
                throw new RuntimeException(
                        "Cannot include this book in global stats: Another book with the same global ID is already included."
                );
            }
        }
        existing.setIncludeInGlobalStats(dto.isIncludeInGlobalStats());

        // 8. Validar timeline de leitura (startedAt <= finishedAt)
        if (dto.getStartedAt() != null && dto.getFinishedAt() != null
                && dto.getStartedAt().isAfter(dto.getFinishedAt())) {
            throw new RuntimeException("startedAt (" + dto.getStartedAt() + ") cannot be after finishedAt (" + dto.getFinishedAt() + ").");
        }
        if (dto.getStartedAt() != null) existing.setStartedAt(dto.getStartedAt());
        if (dto.getFinishedAt() != null) existing.setFinishedAt(dto.getFinishedAt());

        // 9. Atualizar demais campos se fornecidos
        if (dto.getTitle() != null) existing.setTitle(dto.getTitle());
        if (dto.getAuthors() != null) existing.setAuthors(dto.getAuthors());
        if (dto.getPublisher() != null) existing.setPublisher(dto.getPublisher());
        if (dto.getDescription() != null) existing.setDescription(dto.getDescription());
        if (dto.getFrontCoverUrl() != null) existing.setFrontCoverUrl(dto.getFrontCoverUrl());
        if (dto.getBackCoverUrl() != null) existing.setBackCoverUrl(dto.getBackCoverUrl());
        if (dto.getSideCoverUrl() != null) existing.setSideCoverUrl(dto.getSideCoverUrl());
        if (dto.getKeywords() != null) existing.setKeywords(dto.getKeywords());
        if (dto.getNotes() != null) existing.setNotes(dto.getNotes());

        // 10. Atualizar flags
        existing.setFavorite(dto.isFavorite());
        existing.setShared(dto.isShared());

        // 11. Validar currentPage <= totalPages (se ambos fornecidos)
        if (dto.getTotalPages() != null && dto.getCurrentPage() != null
                && dto.getCurrentPage() > dto.getTotalPages()) {
            throw new RuntimeException(
                    "currentPage (" + dto.getCurrentPage() + ") cannot exceed totalPages (" + dto.getTotalPages() + ")."
            );
        }
        if (dto.getTotalPages() != null) existing.setTotalPages(dto.getTotalPages());
        if (dto.getCurrentPage() != null) existing.setCurrentPage(dto.getCurrentPage());

        // 12. Atualizar lastUpdatedAt
        existing.setLastUpdatedAt(Instant.now());

        return personalBookRepository.save(existing);
    }



    public PersonalBook updatePersonalBook(
            String id,
            PersonalBookUpdateRequest request,
            MultipartFile frontCover,
            MultipartFile backCover,
            MultipartFile sideCover
    ) throws IOException {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        // --- Basic fields ---
        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getAuthors() != null) book.setAuthors(request.getAuthors());
        if (request.getPublisher() != null) book.setPublisher(request.getPublisher());
        if (request.getDescription() != null) book.setDescription(request.getDescription());
        if (request.getKeywords() != null) book.setKeywords(request.getKeywords());
        if (request.getNotes() != null) book.setNotes(request.getNotes());
        if (request.getPageColor() != null) book.setPageColor(request.getPageColor());
        if (request.getStartedAt() != null) book.setStartedAt(request.getStartedAt());
        if (request.getFinishedAt() != null) book.setFinishedAt(request.getFinishedAt());

        // --- Pages (cross-field logic) ---
        if (request.getTotalPages() != null) {
            if (book.getCurrentPage() != null && request.getTotalPages() < book.getCurrentPage()) {
                throw new IllegalArgumentException("Total pages cannot be less than current page");
            }
            book.setTotalPages(request.getTotalPages());
        }

        if (request.getCurrentPage() != null) {
            if (book.getTotalPages() == null) {
                throw new IllegalArgumentException("Cannot set current page when total pages is undefined");
            }
            if (request.getCurrentPage() > book.getTotalPages()) {
                throw new IllegalArgumentException("Current page cannot exceed total pages");
            }
            book.setCurrentPage(request.getCurrentPage());
        }

        // --- Booleans ---
        if (request.getShared() != null) book.setShared(request.getShared());
        if (request.getFavorite() != null) book.setFavorite(request.getFavorite());
        if (request.getRightToLeft() != null) book.setRightToLeft(request.getRightToLeft());

        // --- Include in global stats (DB rule) ---
        if (request.getIncludeInGlobalStats() != null) {
            if (request.getIncludeInGlobalStats()) {
                boolean alreadyIncluded = personalBookRepository.existsByUserIdAndGlobalBookIdAndIncludeInGlobalStatsTrue(
                        book.getUserId(), book.getGlobalBookId()
                );
                if (alreadyIncluded && !book.isIncludeInGlobalStats()) {
                    throw new RuntimeException("Only one personal book per global book can be included in global stats.");
                }
                book.setIncludeInGlobalStats(true);
            } else {
                book.setIncludeInGlobalStats(false);
            }
        }

        // --- Categories ---
        if (request.getCategories() != null) book.setCategories(request.getCategories());

        // --- Enums ---
        if (request.getFormat() != null) {
            if (!bookOptionsService.isValidFormat(request.getFormat().name())) {
                throw new RuntimeException("Invalid book format: " + request.getFormat());
            }
            book.setFormat(request.getFormat());
        }

        if (request.getReadingStatus() != null) {
            if (!bookOptionsService.isValidReadingStatus(request.getReadingStatus().name())) {
                throw new RuntimeException("Invalid reading status: " + request.getReadingStatus());
            }
            book.setReadingStatus(request.getReadingStatus());
        }

        if (request.getLanguage() != null) {
            if (!bookOptionsService.isValidLanguage(request.getLanguage().name())) {
                throw new RuntimeException("Invalid language: " + request.getLanguage());
            }
            book.setLanguage(request.getLanguage());
        }

        // --- Rating ---
        if (request.getRating() != null) book.setRating(Math.floor(request.getRating()));

        // --- Covers ---
        if (frontCover != null && !frontCover.isEmpty()) {
            book.setFrontCoverUrl(uploadToCloudinary(frontCover, "bookCovers/" + id, "front"));
        }
        if (backCover != null && !backCover.isEmpty()) {
            book.setBackCoverUrl(uploadToCloudinary(backCover, "bookCovers/" + id, "back"));
        }
        if (sideCover != null && !sideCover.isEmpty()) {
            book.setSideCoverUrl(uploadToCloudinary(sideCover, "bookCovers/" + id, "side"));
        }

        book.setLastUpdatedAt(Instant.now());

        return personalBookRepository.save(book);
    }


    private String uploadToCloudinary(MultipartFile file, String folder, String publicId) throws IOException {
        File tempFile = File.createTempFile("upload-", file.getOriginalFilename());
        file.transferTo(tempFile);

        Map uploadResult = cloudinary.uploader().upload(tempFile, ObjectUtils.asMap(
                "folder", folder,
                "public_id", publicId,
                "overwrite", true
        ));

        return uploadResult.get("secure_url").toString();
    }



    public void updatePageColor(String id, String pageColor) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));
        book.setPageColor(pageColor);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void deletePersonalBook(String id) {
        // 1. Make sure book exists
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        // 2. Cloudinary deletion
        String folderPath = "bookCovers/" + id;
        try {
            cloudinary.api().deleteResourcesByPrefix(folderPath + "/", ObjectUtils.emptyMap());
            cloudinary.api().deleteFolder(folderPath, ObjectUtils.emptyMap());
            System.out.println("Deleted Cloudinary folder: " + folderPath);
        } catch (Exception e) {
            if (e.getMessage().contains("Can't find folder")) {
                System.out.println("No Cloudinary folder to delete for book: " + id);
            } else {
                System.err.println("⚠ Failed to delete Cloudinary folder: " + e.getMessage());
            }
        }

        // 3. Delete MongoDB document
        personalBookRepository.deleteById(id);
    }

    public void updateTitle(String id, String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title must not be null or blank");
        }

        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setTitle(title);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateAuthors(String id, List<String> authors) {
        if (authors == null || authors.isEmpty() || authors.stream().anyMatch(a -> a == null || a.isBlank())) {
            throw new IllegalArgumentException("At least one non-blank author is required");
        }

        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setAuthors(authors);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updatePublisher(String id, String publisher) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setPublisher(publisher); // Nullable, no strict validation
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateDescription(String id, String description) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setDescription(description); // Nullable, no strict validation
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateKeywords(String id, List<String> keywords) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setKeywords(keywords); // Nullable
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateStartedAt(String id, Instant startedAt) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setStartedAt(startedAt); // Nullable
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateFinishedAt(String id, Instant finishedAt) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        book.setFinishedAt(finishedAt); // Nullable
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateTotalPages(String id, Integer totalPages) {
        if (totalPages != null && totalPages < 1) {
            throw new IllegalArgumentException("Total pages must be a positive number");
        }

        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        Integer currentPage = book.getCurrentPage();

        // Validate that totalPages is not less than currentPage
        if (totalPages != null && currentPage != null && totalPages < currentPage) {
            throw new IllegalArgumentException("Total pages cannot be less than current page");
        }

        book.setTotalPages(totalPages);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateCurrentPage(String id, Integer currentPage) {
        if (currentPage != null && currentPage < 0) {
            throw new IllegalArgumentException("Current page cannot be negative");
        }

        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        Integer totalPages = book.getTotalPages();

        // Don't allow setting currentPage if totalPages is null
        if (currentPage != null && totalPages == null) {
            throw new IllegalArgumentException("Cannot set current page when total pages is not defined");
        }

        // Validate currentPage is not greater than totalPages
        if (currentPage != null && currentPage > totalPages) {
            throw new IllegalArgumentException("Current page cannot be greater than total pages");
        }

        book.setCurrentPage(currentPage);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateSharedStatus(String id, boolean value) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));
        book.setShared(value);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateIncludeInGlobalStats(String id, boolean value) {
        PersonalBook existing = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        // Only allow one personal book per globalBookId to have includeInGlobalStats = true
        if (value) {
            boolean alreadyIncluded = personalBookRepository.existsByUserIdAndGlobalBookIdAndIncludeInGlobalStatsTrue(
                    existing.getUserId(), existing.getGlobalBookId()
            );

            // If another one already has it true, and it's not this one
            if (alreadyIncluded && !existing.isIncludeInGlobalStats()) {
                throw new RuntimeException("Only one personal book per global book can be included in global stats.");
            }
        }

        // Update and save
        existing.setIncludeInGlobalStats(value);
        existing.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(existing);
    }

    public void updateRightToLeft(String id, boolean value) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        book.setRightToLeft(value);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateCategories(String id, List<String> newCategoryStrings) {
        // 1. Find the book or throw
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));

        // 2. Convert String categories to BookCategory enums
        List<BookCategory> newCategories = newCategoryStrings.stream()
                .map(c -> {
                    try {
                        return BookCategory.valueOf(c.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        throw new RuntimeException("Invalid book category: " + c);
                    }
                })
                .collect(Collectors.toList());

        // 3. Update the book
        book.setCategories(newCategories);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateFormat(String personalBookId, String newFormatStr) {
        if (newFormatStr == null || newFormatStr.isBlank()) {
            throw new IllegalArgumentException("Format must not be null or empty");
        }

        if (!bookOptionsService.isValidFormat(newFormatStr)) {
            throw new RuntimeException("Invalid book format: " + newFormatStr);
        }

        BookFormat newFormat = bookOptionsService.toFormatEnum(newFormatStr);

        PersonalBook book = personalBookRepository.findById(personalBookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setFormat(newFormat);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateReadingStatus(String personalBookId, String newStatusStr) {
        if (newStatusStr == null || newStatusStr.isBlank()) {
            throw new IllegalArgumentException("Reading status must not be null or empty");
        }

        if (!bookOptionsService.isValidReadingStatus(newStatusStr)) {
            throw new RuntimeException("Invalid reading status: " + newStatusStr);
        }

        BookReadingStatus newStatus = bookOptionsService.toReadingStatusEnum(newStatusStr);

        PersonalBook book = personalBookRepository.findById(personalBookId)
                .orElseThrow(() -> new RuntimeException("Book not found"));

        book.setReadingStatus(newStatus);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateLanguage(String bookId, String newLanguageStr) {
        if (newLanguageStr == null || newLanguageStr.isBlank()) {
            throw new IllegalArgumentException("Language must not be null or empty");
        }

        if (!bookOptionsService.isValidLanguage(newLanguageStr)) {
            throw new RuntimeException("Invalid language: " + newLanguageStr);
        }

        BookLanguage newLanguage = bookOptionsService.toLanguageEnum(newLanguageStr);

        PersonalBook book = personalBookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));

        book.setLanguage(newLanguage);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateRating(String id, Double newRating) {
        if (newRating == null || newRating < 0.0 || newRating > 5.0) {
            throw new IllegalArgumentException("Rating must be between 0.0 and 5.0");
        }
        BigDecimal bd = BigDecimal.valueOf(newRating);
        if (bd.scale() > 2) {
            throw new IllegalArgumentException("Rating must have max 2 decimal places");
        }
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found"));
        book.setRating(newRating);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateNotes(String bookId, String newNotes) {
        PersonalBook book = personalBookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));

        book.setNotes(newNotes);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }

    public void updateFavoriteStatus(String id, boolean value) {
        PersonalBook book = personalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personal book not found"));
        book.setFavorite(value);
        book.setLastUpdatedAt(Instant.now());
        personalBookRepository.save(book);
    }




    public List<PersonalBook> getBooksFilteredAndSorted(
            String userId,
            String sortBy,
            String direction,
            Boolean favorite,
            Boolean shared,
            Boolean includeInGlobalStats,
            List<String> format,
            List<String> language,
            List<String> readingStatus,
            List<String> categoriesInclude,
            List<String> authors,
            boolean isOwnerOrAdmin   // 👈 new param
    ) {
        Query query = new Query();

        // Filtrar apenas pelos livros do usuário se userId não for nulo
        if (userId != null) {
            query.addCriteria(Criteria.where("userId").is(userId));
        }

        // Se não é dono nem admin, restringe a livros compartilhados
        if (!isOwnerOrAdmin) {
            query.addCriteria(Criteria.where("shared").is(true));
        }

        // Booleanos
        if (favorite != null) query.addCriteria(Criteria.where("favorite").is(favorite));
        if (shared != null) query.addCriteria(Criteria.where("shared").is(shared));
        if (includeInGlobalStats != null) query.addCriteria(Criteria.where("includeInGlobalStats").is(includeInGlobalStats));

        // Enums como lista
        if (format != null && !format.isEmpty()) query.addCriteria(Criteria.where("format").in(format));
        if (language != null && !language.isEmpty()) query.addCriteria(Criteria.where("language").in(language));
        if (readingStatus != null && !readingStatus.isEmpty()) query.addCriteria(Criteria.where("readingStatus").in(readingStatus));

        // Categorias
        if (categoriesInclude != null && !categoriesInclude.isEmpty()) {
            query.addCriteria(Criteria.where("categories").in(categoriesInclude));
        }

        // Authors
        if (authors != null && !authors.isEmpty()) {
            List<String> normalizedAuthors = authors.stream()
                    .filter(a -> a != null && !a.isBlank())
                    .map(String::trim)
                    .collect(Collectors.toList());

            if (!normalizedAuthors.isEmpty()) {
                query.addCriteria(Criteria.where("authors").in(normalizedAuthors));
            }
        }

        // Ordenação
        List<String> allowedSortFields = List.of("title", "rating", "publisher", "importedAt", "lastUpdatedAt", "totalPages");
        sortBy = sortBy.toLowerCase();
        if (!allowedSortFields.contains(sortBy)) sortBy = "title";

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        query.with(Sort.by(sortDirection, sortBy));

        return mongoTemplate.find(query, PersonalBook.class);
    }


    public List<String> getAuthorsForUser(String userId) {
        List<PersonalBook> personalBooks = personalBookRepository.findAllByUserId(userId);

        return personalBooks.stream()
                .flatMap(book -> book.getAuthors().stream())
                .filter(Objects::nonNull)
                .map(String::trim)
                .distinct()
                .sorted(String::compareToIgnoreCase)
                .collect(Collectors.toList());
    }



    public List<PersonalBook> getBooksByUserIdentifier(
            String identifier,
            String sortBy,
            String direction,
            Boolean favorite,
            Boolean shared,
            Boolean includeInGlobalStats,
            List<String> format,
            List<String> language,
            List<String> readingStatus,
            List<String> categoriesInclude,
            List<String> authors
    ) {
        final String idToSearch = identifier;

        User user = userRepository.findById(idToSearch)
                .orElseGet(() -> userRepository.findByNicknameIgnoreCase(idToSearch)
                        .orElseThrow(() -> new RuntimeException("User not found")));

        Query query = new Query();

        // Filtra apenas pelos livros do usuário
        query.addCriteria(Criteria.where("userId").is(user.getId()));

        // Booleanos
        if (favorite != null) query.addCriteria(Criteria.where("favorite").is(favorite));

        // 🔹 Filtra por shared
        if (shared == null || shared) {
            query.addCriteria(Criteria.where("shared").is(true));
        } else {
            query.addCriteria(Criteria.where("shared").is(false));
        }

        if (includeInGlobalStats != null) query.addCriteria(Criteria.where("includeInGlobalStats").is(includeInGlobalStats));

        // Enums como lista
        if (format != null && !format.isEmpty()) query.addCriteria(Criteria.where("format").in(format));
        if (language != null && !language.isEmpty()) query.addCriteria(Criteria.where("language").in(language));
        if (readingStatus != null && !readingStatus.isEmpty()) query.addCriteria(Criteria.where("readingStatus").in(readingStatus));

        // Categorias
        if (categoriesInclude != null && !categoriesInclude.isEmpty()) {
            query.addCriteria(Criteria.where("categories").in(categoriesInclude));
        }

        // Authors (lista de strings com limpeza)
        if (authors != null && !authors.isEmpty()) {
            List<String> normalizedAuthors = authors.stream()
                    .filter(a -> a != null && !a.isBlank())
                    .map(String::trim)
                    .collect(Collectors.toList());

            if (!normalizedAuthors.isEmpty()) {
                query.addCriteria(Criteria.where("authors").in(normalizedAuthors));
            }
        }

        // Ordenação
        List<String> allowedSortFields = List.of("title", "rating", "publisher", "importedAt", "lastUpdatedAt", "totalPages");
        sortBy = sortBy.toLowerCase();
        if (!allowedSortFields.contains(sortBy)) sortBy = "title";

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        query.with(Sort.by(sortDirection, sortBy));

        return mongoTemplate.find(query, PersonalBook.class);
    }





    @Transactional
    public List<PersonalBook> adminBatchCreatePersonalBooks(List<AdminPersonalBookBatchRequest> batchRequests) {
        // Validate batch not empty
        if (batchRequests == null || batchRequests.isEmpty()) {
            throw new IllegalArgumentException("Batch requests cannot be empty");
        }

        // Process each request
        List<PersonalBook> booksToCreate = new ArrayList<>();
        for (AdminPersonalBookBatchRequest request : batchRequests) {
            PersonalBook book = convertToPersonalBook(request);
            booksToCreate.add(book);
        }

        // Batch save
        return personalBookRepository.saveAll(booksToCreate);
    }

    private PersonalBook convertToPersonalBook(AdminPersonalBookBatchRequest request) {
        // Convert categories to enum values
        List<BookCategory> categories = request.getCategories() != null ?
                request.getCategories().stream()
                        .map(c -> BookCategory.valueOf(c.toUpperCase()))
                        .collect(Collectors.toList()) :
                null;

        // Create using constructor or setters
        PersonalBook book = new PersonalBook();
        book.setUserId(request.getUserId());
        book.setGlobalBookId(request.getGlobalBookId());
        book.setTitle(request.getTitle());
        book.setAuthors(request.getAuthors());
        book.setPublisher(request.getPublisher());
        book.setDescription(request.getDescription());
        book.setFrontCoverUrl(request.getFrontCoverUrl());
        book.setBackCoverUrl(request.getBackCoverUrl());
        book.setSideCoverUrl(request.getSideCoverUrl());
        book.setKeywords(request.getKeywords());
        book.setRating(request.getRating());
        book.setCategories(categories);
        book.setNotes(request.getNotes());
        book.setImportedAt(request.getImportedAt() != null ? request.getImportedAt() : Instant.now());
        book.setStartedAt(request.getStartedAt());
        book.setFinishedAt(request.getFinishedAt());
        book.setReadingStatus(request.getReadingStatus());
        book.setFavorite(request.isFavorite());
        book.setTotalPages(request.getTotalPages());
        book.setCurrentPage(request.getCurrentPage());
        book.setFormat(request.getFormat());
        book.setLanguage(request.getLanguage());
        book.setShared(request.isShared());
        book.setIncludeInGlobalStats(request.isIncludeInGlobalStats());
        book.setLastUpdatedAt(Instant.now());

        return book;
    }





}
