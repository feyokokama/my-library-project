package com.example.project_backend.service;

import com.example.project_backend.dto.GlobalBookUpdateRequest;
import com.example.project_backend.model.GlobalBook;
import com.example.project_backend.model.PersonalBook;
import com.example.project_backend.repository.GlobalBookRepository;
import com.example.project_backend.repository.PersonalBookRepository;
import com.example.project_backend.util.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.mongodb.core.query.Query;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.example.project_backend.model.enums.BookReadingStatus.TO_READ;

@Service
public class GlobalBookService {

    private final GlobalBookRepository globalBookRepository;
    private final PersonalBookRepository personalBookRepository;
    private final PersonalBookService personalBookService;
    private final MongoTemplate mongoTemplate; // ← add this

    @Autowired
    public GlobalBookService(PersonalBookService personalBookService,
                             GlobalBookRepository globalBookRepository,
                             PersonalBookRepository personalBookRepository,
                             MongoTemplate mongoTemplate) { // ← add this
        this.globalBookRepository = globalBookRepository;
        this.personalBookRepository = personalBookRepository;
        this.personalBookService = personalBookService;
        this.mongoTemplate = mongoTemplate; // ← assign it
    }


    // ====================
    // ADD / CREATE
    // ====================
    public GlobalBook addGlobalBook(String id) {
        String email = AuthUtils.getLoggedUserEmail();

        GlobalBook book = globalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Global book not found"));

        long existingCount = personalBookRepository.countByUserIdAndGlobalBookId(email, book.getId());
        if (existingCount >= 5) {
            throw new RuntimeException("You can only have up to 5 personal books for this global book.");
        }

        boolean alreadyIncluded = personalBookRepository.existsByUserIdAndGlobalBookIdAndIncludeInGlobalStatsTrue(email, book.getId());

        PersonalBook personalBook = new PersonalBook();
        personalBook.setGlobalBookId(book.getId());
        personalBook.setUserId(email);
        personalBook.setTitle(book.getTitle());
        personalBook.setAuthors(book.getAuthors());
        personalBook.setDescription(book.getDescription());
        personalBook.setKeywords(book.getKeywords());

        // Set default values
        personalBook.setImportedAt(Instant.now());
        personalBook.setLastUpdatedAt(Instant.now());
        personalBook.setFrontCoverUrl(null);
        personalBook.setBackCoverUrl(null);
        personalBook.setSideCoverUrl(null);
        personalBook.setPublisher(null);
        personalBook.setCategories(null);

        personalBook.setNotes("This is where you put your review");
        personalBook.setRightToLeft(false);
        personalBook.setStartedAt(null);
        personalBook.setFinishedAt(null);
        personalBook.setRating(null);
        personalBook.setReadingStatus(TO_READ);
        personalBook.setFavorite(false);
        personalBook.setTotalPages(1);
        personalBook.setCurrentPage(0);
        personalBook.setFormat(null);
        personalBook.setLanguage(null);
        personalBook.setShared(true);

        personalBook.setIncludeInGlobalStats(!alreadyIncluded);

        // Set default page color
        personalBook.setPageColor("#f3e9cf");

        personalBookRepository.save(personalBook);
        return book;
    }




    // ====================
    // EDIT / UPDATE
    // ====================
    public GlobalBook editGlobalBook(String id, GlobalBookUpdateRequest dto) {
        GlobalBook existing = globalBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Global book not found"));

        existing.setTitle(dto.getTitle());
        existing.setAuthors(dto.getAuthors());
        existing.setDescription(dto.getDescription());
        existing.setCoverUrl(dto.getCoverUrl());
        existing.setKeywords(dto.getKeywords() != null ? dto.getKeywords() : List.of());

        // Set approvedBy to currently logged-in admin
        String approvedBy = AuthUtils.getLoggedUserEmail();
        existing.setApprovedBy(approvedBy);

        return globalBookRepository.save(existing);
    }


    // ====================
    // DELETE / REMOVE
    // ====================
    @Transactional
    public void removeGlobalBook(String id) {
        if (!globalBookRepository.existsById(id)) {
            throw new RuntimeException("Global book not found");
        }

        // 1. Find all personal books linked to this global book
        List<PersonalBook> personalBooks = personalBookRepository.findByGlobalBookId(id);

        // 2. Delete each personal book (with Cloudinary cleanup)
        for (PersonalBook pb : personalBooks) {
            personalBookService.deletePersonalBook(pb.getId());
        }

        // 3. Delete the global book
        globalBookRepository.deleteById(id);
    }


    // ====================
    // BATCH OPERATIONS
    // ====================
    public List<GlobalBook> addGlobalBooksBatch(List<GlobalBookUpdateRequest> requests) {
        List<GlobalBook> books = requests.stream().map(dto -> {
            GlobalBook book = new GlobalBook();
            book.setTitle(dto.getTitle());
            book.setAuthors(dto.getAuthors());
            book.setDescription(dto.getDescription());
            book.setCoverUrl(dto.getCoverUrl());
            book.setKeywords(dto.getKeywords());

            book.setSubmittedAt(Instant.now());
            book.setSubmittedBy(AuthUtils.getLoggedUserEmail());
            // approvedBy left null initially
            return book;
        }).toList();

        return globalBookRepository.saveAll(books);
    }



    // ====================
    // FILTER & SORT
    // ====================
    public List<GlobalBook> getGlobalBooksFilteredAndSorted(
            String sortBy,
            String direction,
            List<String> authors,
            List<String> keywords,
            List<String> submittedBy,
            List<String> approvedBy
    ) {
        Query query = new Query();

        if (authors != null && !authors.isEmpty()) {
            List<String> normalizedAuthors = authors.stream()
                    .filter(a -> a != null && !a.isBlank())
                    .map(String::trim)
                    .collect(Collectors.toList());
            query.addCriteria(Criteria.where("authors").in(normalizedAuthors));
        }

        if (keywords != null && !keywords.isEmpty()) {
            query.addCriteria(Criteria.where("keywords").in(keywords));
        }

        if (submittedBy != null && !submittedBy.isEmpty()) {
            query.addCriteria(Criteria.where("submittedBy").in(submittedBy));
        }

        if (approvedBy != null && !approvedBy.isEmpty()) {
            query.addCriteria(Criteria.where("approvedBy").in(approvedBy));
        }

        // Sorting
        List<String> allowedSortFields = List.of("title", "submittedAt", "approvedBy");
        sortBy = sortBy.toLowerCase();
        if (!allowedSortFields.contains(sortBy)) sortBy = "title";

        Sort.Direction sortDirection = direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
        query.with(Sort.by(sortDirection, sortBy));

        return mongoTemplate.find(query, GlobalBook.class);
    }

    public List<String> getAllAuthors() {
        return globalBookRepository.findAll().stream()
                .flatMap(book -> book.getAuthors() != null ? book.getAuthors().stream() : Stream.empty())
                .filter(Objects::nonNull)
                .map(String::trim)
                .distinct()
                .sorted(String::compareToIgnoreCase)
                .collect(Collectors.toList());
    }


    // ====================
    // HELPER METHODS
    // ====================
    private String getFirstAuthor(GlobalBook book) {
        List<String> authors = book.getAuthors();
        return (authors != null && !authors.isEmpty()) ? authors.get(0) : "";
    }
}
