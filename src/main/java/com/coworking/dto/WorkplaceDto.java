package com.coworking.dto;

import com.coworking.entity.Workplace;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkplaceDto {
    
    private Long id;
    
    @NotBlank(message = "Номер обов'язковий")
    private String number;
    
    @NotNull(message = "Тип обов'язковий")
    private Workplace.WorkplaceType type;
    
    @NotNull(message = "Ціна за годину обов'язкова")
    @DecimalMin("0.01")
    private BigDecimal pricePerHour;
    
    @NotNull(message = "Ціна за день обов'язкова")
    @DecimalMin("0.01")
    private BigDecimal pricePerDay;
    
    private Boolean hasMonitor;
    private Boolean hasLocker;
    private Boolean available;
    private String description;
    
    private Long roomId;
    private String roomName;
    private Long coworkingSpaceId;
    private String coworkingSpaceName;
}
