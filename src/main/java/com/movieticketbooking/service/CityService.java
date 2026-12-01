package com.movieticketbooking.service;

import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.model.City;

import java.util.List;

public interface CityService {
    List<City> getAllCities();
    List<Cinema> getCinemasByCity(String cityId);
}
