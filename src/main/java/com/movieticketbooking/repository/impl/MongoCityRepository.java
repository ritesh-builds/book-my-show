package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.City;
import com.movieticketbooking.repository.CityRepository;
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
public class MongoCityRepository implements CityRepository {

    private final MongoResilienceSupport mongo;
    private final InMemoryCityRepository fallback;

    @Override
    public List<City> findAll() {
        return mongo.executeOrFallback(
                template -> {
                    List<City> rows = template.findAll(City.class);
                    return rows.isEmpty() ? fallback.findAll() : rows;
                },
                fallback::findAll
        );
    }

    @Override
    public Optional<City> findById(String cityId) {
        return mongo.executeOrFallback(
                template -> Optional.ofNullable(
                        template.findOne(Query.query(Criteria.where("_id").is(cityId)), City.class)
                ),
                () -> fallback.findById(cityId)
        );
    }
}
