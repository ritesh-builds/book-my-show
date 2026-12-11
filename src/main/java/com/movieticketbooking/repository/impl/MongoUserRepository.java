package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.User;
import com.movieticketbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Primary
@Repository
@RequiredArgsConstructor
public class MongoUserRepository implements UserRepository {

    private final MongoResilienceSupport mongo;
    private final InMemoryUserRepository fallback;

    @Override
    public Optional<User> findByEmail(String email) {
        if (email == null) {
            return Optional.empty();
        }
        String normalized = email.toLowerCase().trim();
        return mongo.executeOrFallback(
                template -> Optional.ofNullable(
                        template.findOne(Query.query(Criteria.where("email").is(normalized)), User.class)
                ),
                () -> fallback.findByEmail(normalized)
        );
    }

    @Override
    public Optional<User> findById(String id) {
        return mongo.executeOrFallback(
                template -> Optional.ofNullable(template.findById(id, User.class)),
                () -> fallback.findById(id)
        );
    }

    @Override
    public User save(User user) {
        fallback.save(user);
        return mongo.executeOrFallback(
                template -> template.save(user),
                () -> user
        );
    }
}
