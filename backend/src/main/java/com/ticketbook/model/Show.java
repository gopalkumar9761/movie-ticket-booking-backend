package com.ticketbook.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "shows")
@Getter @Setter @NoArgsConstructor
public class Show {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private Movie movie;
    @ManyToOne(optional = false)
    private Theatre theatre;
    private String screenName;
    private LocalDateTime startTime;
    private int basePrice;
}
