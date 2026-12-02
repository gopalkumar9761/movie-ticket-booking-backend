package com.ticketbook.config;

import com.ticketbook.dto.Dtos.ShowReq;
import com.ticketbook.model.*;
import com.ticketbook.repo.*;
import com.ticketbook.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Demo data so the app is usable right after start. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final MovieRepository movies;
    private final TheatreRepository theatres;
    private final PasswordEncoder encoder;
    private final ShowService showService;

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;
        users.save(user("Admin", "admin@demo.com", "admin123", Role.ADMIN));
        users.save(user("Demo User", "user@demo.com", "user123", Role.USER));

        String[][] data = {
            {"Inception Reborn", "Sci-Fi", "English", "148", "A thief who steals secrets through dreams gets one last impossible job."},
            {"Dhoom Chase", "Action", "Hindi", "135", "A fast, loud heist thriller across three countries."},
            {"The Last Laugh", "Comedy", "Hindi", "122", "A failed stand-up comic accidentally becomes a political advisor."},
            {"Silent River", "Drama", "English", "130", "A quiet family drama about a village that refuses to sell its land."},
            {"Midnight Case", "Thriller", "English", "118", "A detective has one night to find a missing witness."},
            {"Toy Kingdom", "Animation", "English", "98", "A broken toy rescues an entire kingdom from a storm."}
        };
        List<Movie> ml = new ArrayList<>();
        for (String[] d : data) {
            Movie m = new Movie();
            m.setTitle(d[0]); m.setGenre(d[1]); m.setLanguage(d[2]);
            m.setDurationMin(Integer.parseInt(d[3])); m.setDescription(d[4]);
            ml.add(movies.save(m));
        }

        String[][] td = {{"PVR Select City", "Delhi"}, {"INOX Nehru Place", "Delhi"}, {"Cinepolis Andheri", "Mumbai"}, {"PVR Orion", "Bengaluru"}};
        List<Theatre> tl = new ArrayList<>();
        for (String[] d : td) {
            Theatre t = new Theatre();
            t.setName(d[0]); t.setCity(d[1]);
            tl.add(theatres.save(t));
        }

        int i = 0;
        for (Movie m : ml) {
            for (int k = 0; k < 2; k++) {
                Theatre t = tl.get((i + k) % tl.size());
                for (int day = 1; day <= 3; day++) {
                    for (int hour : new int[]{14, 19}) {
                        showService.create(new ShowReq(m.getId(), t.getId(), "Screen " + (k + 1),
                                LocalDate.now().plusDays(day).atTime(hour, 0), 6, 10, 200));
                    }
                }
            }
            i++;
        }
    }

    private User user(String name, String email, String pw, Role role) {
        User u = new User();
        u.setName(name); u.setEmail(email); u.setPassword(encoder.encode(pw)); u.setRole(role);
        return u;
    }
}
