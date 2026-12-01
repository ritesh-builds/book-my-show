package com.movieticketbooking.repository;

import com.movieticketbooking.model.City;

import java.util.List;
import java.util.Optional;

public interface CityRepository {
    List<City> findAll();
    Optional<City> findById(String cityId);
}
