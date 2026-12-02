package com.ticketbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TicketBookApplication {
    public static void main(String[] args) {
        SpringApplication.run(TicketBookApplication.class, args);
    }
}
