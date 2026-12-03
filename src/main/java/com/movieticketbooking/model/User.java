package com.movieticketbooking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name;
    private String email;
    @JsonIgnore
    private String passwordHash;
    private String phone;
    private String role; // CUSTOMER, ADMIN
    private LocalDateTime createdAt;
}
