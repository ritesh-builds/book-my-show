package com.movieticketbooking.service;

import com.movieticketbooking.dto.SeatMapResponse;
import com.movieticketbooking.model.Show;

import java.util.List;

public interface ShowService {
    List<Show> getShows(Boolean trending);
    Show getShowById(String showId);
    SeatMapResponse getSeatMap(String showId);
}
