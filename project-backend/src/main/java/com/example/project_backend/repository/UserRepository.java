package com.example.project_backend.repository;

import com.example.project_backend.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByNickname(String nickname);
    Optional<User> findByIdIgnoreCase(String id);       // substitui findByEmailIgnoreCase
    Optional<User> findByNicknameIgnoreCase(String nickname);
}
