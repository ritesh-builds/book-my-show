package com.movieticketbooking.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cinema {
    private String id;
    private String name;
    private String cityId;
    private String address;
    private Integer totalScreens;
}
