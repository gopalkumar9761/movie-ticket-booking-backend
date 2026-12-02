package com.ticketbook.service;

import com.ticketbook.dto.Dtos.*;
import com.ticketbook.exception.ApiException;
import com.ticketbook.model.*;
import com.ticketbook.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {
    private final ShowRepository shows;
    private final ShowSeatRepository seats;
    private final MovieRepository movies;
    private final TheatreRepository theatres;

    @Transactional
    public ShowDto create(ShowReq r) {
        Movie m = movies.findById(r.movieId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Movie not found"));
        Theatre t = theatres.findById(r.theatreId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Theatre not found"));
        Show s = new Show();
        s.setMovie(m);
        s.setTheatre(t);
        s.setScreenName(r.screenName());
        s.setStartTime(r.startTime());
        s.setBasePrice(r.price());
        shows.save(s);

        // front third = SILVER, middle = GOLD, back = PREMIUM
        int silverRows = (int) Math.ceil(r.rows() / 3.0);
        int goldRows = silverRows + (int) Math.ceil((r.rows() - silverRows) / 2.0);
        List<ShowSeat> list = new ArrayList<>();
        for (int i = 0; i < r.rows(); i++) {
            String cat = i < silverRows ? "SILVER" : i < goldRows ? "GOLD" : "PREMIUM";
            int price = cat.equals("SILVER") ? r.price() : cat.equals("GOLD") ? (int) Math.round(r.price() * 1.25) : (int) Math.round(r.price() * 1.5);
            for (int j = 1; j <= r.cols(); j++) {
                ShowSeat seat = new ShowSeat();
                seat.setShow(s);
                seat.setLabel("" + (char) ('A' + i) + j);
                seat.setCategory(cat);
                seat.setPrice(price);
                list.add(seat);
            }
        }
        seats.saveAll(list);
        return toDto(s);
    }

    @Transactional(readOnly = true)
    public List<ShowDto> upcomingForMovie(Long movieId, String city) {
        return shows.upcoming(movieId, city == null ? "" : city.trim(), LocalDateTime.now()).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ShowDto get(Long id) {
        return shows.findById(id).map(this::toDto).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Show not found"));
    }

    @Transactional(readOnly = true)
    public List<SeatDto> seatMap(Long showId) {
        if (!shows.existsById(showId)) throw new ApiException(HttpStatus.NOT_FOUND, "Show not found");
        LocalDateTime now = LocalDateTime.now();
        return seats.findByShowIdOrderById(showId).stream().map(s -> {
            SeatStatus st = s.getStatus();
            // a lock that has expired counts as free
            if (st == SeatStatus.LOCKED && s.getLockedUntil() != null && s.getLockedUntil().isBefore(now)) st = SeatStatus.AVAILABLE;
            return new SeatDto(s.getId(), s.getLabel(), s.getCategory(), s.getPrice(), st.name());
        }).toList();
    }

    public ShowDto toDto(Show s) {
        return new ShowDto(s.getId(), s.getMovie().getId(), s.getMovie().getTitle(), s.getTheatre().getId(),
                s.getTheatre().getName(), s.getTheatre().getCity(), s.getScreenName(), s.getStartTime(), s.getBasePrice());
    }
}
