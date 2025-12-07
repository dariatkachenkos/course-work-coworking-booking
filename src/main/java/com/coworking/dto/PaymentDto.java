package com.coworking.dto;

import com.coworking.entity.Payment;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDto {
    
    private Long id;
    
    @NotNull(message = "ID бронювання обов'язковий")
    private Long bookingId;
    
    @NotNull(message = "Метод оплати обов'язковий")
    private Payment.PaymentMethod method;
    
    // Response fields
    private BigDecimal amount;
    private Payment.PaymentStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
    private String transactionId;
    private String description;
    private String workplaceNumber;
    private String userName;
}
