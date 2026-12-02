package com.ticketbook;

import com.ticketbook.dto.Dtos.LockReq;
import com.ticketbook.model.Show;
import com.ticketbook.model.ShowSeat;
import com.ticketbook.repo.ShowRepository;
import com.ticketbook.repo.ShowSeatRepository;
import com.ticketbook.repo.UserRepository;
import com.ticketbook.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookingConcurrencyTest {
    @Autowired BookingService bookingService;
    @Autowired ShowRepository showRepo;
    @Autowired ShowSeatRepository seatRepo;
    @Autowired UserRepository userRepo;

    /** 30 threads fight for the SAME seat at the same moment -> exactly one must win. */
    @Test
    void onlyOneUserGetsTheSameSeat() throws Exception {
        Show show = showRepo.findAll().get(0);
        ShowSeat seat = seatRepo.findByShowIdOrderById(show.getId()).get(0);
        Long userId = userRepo.findAll().get(0).getId();

        int threads = 30;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();

        for (int i = 0; i < threads; i++) {
            pool.submit(() -> {
                try {
                    start.await();
                    bookingService.lockSeats(userId, new LockReq(show.getId(), List.of(seat.getId())));
                    success.incrementAndGet();
                } catch (Exception ignored) { }
                return null;
            });
        }
        start.countDown();
        pool.shutdown();
        pool.awaitTermination(60, TimeUnit.SECONDS);

        assertEquals(1, success.get(), "Exactly one request may lock the seat");
    }
}
