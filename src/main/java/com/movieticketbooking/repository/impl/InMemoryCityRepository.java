package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.City;
import com.movieticketbooking.repository.CityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class InMemoryCityRepository implements CityRepository {

    private final InMemorySeedStore store;

    @Override
    public List<City> findAll() {
        return Collections.unmodifiableList(store.getCities());
    }

    @Override
    public Optional<City> findById(String cityId) {
        return store.getCities().stream()
                .filter(city -> city.getId().equals(cityId))
                .findFirst();
    }
}
