package com.ticketbook.repo;

import com.ticketbook.model.Booking;
import com.ticketbook.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("select b.id from Booking b where b.status = :status and b.expiresAt < :now")
    List<Long> staleIds(@Param("status") BookingStatus status, @Param("now") LocalDateTime now);
}
