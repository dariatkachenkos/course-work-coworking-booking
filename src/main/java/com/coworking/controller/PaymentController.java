package com.coworking.controller;

import com.coworking.dto.PaymentDto;
import com.coworking.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контролер оплат.
 * 15. POST /api/payments - Оплата бронювання
 * 16. GET /api/payments/{id} - Перегляд оплати
 * 17. PUT /api/payments/{id}/refund - Повернення коштів (ADMIN)
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private final PaymentService service;
    
    public PaymentController(PaymentService service) {
        this.service = service;
    }
    
    // 15. Оплата бронювання
    @PostMapping
    public ResponseEntity<PaymentDto> processPayment(@Valid @RequestBody PaymentDto dto) {
        return new ResponseEntity<>(service.processPayment(dto), HttpStatus.CREATED);
    }
    
    // 16. Перегляд оплати
    @GetMapping("/{id}")
    public ResponseEntity<PaymentDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }
    
    // Оплата за бронюванням
    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<PaymentDto> getByBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(service.getByBookingId(bookingId));
    }
    
    // Всі оплати (ADMIN)
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PaymentDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }
    
    // 17. Повернення коштів (ADMIN)
    @PutMapping("/{id}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentDto> refund(@PathVariable Long id) {
        return ResponseEntity.ok(service.refundPayment(id));
    }
}
