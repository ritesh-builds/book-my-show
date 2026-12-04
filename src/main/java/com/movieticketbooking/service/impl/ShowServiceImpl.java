package com.movieticketbooking.service.impl;

import com.movieticketbooking.dto.SeatMapResponse;
import com.movieticketbooking.exception.ResourceNotFoundException;
import com.movieticketbooking.model.Seat;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.repository.BookingRepository;
import com.movieticketbooking.repository.ShowRepository;
import com.movieticketbooking.service.SeatLockService;
import com.movieticketbooking.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowServiceImpl implements ShowService {

    private static final String[] ROWS = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};
    private static final int SEATS_PER_ROW = 10;

    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;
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
    public SeatMapResponse getSeatMap(String showId) {
        Show show = getShowById(showId);
        int basePrice = show.getPrice() != null ? show.getPrice() : 250;

        Set<String> bookedSeats = bookingRepository.getBookedSeats(showId);
        List<Seat> seats = new ArrayList<>(ROWS.length * SEATS_PER_ROW);
        List<String> allSeatNumbers = new ArrayList<>(ROWS.length * SEATS_PER_ROW);

        for (String row : ROWS) {
            String category = resolveCategory(row);
            int price = resolvePrice(row, basePrice);

            for (int num = 1; num <= SEATS_PER_ROW; num++) {
                String seatNumber = row + num;
                allSeatNumbers.add(seatNumber);
                seats.add(Seat.builder()
                        .seatNumber(seatNumber)
                        .row(row)
                        .number(num)
                        .category(category)
                        .price(price)
                        .status("AVAILABLE")
                        .build());
            }
        }

        Map<String, String> locks = seatLockService.getSeatLockStatus(showId, allSeatNumbers);
        String defaultLockUntil = Instant.now().plusSeconds(600).toString();

        int availableCount = 0;
        int lockedCount = 0;
        int bookedCount = 0;

        for (Seat seat : seats) {
            if (bookedSeats.contains(seat.getSeatNumber())) {
                seat.setStatus("BOOKED");
                bookedCount++;
            } else if (locks.containsKey(seat.getSeatNumber())) {
                seat.setStatus("LOCKED");
                seat.setLockedBy(locks.get(seat.getSeatNumber()));
                seat.setLockedUntil(defaultLockUntil);
                lockedCount++;
            } else {
                availableCount++;
            }
        }

        return SeatMapResponse.builder()
                .showId(showId)
                .totalSeats(seats.size())
                .availableSeats(availableCount)
                .lockedSeats(lockedCount)
                .bookedSeats(bookedCount)
                .seats(seats)
                .build();
    }

    /**
     * Resolves seat tier pricing from seat identifier (e.g. "H4", "E2", "B6") and base show price.
     */
    public static int resolveSeatPrice(String seatNumber, int basePrice) {
        if (seatNumber == null || seatNumber.isEmpty()) {
            return basePrice;
        }
        String row = seatNumber.substring(0, 1).toUpperCase();
        return resolvePrice(row, basePrice);
    }

    private String resolveCategory(String row) {
        if (row.equals("H") || row.equals("I") || row.equals("J")) {
            return "VIP";
        }
        if (row.equals("D") || row.equals("E") || row.equals("F") || row.equals("G")) {
            return "EXECUTIVE";
        }
        return "NORMAL";
    }

    private static int resolvePrice(String row, int basePrice) {
        if (row.equals("H") || row.equals("I") || row.equals("J")) {
            return Math.round(basePrice * 1.6f);
        }
        if (row.equals("D") || row.equals("E") || row.equals("F") || row.equals("G")) {
            return Math.round(basePrice * 1.25f);
        }
        return basePrice;
    }
}
