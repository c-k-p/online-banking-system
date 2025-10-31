package com.bank.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.bank.entity.User;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByAccountNumber(Long accountNumber);
}
