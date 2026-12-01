package com.movieticketbooking.service.impl;

import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.model.City;
import com.movieticketbooking.repository.CinemaRepository;
import com.movieticketbooking.repository.CityRepository;
import com.movieticketbooking.service.CityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final CinemaRepository cinemaRepository;

    @Override
    public List<City> getAllCities() {
        return cityRepository.findAll();
    }

    @Override
    public List<Cinema> getCinemasByCity(String cityId) {
        return cinemaRepository.findByCityId(cityId);
    }
}
