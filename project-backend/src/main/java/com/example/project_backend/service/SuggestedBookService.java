package com.example.project_backend.service;

import com.example.project_backend.dto.SuggestedBookRequest;
import com.example.project_backend.model.GlobalBook;
import com.example.project_backend.model.SuggestedBook;
import com.example.project_backend.model.enums.BookSuggestionStatus;
import com.example.project_backend.repository.GlobalBookRepository;
import com.example.project_backend.repository.SuggestedBookRepository;
import com.example.project_backend.util.AuthUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class SuggestedBookService {

    private final SuggestedBookRepository suggestedBookRepository;
    private final GlobalBookRepository globalBookRepository;
    private final MongoTemplate mongoTemplate;

    @Autowired
    public SuggestedBookService(SuggestedBookRepository suggestedBookRepository,
                                GlobalBookRepository globalBookRepository,
                                MongoTemplate mongoTemplate) {
        this.suggestedBookRepository = suggestedBookRepository;
        this.globalBookRepository = globalBookRepository;
        this.mongoTemplate = mongoTemplate;
    }

    // ====================
    // CREATE / SUBMIT SUGGESTIONS
    // ====================
    public SuggestedBook suggestBookFromDto(SuggestedBookRequest dto, String userEmail) {
        SuggestedBook book = new SuggestedBook();
        book.setTitle(dto.getTitle());
        book.setAuthors(dto.getAuthors());
        book.setDescription(dto.getDescription());
        book.setKeywords(dto.getKeywords());
        book.setSubmittedBy(userEmail);
        book.setSubmittedAt(Instant.now());
        book.setStatus(BookSuggestionStatus.PENDING);  // ✅ enum

        return suggestedBookRepository.save(book);
    }

    // ====================
    // APPROVE / REJECT SUGGESTIONS
    // ====================
    public SuggestedBook approveSuggestion(String id) {
        String approverEmail = AuthUtils.getLoggedUserEmail();
        SuggestedBook book = findById(id);

        if (!BookSuggestionStatus.PENDING.equals(book.getStatus())) {
            throw new IllegalStateException("Only PENDING suggestions can be approved");
        }

        book.setStatus(BookSuggestionStatus.APPROVED);
        book.setRejectionReason(null);

        // Create global book if not exists
        globalBookRepository.findById(id).orElseGet(() -> {
            GlobalBook globalBook = new GlobalBook();
            globalBook.setId(book.getId());
            globalBook.setTitle(book.getTitle());
            globalBook.setAuthors(book.getAuthors());
            globalBook.setDescription(book.getDescription());
            globalBook.setKeywords(book.getKeywords());
            globalBook.setSubmittedBy(book.getSubmittedBy());
            globalBook.setApprovedBy(approverEmail);
            globalBook.setSubmittedAt(book.getSubmittedAt());
            globalBook.setCoverUrl(null);
            return globalBookRepository.save(globalBook);
        });

        return suggestedBookRepository.save(book);
    }

    public SuggestedBook rejectSuggestion(String id, String reason) {
        SuggestedBook book = findById(id);

        if (!BookSuggestionStatus.PENDING.equals(book.getStatus())) {
            throw new IllegalStateException("Only PENDING suggestions can be rejected");
        }

        book.setStatus(BookSuggestionStatus.REJECTED);
        book.setRejectionReason(reason);
        return suggestedBookRepository.save(book);
    }

    // ====================
    // READ / QUERY SUGGESTIONS
    // ====================
    public SuggestedBook findById(String id) {
        return suggestedBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));
    }

    public List<SuggestedBook> getSuggestionsByUserId(String userEmail) {
        return suggestedBookRepository.findBySubmittedBy(userEmail);
    }

    public List<SuggestedBook> getSuggestionsFilteredAndSorted(
            String submittedBy,
            List<String> authors,
            List<String> keywords,
            BookSuggestionStatus status,
            String sortBy,
            String direction
    ) {
        Query query = new Query();

        // Filter by submittedBy (optional)
        if (submittedBy != null && !submittedBy.isBlank()) {
            query.addCriteria(Criteria.where("submittedBy").is(submittedBy));
        }

        // Filter authors
        if (authors != null && !authors.isEmpty()) {
            query.addCriteria(Criteria.where("authors").in(authors));
        }

        // Filter keywords
        if (keywords != null && !keywords.isEmpty()) {
            query.addCriteria(Criteria.where("keywords").in(keywords));
        }

        // Filter by status
        if (status != null) {
            query.addCriteria(Criteria.where("status").is(status.name())); // ✅ use enum name
        }

        // Sorting
        Sort sort = Sort.by(
                direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC,
                sortBy
        );
        query.with(sort);

        return mongoTemplate.find(query, SuggestedBook.class);
    }

    // ====================
    // UPDATE SUGGESTIONS
    // ====================
    public SuggestedBook updateSuggestion(String id, SuggestedBookRequest dto) {
        SuggestedBook existing = suggestedBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));

        existing.setTitle(dto.getTitle());
        existing.setAuthors(dto.getAuthors());
        existing.setDescription(dto.getDescription());
        existing.setKeywords(dto.getKeywords());

        return suggestedBookRepository.save(existing);
    }


    // ====================
    // DELETE SUGGESTIONS
    // ====================
    public void deleteSuggestion(String id) {
        SuggestedBook book = suggestedBookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Suggestion not found"));
        suggestedBookRepository.delete(book);
    }



    // ====================
    // BATCH OPERATIONS
    // ====================
    public List<SuggestedBook> saveAll(List<SuggestedBook> suggestions) {
        return suggestedBookRepository.saveAll(suggestions);
    }


    public SuggestedBook getById(String id) {
        return suggestedBookRepository.findById(id).orElse(null);
    }



}


