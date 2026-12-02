package com.ticketbook.web;

import com.ticketbook.dto.Dtos.*;
import com.ticketbook.exception.ApiException;
import com.ticketbook.model.Movie;
import com.ticketbook.model.Theatre;
import com.ticketbook.repo.MovieRepository;
import com.ticketbook.repo.TheatreRepository;
import com.ticketbook.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Public (no login) read-only endpoints: browse movies, theatres, shows and seat maps. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {
    private final MovieRepository movies;
    private final TheatreRepository theatres;
    private final ShowService shows;

    @GetMapping("/movies")
    public Page<Movie> movies(@RequestParam(defaultValue = "") String q,
                              @RequestParam(defaultValue = "") String genre,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "8") int size) {
        return movies.search(q.trim(), genre.trim(), PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("id")));
    }

    @GetMapping("/movies/{id}")
    public Movie movie(@PathVariable Long id) {
        return movies.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Movie not found"));
    }

    @GetMapping("/movies/{id}/shows")
    public List<ShowDto> movieShows(@PathVariable Long id, @RequestParam(defaultValue = "") String city) {
        return shows.upcomingForMovie(id, city);
    }

    @GetMapping("/shows/{id}")
    public ShowDto show(@PathVariable Long id) { return shows.get(id); }

    @GetMapping("/shows/{id}/seats")
    public List<SeatDto> seats(@PathVariable Long id) { return shows.seatMap(id); }

    @GetMapping("/theatres")
    public List<Theatre> theatres() { return theatres.findAll(); }

    @GetMapping("/theatres/cities")
    public List<String> cities() { return theatres.cities(); }
}
