package com.movieticketbooking.service;

import java.util.List;
import java.util.Map;

public interface SeatLockService {
    void lockSeats(String showId, List<String> seatIds, String userId);
    void unlockSeats(String showId, List<String> seatIds, String userId);
    Map<String, String> getSeatLockStatus(String showId, List<String> seatIds);
}
