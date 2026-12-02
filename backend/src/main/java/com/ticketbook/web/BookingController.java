package com.ticketbook.web;

import com.ticketbook.dto.Dtos.*;
import com.ticketbook.security.AuthUser;
import com.ticketbook.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService service;

    @PostMapping("/lock")
    public BookingDto lock(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody LockReq r) { return service.lockSeats(u.id(), r); }

    @GetMapping("/my")
    public List<BookingDto> my(@AuthenticationPrincipal AuthUser u) { return service.myBookings(u.id()); }

    @GetMapping("/{id}")
    public BookingDto get(@AuthenticationPrincipal AuthUser u, @PathVariable Long id) { return service.get(u.id(), id); }

    @PostMapping("/{id}/pay")
    public BookingDto pay(@AuthenticationPrincipal AuthUser u, @PathVariable Long id) { return service.pay(u.id(), id); }

    @PostMapping("/{id}/cancel")
    public BookingDto cancel(@AuthenticationPrincipal AuthUser u, @PathVariable Long id) { return service.cancel(u.id(), id); }
}
