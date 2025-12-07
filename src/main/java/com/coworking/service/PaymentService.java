package com.coworking.service;

import com.coworking.dto.PaymentDto;
import com.coworking.entity.Booking;
import com.coworking.entity.Payment;
import com.coworking.exception.BadRequestException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.BookingRepository;
import com.coworking.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);
    
    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    
    public PaymentService(PaymentRepository paymentRepository, BookingRepository bookingRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
    }
    
    /**
     * Оплата бронювання.
     */
    public PaymentDto processPayment(PaymentDto dto) {
        logger.info("Processing payment for booking {}", dto.getBookingId());
        
        Booking booking = bookingRepository.findById(dto.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", dto.getBookingId()));
        
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new BadRequestException("Неможливо оплатити скасоване бронювання");
        }
        
        // Перевіряємо чи вже оплачено
        if (booking.getPayment() != null && 
            booking.getPayment().getStatus() == Payment.PaymentStatus.COMPLETED) {
            throw new BadRequestException("Бронювання вже оплачено");
        }
        
        Payment payment;
        if (booking.getPayment() != null) {
            payment = booking.getPayment();
        } else {
            payment = new Payment();
            payment.setBooking(booking);
            payment.setAmount(booking.getTotalPrice());
        }
        
        payment.setMethod(dto.getMethod());
        payment.setStatus(Payment.PaymentStatus.COMPLETED);
        payment.setPaidAt(LocalDateTime.now());
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setDescription("Оплата бронювання #" + booking.getId());
        
        payment = paymentRepository.save(payment);
        
        // Підтверджуємо бронювання
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setPayment(payment);
        bookingRepository.save(booking);
        
        logger.info("Payment completed: id={}, transaction={}", payment.getId(), payment.getTransactionId());
        
        return toDto(payment);
    }
    
    @Transactional(readOnly = true)
    public PaymentDto getById(Long id) {
        return toDto(paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id)));
    }
    
    @Transactional(readOnly = true)
    public PaymentDto getByBookingId(Long bookingId) {
        return toDto(paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "bookingId", bookingId)));
    }
    
    @Transactional(readOnly = true)
    public List<PaymentDto> getAll() {
        return paymentRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    
    /**
     * Повернення коштів (refund).
     */
    public PaymentDto refundPayment(Long paymentId) {
        logger.info("Processing refund for payment {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));
        
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new BadRequestException("Можна повернути тільки завершену оплату");
        }
        
        payment.setStatus(Payment.PaymentStatus.REFUNDED);
        payment.setDescription(payment.getDescription() + " | REFUNDED at " + LocalDateTime.now());
        
        // Скасовуємо бронювання
        Booking booking = payment.getBooking();
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason("Refund processed");
        bookingRepository.save(booking);
        
        logger.info("Refund completed for payment {}", paymentId);
        return toDto(paymentRepository.save(payment));
    }
    
    private PaymentDto toDto(Payment entity) {
        PaymentDto dto = new PaymentDto();
        dto.setId(entity.getId());
        dto.setBookingId(entity.getBooking().getId());
        dto.setAmount(entity.getAmount());
        dto.setMethod(entity.getMethod());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setPaidAt(entity.getPaidAt());
        dto.setTransactionId(entity.getTransactionId());
        dto.setDescription(entity.getDescription());
        dto.setWorkplaceNumber(entity.getBooking().getWorkplace().getNumber());
        dto.setUserName(entity.getBooking().getUser().getFullName());
        return dto;
    }
}
