package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.repository.CinemaRepository;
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
public class MongoCinemaRepository implements CinemaRepository {

    private final MongoResilienceSupport mongo;
    private final InMemoryCinemaRepository fallback;

    @Override
    public List<Cinema> findByCityId(String cityId) {
        return mongo.executeOrFallback(
                template -> template.find(Query.query(Criteria.where("cityId").is(cityId)), Cinema.class),
                () -> fallback.findByCityId(cityId)
        );
    }

    @Override
    public Optional<Cinema> findById(String cinemaId) {
        return mongo.executeOrFallback(
                template -> Optional.ofNullable(template.findById(cinemaId, Cinema.class)),
                () -> fallback.findById(cinemaId)
        );
    }

    @Override
    public int count() {
        return mongo.executeOrFallback(
                template -> (int) template.count(new Query(), Cinema.class),
                fallback::count
        );
    }
}
