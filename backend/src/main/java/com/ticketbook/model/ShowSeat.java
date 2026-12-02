package com.ticketbook.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "show_seats", indexes = {
        @Index(name = "idx_seat_show", columnList = "show_id"),
        @Index(name = "idx_seat_booking", columnList = "bookingId")})
@Getter @Setter @NoArgsConstructor
public class ShowSeat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id")
    private Show show;
    private String label;      // A1, A2, B5 ...
    private String category;   // SILVER / GOLD / PREMIUM
    private int price;
    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;
    private Long lockedBy;
    private LocalDateTime lockedUntil;
    private Long bookingId;
    @Version
    private Long version;      // optimistic locking (second safety net)
}
