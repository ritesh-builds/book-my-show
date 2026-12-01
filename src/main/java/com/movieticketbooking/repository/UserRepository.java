package com.movieticketbooking.repository;

import com.movieticketbooking.model.User;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findByEmail(String email);
    Optional<User> findById(String id);
    User save(User user);
}
