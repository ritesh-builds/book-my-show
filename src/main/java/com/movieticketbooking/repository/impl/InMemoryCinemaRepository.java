package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.repository.CinemaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class InMemoryCinemaRepository implements CinemaRepository {

    private final InMemorySeedStore store;

    @Override
    public List<Cinema> findByCityId(String cityId) {
        return store.getCinemas().stream()
                .filter(cinema -> cinema.getCityId().equals(cityId))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Cinema> findById(String cinemaId) {
        return store.getCinemas().stream()
                .filter(cinema -> cinema.getId().equals(cinemaId))
                .findFirst();
    }

    @Override
    public int count() {
        return store.getCinemas().size();
    }
}
