package com.example.project_backend.repository;

import com.example.project_backend.model.SuggestedBook;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SuggestedBookRepository extends MongoRepository<SuggestedBook, String> {
    List<SuggestedBook> findByStatus(String status);
    List<SuggestedBook> findBySubmittedBy(String submittedBy);
    List<SuggestedBook> findByStatus(String status, Sort sort);
    // Remove findAll(Sort sort) here, it's inherited
}
