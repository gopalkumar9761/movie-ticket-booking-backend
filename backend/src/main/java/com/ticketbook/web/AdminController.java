package com.ticketbook.web;

import com.ticketbook.dto.Dtos.*;
import com.ticketbook.model.Movie;
import com.ticketbook.model.Theatre;
import com.ticketbook.repo.MovieRepository;
import com.ticketbook.repo.TheatreRepository;
import com.ticketbook.service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final MovieRepository movies;
    private final TheatreRepository theatres;
    private final ShowService shows;

    @PostMapping("/movies")
    public Movie addMovie(@Valid @RequestBody MovieReq r) {
        Movie m = new Movie();
        m.setTitle(r.title());
        m.setGenre(r.genre());
        m.setLanguage(r.language());
        m.setDurationMin(r.durationMin());
        m.setDescription(r.description());
        return movies.save(m);
    }

    @PostMapping("/theatres")
    public Theatre addTheatre(@Valid @RequestBody TheatreReq r) {
        Theatre t = new Theatre();
        t.setName(r.name());
        t.setCity(r.city());
        return theatres.save(t);
    }

    @PostMapping("/shows")
    public ShowDto addShow(@Valid @RequestBody ShowReq r) { return shows.create(r); }
}
