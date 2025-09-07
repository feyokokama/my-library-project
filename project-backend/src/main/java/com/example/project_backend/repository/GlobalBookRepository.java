package com.example.project_backend.repository;

import com.example.project_backend.model.GlobalBook;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface GlobalBookRepository extends MongoRepository<GlobalBook, String> {
    List<GlobalBook> findAll(Sort sort);
    List<GlobalBook> findBySubmittedBy(String submittedBy);
    List<GlobalBook> findByAuthorsIn(List<String> authors);


}

