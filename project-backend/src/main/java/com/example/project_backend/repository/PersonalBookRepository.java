package com.example.project_backend.repository;

import com.example.project_backend.model.PersonalBook;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PersonalBookRepository extends MongoRepository<PersonalBook, String> {
    List<PersonalBook> findByUserId(String userId, Sort sort);
    void deleteByGlobalBookId(String globalBookId);
    long countByUserIdAndGlobalBookId(String userId, String globalBookId);
    boolean existsByUserIdAndGlobalBookIdAndIncludeInGlobalStatsTrue(String userId, String globalBookId);
    List<PersonalBook> findAllByUserId(String userId);
    List<PersonalBook> findByGlobalBookId(String globalBookId);
    List<PersonalBook> findByUserId(String userId);

}
