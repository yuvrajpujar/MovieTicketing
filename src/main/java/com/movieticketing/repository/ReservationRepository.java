package com.movieticketing.repository;

import com.movieticketing.domain.Reservation;
import com.movieticketing.domain.ReservationStatus;
import com.movieticketing.domain.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByShowtimeId(Long showtimeId);

    @Query("SELECT s FROM Seat s WHERE s.theater.id = :theaterId AND s.id NOT IN " +
           "(SELECT r.seat.id FROM Reservation r WHERE r.showtime.id = :showtimeId AND r.status IN ('RESERVED', 'CONFIRMED'))")
    List<Seat> findAvailableSeatsByShowtimeAndTheater(@Param("showtimeId") Long showtimeId, @Param("theaterId") Long theaterId);

    boolean existsByShowtimeIdAndSeatIdAndStatusIn(Long showtimeId, Long seatId, List<ReservationStatus> statuses);
}