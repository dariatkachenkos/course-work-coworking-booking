package com.coworking.controller;

import com.coworking.dto.BookingDto;
import com.coworking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контролер бронювань.
 * 12. POST /api/bookings - Бронювання місця (авторизований)
 * 13. GET /api/bookings/my - Історія бронювань користувача
 * 14. PUT /api/bookings/{id}/cancel - Скасування бронювання
 */
@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    
    private final BookingService service;
    
    public BookingController(BookingService service) {
        this.service = service;
    }
    
    // 12. Бронювання місця (авторизований користувач)
    @PostMapping
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingDto dto) {
        return new ResponseEntity<>(service.createBooking(dto), HttpStatus.CREATED);
    }
    
    // 13. Перегляд історії бронювань користувача
    @GetMapping("/my")
    public ResponseEntity<List<BookingDto>> getMyBookings() {
        return ResponseEntity.ok(service.getMyBookings());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    
    // Всі бронювання (ADMIN)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<BookingDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
    
    // Бронювання по коворкінгу
    @GetMapping("/coworking/{coworkingId}")
    public ResponseEntity<List<BookingDto>> getByCoworking(@PathVariable Long coworkingId) {
        return ResponseEntity.ok(service.getByCoworking(coworkingId));
    }
    
    // 14. Скасування бронювання
    @PutMapping("/{id}/cancel")
    public ResponseEntity<BookingDto> cancelBooking(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "User request") String reason) {
        return ResponseEntity.ok(service.cancelBooking(id, reason));
    }
    
    // Підтвердження бронювання (ADMIN)
    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingDto> confirmBooking(@PathVariable Long id) {
        return ResponseEntity.ok(service.confirmBooking(id));
    }
}
