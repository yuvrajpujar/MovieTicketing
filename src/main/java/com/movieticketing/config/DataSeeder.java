package com.movieticketing.config;

import com.movieticketing.domain.*;
import com.movieticketing.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@Profile("local") // Only run in local profile
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private TheaterRepository theaterRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ShowtimeRepository showtimeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            // Seed users
            User admin = new User();
            admin.setName("AdminUser");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setRole("ADMIN");
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);

            User user = new User();
            user.setName("TestUser");
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("password"));
            user.setRole("USER");
            user.setCreatedAt(LocalDateTime.now());
            userRepository.save(user);

            // Seed movies
            Movie movie1 = new Movie();
            movie1.setTitle("Inception");
            movie1.setDescription("A mind-bending thriller");
            movie1.setDuration(148);
            movieRepository.save(movie1);

            Movie movie2 = new Movie();
            movie2.setTitle("Titanic");
            movie2.setDescription("A romantic disaster film");
            movie2.setDuration(195);
            movieRepository.save(movie2);

            // Seed theater
            Theater theater = new Theater();
            theater.setName("Cineplex Downtown");
            theater.setLocation("Downtown");
            theater.setCapacity(100);
            theaterRepository.save(theater);

            // Seed seats
            for (int row = 0; row < 3; row++) {
                for (int col = 1; col <= 3; col++) {
                    Seat seat = new Seat();
                    seat.setTheater(theater);
                    seat.setRowLabel(String.valueOf((char) ('A' + row)));
                    seat.setSeatNumber(String.valueOf(col));
                    seatRepository.save(seat);
                }
            }

            // Seed showtimes
            Showtime showtime1 = new Showtime();
            showtime1.setMovie(movie1);
            showtime1.setTheater(theater);
            showtime1.setStartTime(LocalDateTime.now().plusHours(1));
            showtime1.setEndTime(LocalDateTime.now().plusHours(4));
            showtimeRepository.save(showtime1);

            Showtime showtime2 = new Showtime();
            showtime2.setMovie(movie2);
            showtime2.setTheater(theater);
            showtime2.setStartTime(LocalDateTime.now().plusHours(5));
            showtime2.setEndTime(LocalDateTime.now().plusHours(8));
            showtimeRepository.save(showtime2);

            System.out.println("Seed data inserted for local profile");
        }
    }
}