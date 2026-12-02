package com.ticketbook.repo;

import com.ticketbook.model.Theatre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    @Query("select distinct t.city from Theatre t order by t.city")
    List<String> cities();
}
