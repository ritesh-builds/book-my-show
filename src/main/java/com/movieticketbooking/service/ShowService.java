package com.movieticketbooking.service;

import com.movieticketbooking.model.Seat;
import com.movieticketbooking.model.Show;

import java.util.List;

public interface ShowService {
    List<Show> getShows(Boolean trending);
    Show getShowById(String showId);
    List<Seat> getSeatMap(String showId);
}
