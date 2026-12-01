package com.movieticketbooking.repository.impl;

import com.movieticketbooking.model.Booking;
import com.movieticketbooking.model.Cinema;
import com.movieticketbooking.model.City;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.model.User;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Thread-safe in-memory store populated by DatabaseSeedBootstrap at startup.
 */
@Getter
@Component
public class InMemorySeedStore {

    private final List<City> cities = new CopyOnWriteArrayList<>();
    private final List<Cinema> cinemas = new CopyOnWriteArrayList<>();
    private final List<Show> shows = new CopyOnWriteArrayList<>();
    private final Map<String, User> usersByEmail = new ConcurrentHashMap<>();
    private final Map<String, Booking> bookingsById = new ConcurrentHashMap<>();
    private final Map<String, Set<String>> bookedSeatsByShow = new ConcurrentHashMap<>();
}
