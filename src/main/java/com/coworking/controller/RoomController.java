package com.coworking.controller;

import com.coworking.dto.RoomDto;
import com.coworking.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контролер кімнат.
 * 7. GET /api/rooms/coworking/{id} - Кімнати коворкінгу
 * 8. POST /api/rooms/coworking/{id} - Створення кімнати (ADMIN)
 */
@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    
    private final RoomService service;
    
    public RoomController(RoomService service) {
        this.service = service;
    }
    
    // 7. Кімнати коворкінгу (публічний)
    @GetMapping("/coworking/{coworkingId}")
    public ResponseEntity<List<RoomDto>> getByCoworking(@PathVariable Long coworkingId) {
        return ResponseEntity.ok(service.getByCoworking(coworkingId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<RoomDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    
    // 8. Створення кімнати (ADMIN)
    @PostMapping("/coworking/{coworkingId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomDto> create(@PathVariable Long coworkingId, @Valid @RequestBody RoomDto dto) {
        return new ResponseEntity<>(service.create(coworkingId, dto), HttpStatus.CREATED);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomDto> update(@PathVariable Long id, @Valid @RequestBody RoomDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
