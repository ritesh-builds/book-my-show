package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Show;
import com.movieticketbooking.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class InMemoryShowRepository implements ShowRepository {

    private final InMemorySeedStore store;

    @Override
    public List<Show> findAll() {
        return Collections.unmodifiableList(store.getShows());
    }

    @Override
    public List<Show> findTrending() {
        return store.getShows().stream()
                .filter(show -> Boolean.TRUE.equals(show.getIsHot()))
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Show> findById(String showId) {
        return store.getShows().stream()
                .filter(show -> show.getId().equals(showId))
                .findFirst();
    }
}
