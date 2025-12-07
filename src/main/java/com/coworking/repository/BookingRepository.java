package com.coworking.repository;

import com.coworking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    List<Booking> findByUserId(Long userId);
    
    List<Booking> findByWorkplaceId(Long workplaceId);
    
    List<Booking> findByStatus(Booking.BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId ORDER BY b.bookingDate DESC, b.startTime DESC")
    List<Booking> findByUserIdOrderByDateDesc(@Param("userId") Long userId);
    
    @Query("SELECT b FROM Booking b WHERE b.workplace.id = :workplaceId " +
           "AND b.bookingDate = :date " +
           "AND b.status != 'CANCELLED' " +
           "AND ((b.startTime < :endTime AND b.endTime > :startTime))")
    List<Booking> findConflictingBookings(
            @Param("workplaceId") Long workplaceId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
    
    @Query("SELECT b FROM Booking b WHERE b.workplace.room.coworkingSpace.id = :coworkingId")
    List<Booking> findByCoworkingId(@Param("coworkingId") Long coworkingId);
}
