package com.coworking.service;

import com.coworking.dto.BookingDto;
import com.coworking.entity.Booking;
import com.coworking.entity.User;
import com.coworking.entity.Workplace;
import com.coworking.exception.BadRequestException;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.BookingRepository;
import com.coworking.repository.UserRepository;
import com.coworking.repository.WorkplaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookingService {
    
    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);
    
    private final BookingRepository bookingRepository;
    private final WorkplaceRepository workplaceRepository;
    private final UserRepository userRepository;
    
    public BookingService(BookingRepository bookingRepository, 
                         WorkplaceRepository workplaceRepository,
                         UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.workplaceRepository = workplaceRepository;
        this.userRepository = userRepository;
    }
    
    public BookingDto createBooking(BookingDto dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("User {} booking workplace {}", username, dto.getWorkplaceId());
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        
        Workplace workplace = workplaceRepository.findById(dto.getWorkplaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Workplace", "id", dto.getWorkplaceId()));
        
        if (!workplace.getAvailable()) {
            throw new BadRequestException("Робоче місце недоступне");
        }
        
        if (dto.getEndTime().isBefore(dto.getStartTime()) || dto.getEndTime().equals(dto.getStartTime())) {
            throw new BadRequestException("Невірний час бронювання");
        }
        
        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                workplace.getId(), dto.getBookingDate(), dto.getStartTime(), dto.getEndTime());
        if (!conflicts.isEmpty()) {
            throw new BadRequestException("Місце вже заброньовано на цей час");
        }
        
        long hours = Duration.between(dto.getStartTime(), dto.getEndTime()).toHours();
        BigDecimal totalPrice;
        if (hours >= 8) {
            totalPrice = workplace.getPricePerDay();
        } else {
            totalPrice = workplace.getPricePerHour().multiply(BigDecimal.valueOf(Math.max(1, hours)));
        }
        
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setWorkplace(workplace);
        booking.setBookingDate(dto.getBookingDate());
        booking.setStartTime(dto.getStartTime());
        booking.setEndTime(dto.getEndTime());
        booking.setTotalPrice(totalPrice);
        booking.setStatus(Booking.BookingStatus.PENDING);
        
        booking = bookingRepository.save(booking);
        logger.info("Booking created: id={}, price={}", booking.getId(), totalPrice);
        
        return toDto(booking);
    }
    
    @Transactional(readOnly = true)
    public BookingDto getById(Long id) {
        return toDto(bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id)));
    }
    
    @Transactional(readOnly = true)
    public List<BookingDto> getMyBookings() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        
        logger.info("Getting booking history for user: {}", username);
        return bookingRepository.findByUserIdOrderByDateDesc(user.getId())
                .stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookingDto> getAll() {
        return bookingRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<BookingDto> getByCoworking(Long coworkingId) {
        return bookingRepository.findByCoworkingId(coworkingId).stream().map(this::toDto).collect(Collectors.toList());
    }
    
    public BookingDto cancelBooking(Long id, String reason) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        logger.info("Cancelling booking {} by {}", id, username);
        
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));
        
        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new BadRequestException("Бронювання вже скасовано");
        }
        
        if (booking.getStatus() == Booking.BookingStatus.COMPLETED) {
            throw new BadRequestException("Неможливо скасувати завершене бронювання");
        }
        
        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setCancelledAt(LocalDateTime.now());
        booking.setCancellationReason(reason);
        
        logger.info("Booking {} cancelled", id);
        return toDto(bookingRepository.save(booking));
    }
    
    public BookingDto confirmBooking(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        return toDto(bookingRepository.save(booking));
    }
    
    private BookingDto toDto(Booking entity) {
        BookingDto dto = new BookingDto();
        dto.setId(entity.getId());
        dto.setWorkplaceId(entity.getWorkplace().getId());
        dto.setBookingDate(entity.getBookingDate());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setTotalPrice(entity.getTotalPrice());
        dto.setStatus(entity.getStatus());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUserName(entity.getUser().getFullName());
        dto.setWorkplaceNumber(entity.getWorkplace().getNumber());
        dto.setRoomName(entity.getWorkplace().getRoom().getName());
        dto.setCoworkingSpaceName(entity.getWorkplace().getRoom().getCoworkingSpace().getName());
        dto.setIsPaid(entity.getPayment() != null && 
                entity.getPayment().getStatus() == com.coworking.entity.Payment.PaymentStatus.COMPLETED);
        return dto;
    }
}
