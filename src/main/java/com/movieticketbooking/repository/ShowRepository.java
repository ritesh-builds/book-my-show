package com.movieticketbooking.repository;

import com.movieticketbooking.model.Show;

import java.util.List;
import java.util.Optional;

public interface ShowRepository {
    List<Show> findAll();
    List<Show> findTrending();
    Optional<Show> findById(String showId);
}
