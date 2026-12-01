package com.movieticketbooking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Show {
    private String id;
    private String movie;
    private String cinemaId;
    private Integer screenNo;
    private String startTime;
    private String endTime;
    private String date;
    private String language;
    private String format;
    private Integer price;
    private Integer availableSeats;
    private Integer totalSeats;
    private Boolean isActive;
    private Boolean isHot;
}
