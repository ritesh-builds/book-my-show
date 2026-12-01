package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class InMemoryUserRepository implements UserRepository {

    private final InMemorySeedStore store;

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(store.getUsersByEmail().get(email.toLowerCase().trim()));
    }

    @Override
    public Optional<User> findById(String id) {
        return store.getUsersByEmail().values().stream()
                .filter(user -> user.getId().equals(id))
                .findFirst();
    }

    @Override
    public User save(User user) {
        store.getUsersByEmail().put(user.getEmail().toLowerCase().trim(), user);
        return user;
    }
}
