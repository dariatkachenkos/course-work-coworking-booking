package com.coworking.controller;

import com.coworking.dto.CoworkingSpaceDto;
import com.coworking.service.CoworkingSpaceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контролер коворкінгів.
 * 3. POST /api/coworkings - Створення коворкінгу (ADMIN)
 * 4. PUT /api/coworkings/{id} - Редагування коворкінгу (ADMIN)
 * 5. GET /api/coworkings - Перегляд всіх коворкінгів
 * 6. GET /api/coworkings/{id} - Перегляд одного коворкінгу
 */
@RestController
@RequestMapping("/api/coworkings")
public class CoworkingSpaceController {
    
    private final CoworkingSpaceService service;
    
    public CoworkingSpaceController(CoworkingSpaceService service) {
        this.service = service;
    }
    
    // 5. Перегляд всіх коворкінгів (публічний)
    @GetMapping
    public ResponseEntity<List<CoworkingSpaceDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
    
    // Активні коворкінги
    @GetMapping("/active")
    public ResponseEntity<List<CoworkingSpaceDto>> getActive() {
        return ResponseEntity.ok(service.getActive());
    }
    
    // 6. Перегляд одного коворкінгу
    @GetMapping("/{id}")
    public ResponseEntity<CoworkingSpaceDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    
    // Пошук за містом
    @GetMapping("/city/{city}")
    public ResponseEntity<List<CoworkingSpaceDto>> getByCity(@PathVariable String city) {
        return ResponseEntity.ok(service.getByCity(city));
    }
    
    // 3. Створення коворкінгу (ЗАХИЩЕНА - тільки ADMIN)
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CoworkingSpaceDto> create(@Valid @RequestBody CoworkingSpaceDto dto) {
        return new ResponseEntity<>(service.create(dto), HttpStatus.CREATED);
    }
    
    // 4. Редагування коворкінгу (ЗАХИЩЕНА - тільки ADMIN)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CoworkingSpaceDto> update(@PathVariable Long id, @Valid @RequestBody CoworkingSpaceDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }
    
    // Видалення коворкінгу (ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
