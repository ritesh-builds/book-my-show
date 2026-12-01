package com.movieticketbooking.service.impl;

import com.movieticketbooking.exception.ResourceNotFoundException;
import com.movieticketbooking.model.Seat;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.repository.ShowRepository;
import com.movieticketbooking.service.SeatLockService;
import com.movieticketbooking.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowServiceImpl implements ShowService {

    private final ShowRepository showRepository;
    private final SeatLockService seatLockService;

    @Override
    public List<Show> getShows(Boolean trending) {
        if (Boolean.TRUE.equals(trending)) {
            return showRepository.findTrending();
        }
        return showRepository.findAll();
    }

    @Override
    public Show getShowById(String showId) {
        return showRepository.findById(showId)
                .orElseThrow(() -> new ResourceNotFoundException("Show not found: " + showId));
    }

    @Override
    public List<Seat> getSeatMap(String showId) {
        Show show = getShowById(showId);
        int basePrice = show.getPrice() != null ? show.getPrice() : 250;

        List<Seat> seats = new ArrayList<>();
        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};

        for (String row : rows) {
            String tier;
            int price;
            if (row.equals("A") || row.equals("B")) {
                tier = "RECLINER";
                price = (int) (basePrice * 1.5);
            } else if (row.equals("C") || row.equals("D") || row.equals("E") || row.equals("F")) {
                tier = "PRIME";
                price = (int) (basePrice * 1.2);
            } else {
                tier = "CLASSIC";
                price = basePrice;
            }

            for (int num = 1; num <= 18; num++) {
                seats.add(Seat.builder()
                        .id(row + num)
                        .row(row)
                        .number(num)
                        .tier(tier)
                        .price(price)
                        .status("AVAILABLE")
                        .build());
            }
        }

        List<String> allSeatIds = seats.stream().map(Seat::getId).collect(Collectors.toList());
        Map<String, String> locks = seatLockService.getSeatLockStatus(showId, allSeatIds);

        for (Seat seat : seats) {
            if (locks.containsKey(seat.getId())) {
                seat.setStatus("LOCKED");
                seat.setLockedBy(locks.get(seat.getId()));
            }
        }

        return seats;
    }
}
