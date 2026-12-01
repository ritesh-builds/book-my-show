package com.movieticketbooking.repository;

import com.movieticketbooking.model.Cinema;

import java.util.List;
import java.util.Optional;

public interface CinemaRepository {
    List<Cinema> findByCityId(String cityId);
    Optional<Cinema> findById(String cinemaId);
    int count();
}
