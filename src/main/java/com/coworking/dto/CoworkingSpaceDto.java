package com.coworking.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoworkingSpaceDto {
    
    private Long id;
    
    @NotBlank(message = "Назва обов'язкова")
    private String name;
    
    @NotBlank(message = "Адреса обов'язкова")
    private String address;
    
    @NotBlank(message = "Місто обов'язкове")
    private String city;
    
    private String description;
    
    @NotBlank(message = "Години роботи обов'язкові")
    private String workingHours;
    
    private String contactPhone;
    private String contactEmail;
    private Boolean active;
    private Integer roomCount;
    private Integer workplaceCount;
}
