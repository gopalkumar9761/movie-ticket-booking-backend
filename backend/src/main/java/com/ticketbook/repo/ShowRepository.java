package com.ticketbook.repo;

import com.ticketbook.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    @Query("select s from Show s where s.movie.id = :movieId and s.startTime > :now and (:city = '' or s.theatre.city = :city) order by s.startTime")
    List<Show> upcoming(@Param("movieId") Long movieId, @Param("city") String city, @Param("now") LocalDateTime now);
}
