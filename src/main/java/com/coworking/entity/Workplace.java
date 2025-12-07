package com.coworking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Сутність Робоче місце.
 * Workplace належить Room (ManyToOne).
 * User бронює Workplace через Booking (ManyToMany).
 */
@Entity
@Table(name = "workplaces")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Workplace {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String number; // "A1", "B2"
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkplaceType type;
    
    @Column(nullable = false)
    private BigDecimal pricePerHour;
    
    @Column(nullable = false)
    private BigDecimal pricePerDay;
    
    private Boolean hasMonitor = false;
    
    private Boolean hasLocker = false;
    
    private Boolean available = true;
    
    @Column(length = 500)
    private String description;
    
    /**
     * Кімната (ManyToOne).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;
    
    /**
     * Бронювання цього місця.
     */
    @OneToMany(mappedBy = "workplace", cascade = CascadeType.ALL)
    private Set<Booking> bookings = new HashSet<>();
    
    public enum WorkplaceType {
        HOT_DESK,       // Гаряче місце (без закріплення)
        DEDICATED_DESK, // Закріплене місце
        PRIVATE_DESK    // Приватне місце
    }
}
