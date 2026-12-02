package com.ticketbook.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter @Setter @NoArgsConstructor
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String bookingRef;
    private Long userId;
    @ManyToOne(optional = false)
    private Show show;
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    private int totalAmount;
    private String seatLabels;          // "A1,A2"
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
