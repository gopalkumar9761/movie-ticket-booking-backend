package com.ticketbook.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public class Dtos {
    public record RegisterReq(@NotBlank String name, @NotBlank @Email String email, @NotBlank @Size(min = 6) String password) {}
    public record LoginReq(@NotBlank String email, @NotBlank String password) {}
    public record AuthRes(String token, String name, String email, String role) {}

    public record MovieReq(@NotBlank String title, String genre, String language, @Min(1) int durationMin, String description) {}
    public record TheatreReq(@NotBlank String name, @NotBlank String city) {}
    public record ShowReq(@NotNull Long movieId, @NotNull Long theatreId, @NotBlank String screenName,
                          @NotNull LocalDateTime startTime, @Min(1) @Max(26) int rows,
                          @Min(1) @Max(30) int cols, @Min(1) int price) {}

    public record ShowDto(Long id, Long movieId, String movieTitle, Long theatreId, String theatreName,
                          String city, String screenName, LocalDateTime startTime, int basePrice) {}
    public record SeatDto(Long id, String label, String category, int price, String status) {}

    public record LockReq(@NotNull Long showId, @NotEmpty List<Long> seatIds) {}
    public record BookingDto(Long id, String bookingRef, String status, String movieTitle, String theatreName,
                             String city, LocalDateTime showTime, List<String> seats, int totalAmount,
                             long secondsLeft, LocalDateTime createdAt) {}
}
