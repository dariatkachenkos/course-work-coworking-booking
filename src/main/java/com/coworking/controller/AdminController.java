package com.coworking.controller;

import com.coworking.dto.PriceUpdateDto;
import com.coworking.dto.WorkplaceDto;
import com.coworking.service.WorkplaceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Контролер адміністратора.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    
    private final WorkplaceService workplaceService;
    
    public AdminController(WorkplaceService workplaceService) {
        this.workplaceService = workplaceService;
    }
    
    // 18. Зміна цін (ЗАХИЩЕНА операція - тільки адміністратор)
    @PutMapping("/prices")
    public ResponseEntity<WorkplaceDto> updatePrice(@Valid @RequestBody PriceUpdateDto dto) {
        return ResponseEntity.ok(workplaceService.updatePrice(dto));
    }
}
