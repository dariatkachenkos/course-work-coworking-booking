package com.coworking.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * DTO для оновлення цін (тільки адміністратор).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceUpdateDto {
    
    @NotNull(message = "ID робочого місця обов'язковий")
    private Long workplaceId;
    
    @DecimalMin(value = "0.01", message = "Ціна має бути більше 0")
    private BigDecimal newPricePerHour;
    
    @DecimalMin(value = "0.01", message = "Ціна має бути більше 0")
    private BigDecimal newPricePerDay;
}
