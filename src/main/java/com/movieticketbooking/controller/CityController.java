package com.movieticketbooking.controller;

import com.movieticketbooking.dto.ApiResponse;
import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.model.City;
import com.movieticketbooking.service.CityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
@Tag(name = "Cities", description = "Indian City Discovery & Multiplex Listings")
public class CityController {

    private final CityService cityService;

    @GetMapping
    @Operation(summary = "Get all Indian cities")
    public ApiResponse<List<City>> getCities() {
        return ApiResponse.ok(cityService.getAllCities());
    }

    @GetMapping("/{cityId}/cinemas")
    @Operation(summary = "Get all cinema multiplexes for a selected city")
    public ApiResponse<List<Cinema>> getCinemasByCity(@PathVariable String cityId) {
        return ApiResponse.ok(cityService.getCinemasByCity(cityId));
    }
}
