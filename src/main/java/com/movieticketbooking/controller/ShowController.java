package com.movieticketbooking.controller;

import com.movieticketbooking.dto.ApiResponse;
import com.movieticketbooking.dto.LockSeatsRequest;
import com.movieticketbooking.dto.UnlockSeatsRequest;
import com.movieticketbooking.model.Seat;
import com.movieticketbooking.model.Show;
import com.movieticketbooking.service.SeatLockService;
import com.movieticketbooking.service.ShowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/shows")
@RequiredArgsConstructor
@Tag(name = "Shows", description = "Showtimes, Seat Maps & Atomic Redis Seat Locking")
public class ShowController {

    private final ShowService showService;
    private final SeatLockService seatLockService;

    @GetMapping
    @Operation(summary = "Get all shows with optional trending filter")
    public ApiResponse<List<Show>> getShows(@RequestParam(required = false) Boolean trending) {
        return ApiResponse.ok(showService.getShows(trending));
    }

    @GetMapping("/trending")
    @Operation(summary = "Get hot-tier trending shows")
    public ApiResponse<List<Show>> getTrendingShows() {
        return ApiResponse.ok(showService.getShows(true));
    }

    @GetMapping("/{showId}")
    @Operation(summary = "Get specific show details")
    public ApiResponse<Show> getShowDetails(@PathVariable String showId) {
        return ApiResponse.ok(showService.getShowById(showId));
    }

    @GetMapping("/{showId}/seats")
    @Operation(summary = "Get seat layout with live Redis lock indicators")
    public ApiResponse<List<Seat>> getSeatMap(@PathVariable String showId) {
        return ApiResponse.ok(showService.getSeatMap(showId));
    }

    @PostMapping("/{showId}/lock")
    @Operation(summary = "Atomically lock seats in Redis for 10 minutes")
    public ApiResponse<Map<String, Object>> lockSeats(
            @PathVariable String showId,
            @Valid @RequestBody LockSeatsRequest request) {
        seatLockService.lockSeats(showId, request.getSeatIds(), request.getUserId());
        return ApiResponse.ok(
                Map.of("locked", true, "seats", request.getSeatIds(), "ttlSeconds", 600),
                "Seats locked successfully for 10 minutes"
        );
    }

    @PostMapping("/{showId}/unlock")
    @Operation(summary = "Release seat locks held by the user")
    public ApiResponse<Map<String, Object>> unlockSeats(
            @PathVariable String showId,
            @Valid @RequestBody UnlockSeatsRequest request) {
        seatLockService.unlockSeats(showId, request.getSeatIds(), request.getUserId());
        return ApiResponse.ok(
                Map.of("unlocked", true, "seats", request.getSeatIds()),
                "Seats released successfully"
        );
    }
}
