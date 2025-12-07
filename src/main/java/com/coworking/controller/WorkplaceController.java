package com.coworking.controller;

import com.coworking.dto.WorkplaceDto;
import com.coworking.service.WorkplaceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контролер робочих місць.
 * 9. GET /api/workplaces/available - Перегляд доступних місць
 * 10. GET /api/workplaces/coworking/{id}/available - Доступні місця в коворкінгу
 * 11. POST /api/workplaces/room/{id} - Створення місця (ADMIN)
 */
@RestController
@RequestMapping("/api/workplaces")
public class WorkplaceController {
    
    private final WorkplaceService service;
    
    public WorkplaceController(WorkplaceService service) {
        this.service = service;
    }
    
    // 9. Перегляд доступних місць для бронювання (публічний)
    @GetMapping("/available")
    public ResponseEntity<List<WorkplaceDto>> getAvailable() {
        return ResponseEntity.ok(service.getAvailable());
    }
    
    // 10. Доступні місця в конкретному коворкінгу
    @GetMapping("/coworking/{coworkingId}/available")
    public ResponseEntity<List<WorkplaceDto>> getAvailableByCoworking(@PathVariable Long coworkingId) {
        return ResponseEntity.ok(service.getAvailableByCoworking(coworkingId));
    }
    
    @GetMapping("/room/{roomId}")
    public ResponseEntity<List<WorkplaceDto>> getByRoom(@PathVariable Long roomId) {
        return ResponseEntity.ok(service.getByRoom(roomId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WorkplaceDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    
    // 11. Створення робочого місця (ADMIN)
    @PostMapping("/room/{roomId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkplaceDto> create(@PathVariable Long roomId, @Valid @RequestBody WorkplaceDto dto) {
        return new ResponseEntity<>(service.create(roomId, dto), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<WorkplaceDto> update(@PathVariable Long id, @Valid @RequestBody WorkplaceDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
