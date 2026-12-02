package com.ticketbook.service;

import com.ticketbook.dto.Dtos.*;
import com.ticketbook.exception.ApiException;
import com.ticketbook.model.*;
import com.ticketbook.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Seat booking engine.
 *  1. lockSeats : SELECT ... FOR UPDATE on the chosen seats (ordered by id), then mark LOCKED for N minutes
 *  2. pay       : mock payment -> seats BOOKED, booking CONFIRMED
 *  3. cancel    : seats released
 *  4. expireOne : scheduled job releases seats of unpaid bookings
 * Every path locks seat rows FIRST and loads the booking after, so lock order is always the same.
 */
@Service
@RequiredArgsConstructor
public class BookingService {
    private static final int MAX_SEATS = 6;

    private final BookingRepository bookings;
    private final ShowSeatRepository seatRepo;
    private final ShowRepository showRepo;

    @Value("${app.booking.lock-minutes}")
    private long lockMinutes;

    @Transactional
    public BookingDto lockSeats(Long userId, LockReq req) {
        Show show = showRepo.findById(req.showId()).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Show not found"));
        LocalDateTime now = LocalDateTime.now();
        if (!show.getStartTime().isAfter(now)) throw new ApiException(HttpStatus.BAD_REQUEST, "This show has already started");

        List<Long> ids = req.seatIds().stream().distinct().sorted().toList();
        if (ids.size() > MAX_SEATS) throw new ApiException(HttpStatus.BAD_REQUEST, "You can book at most " + MAX_SEATS + " seats at a time");

        List<ShowSeat> seats = seatRepo.lockSeats(ids, show.getId());
        if (seats.size() != ids.size()) throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid seat selection");
        for (ShowSeat s : seats) {
            boolean free = s.getStatus() == SeatStatus.AVAILABLE
                    || (s.getStatus() == SeatStatus.LOCKED && s.getLockedUntil() != null && s.getLockedUntil().isBefore(now));
            if (!free) throw new ApiException(HttpStatus.CONFLICT, "Seat " + s.getLabel() + " is no longer available");
        }

        Booking b = new Booking();
        b.setBookingRef("TB" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        b.setUserId(userId);
        b.setShow(show);
        b.setStatus(BookingStatus.PENDING);
        b.setCreatedAt(now);
        b.setExpiresAt(now.plusMinutes(lockMinutes));
        b.setTotalAmount(seats.stream().mapToInt(ShowSeat::getPrice).sum());
        b.setSeatLabels(String.join(",", seats.stream().map(ShowSeat::getLabel).toList()));
        bookings.save(b);

        for (ShowSeat s : seats) {
            s.setStatus(SeatStatus.LOCKED);
            s.setLockedBy(userId);
            s.setLockedUntil(b.getExpiresAt());
            s.setBookingId(b.getId());
        }
        return toDto(b);
    }

    /** Mock payment: user clicks "Pay" -> booking confirmed. Replace body with gateway call later. */
    @Transactional
    public BookingDto pay(Long userId, Long bookingId) {
        List<ShowSeat> seats = seatRepo.lockByBookingId(bookingId);
        Booking b = owned(userId, bookingId);
        if (b.getStatus() == BookingStatus.CONFIRMED) return toDto(b); // idempotent: double click is safe
        if (b.getStatus() != BookingStatus.PENDING) throw new ApiException(HttpStatus.GONE, "This booking has " + b.getStatus().name().toLowerCase());
        int expected = b.getSeatLabels().split(",").length;
        if (b.getExpiresAt().isBefore(LocalDateTime.now()) || seats.size() != expected)
            throw new ApiException(HttpStatus.GONE, "Seat lock expired. Please select seats again.");

        for (ShowSeat s : seats) {
            s.setStatus(SeatStatus.BOOKED);
            s.setLockedUntil(null);
        }
        b.setStatus(BookingStatus.CONFIRMED);
        return toDto(b);
    }

    @Transactional
    public BookingDto cancel(Long userId, Long bookingId) {
        List<ShowSeat> seats = seatRepo.lockByBookingId(bookingId);
        Booking b = owned(userId, bookingId);
        if (b.getStatus() != BookingStatus.PENDING && b.getStatus() != BookingStatus.CONFIRMED)
            throw new ApiException(HttpStatus.BAD_REQUEST, "Booking is already " + b.getStatus().name().toLowerCase());
        if (b.getStatus() == BookingStatus.CONFIRMED && !b.getShow().getStartTime().isAfter(LocalDateTime.now()))
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot cancel after the show has started");
        release(seats);
        b.setStatus(BookingStatus.CANCELLED); // (refund would be triggered here in a real system)
        return toDto(b);
    }

    @Transactional
    public void expireOne(Long bookingId) {
        List<ShowSeat> seats = seatRepo.lockByBookingId(bookingId);
        Booking b = bookings.findById(bookingId).orElse(null);
        if (b == null || b.getStatus() != BookingStatus.PENDING) return; // paid/cancelled in the meantime
        release(seats);
        b.setStatus(BookingStatus.EXPIRED);
    }

    @Transactional(readOnly = true)
    public List<BookingDto> myBookings(Long userId) {
        return bookings.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BookingDto get(Long userId, Long id) {
        return toDto(owned(userId, id));
    }

    private void release(List<ShowSeat> seats) {
        for (ShowSeat s : seats) {
            s.setStatus(SeatStatus.AVAILABLE);
            s.setLockedBy(null);
            s.setLockedUntil(null);
            s.setBookingId(null);
        }
    }

    private Booking owned(Long userId, Long id) {
        return bookings.findById(id).filter(b -> b.getUserId().equals(userId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private BookingDto toDto(Booking b) {
        Show s = b.getShow();
        long left = b.getStatus() == BookingStatus.PENDING
                ? Math.max(0, Duration.between(LocalDateTime.now(), b.getExpiresAt()).getSeconds()) : 0;
        return new BookingDto(b.getId(), b.getBookingRef(), b.getStatus().name(), s.getMovie().getTitle(),
                s.getTheatre().getName(), s.getTheatre().getCity(), s.getStartTime(),
                List.of(b.getSeatLabels().split(",")), b.getTotalAmount(), left, b.getCreatedAt());
    }
}
