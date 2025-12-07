package com.coworking.dto;

import com.coworking.entity.Room;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto {
    
    private Long id;
    
    @NotBlank(message = "Назва обов'язкова")
    private String name;
    
    @NotNull(message = "Поверх обов'язковий")
    @Min(0)
    private Integer floor;
    
    @NotNull(message = "Тип обов'язковий")
    private Room.RoomType type;
    
    private String description;
    private Integer capacity;
    private Boolean hasProjector;
    private Boolean hasWhiteboard;
    private Boolean active;
    
    private Long coworkingSpaceId;
    private String coworkingSpaceName;
    private Integer workplaceCount;
}
