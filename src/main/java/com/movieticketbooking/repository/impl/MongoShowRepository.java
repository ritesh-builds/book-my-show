package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Show;
import com.movieticketbooking.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Primary
@Repository
@RequiredArgsConstructor
public class MongoShowRepository implements ShowRepository {

    private final MongoResilienceSupport mongo;
    private final InMemoryShowRepository fallback;

    @Override
    public List<Show> findAll() {
        return mongo.executeOrFallback(
                template -> {
                    List<Show> rows = template.findAll(Show.class);
                    return rows.isEmpty() ? fallback.findAll() : rows;
                },
                fallback::findAll
        );
    }

    @Override
    public List<Show> findTrending() {
        return mongo.executeOrFallback(
                template -> {
                    List<Show> rows = template.find(Query.query(Criteria.where("isHot").is(true)), Show.class);
                    return rows.isEmpty() ? fallback.findTrending() : rows;
                },
                fallback::findTrending
        );
    }

    @Override
    public Optional<Show> findById(String showId) {
        return mongo.executeOrFallback(
                template -> Optional.ofNullable(template.findById(showId, Show.class)),
                () -> fallback.findById(showId)
        );
    }
}
