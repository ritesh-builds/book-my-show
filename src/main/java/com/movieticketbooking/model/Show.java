package com.movieticketbooking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "shows")
public class Show {
    @Id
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
    @Indexed
    private Boolean isHot;
}
