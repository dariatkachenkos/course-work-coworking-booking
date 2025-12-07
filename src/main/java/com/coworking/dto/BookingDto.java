package com.coworking.dto;

import com.coworking.entity.Booking;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {
    
    private Long id;
    
    @NotNull(message = "ID робочого місця обов'язковий")
    private Long workplaceId;
    
    @NotNull(message = "Дата обов'язкова")
    @FutureOrPresent(message = "Дата не може бути в минулому")
    private LocalDate bookingDate;
    
    @NotNull(message = "Час початку обов'язковий")
    private LocalTime startTime;
    
    @NotNull(message = "Час закінчення обов'язковий")
    private LocalTime endTime;
    
    // Response fields
    private BigDecimal totalPrice;
    private Booking.BookingStatus status;
    private LocalDateTime createdAt;
    private String userName;
    private String workplaceNumber;
    private String roomName;
    private String coworkingSpaceName;
    private Boolean isPaid;
}
