package com.ticketbook.repo;

import com.ticketbook.model.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowIdOrderById(Long showId);

    // SELECT ... FOR UPDATE, always ordered by id => no deadlocks between concurrent bookings
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShowSeat s where s.id in :ids and s.show.id = :showId order by s.id")
    List<ShowSeat> lockSeats(@Param("ids") List<Long> ids, @Param("showId") Long showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ShowSeat s where s.bookingId = :bookingId order by s.id")
    List<ShowSeat> lockByBookingId(@Param("bookingId") Long bookingId);
}
