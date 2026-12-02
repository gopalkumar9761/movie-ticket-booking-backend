package com.ticketbook.service;

import com.ticketbook.model.BookingStatus;
import com.ticketbook.repo.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

/** Releases seats of bookings that were not paid within the lock window. */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpiryJob {
    private final BookingRepository bookings;
    private final BookingService bookingService;

    @Scheduled(fixedDelay = 30_000)
    public void releaseExpired() {
        for (Long id : bookings.staleIds(BookingStatus.PENDING, LocalDateTime.now())) {
            try {
                bookingService.expireOne(id);
                log.info("Expired unpaid booking {}", id);
            } catch (Exception e) {
                log.warn("Could not expire booking {}: {}", id, e.getMessage());
            }
        }
    }
}
