package com.ticketbook.repo;

import com.ticketbook.model.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    @Query("select m from Movie m where lower(m.title) like lower(concat('%', :q, '%')) and (:genre = '' or m.genre = :genre)")
    Page<Movie> search(@Param("q") String q, @Param("genre") String genre, Pageable pageable);
}
