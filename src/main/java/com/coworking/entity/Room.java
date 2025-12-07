package com.coworking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Сутність Кімната.
 * Room належить CoworkingSpace (ManyToOne).
 * Room містить Workplace (OneToMany).
 */
@Entity
@Table(name = "rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private Integer floor;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType type;
    
    @Column(length = 500)
    private String description;
    
    private Integer capacity;
    
    private Boolean hasProjector = false;
    
    private Boolean hasWhiteboard = false;
    
    private Boolean active = true;
    
    /**
     * Коворкінг (ManyToOne).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coworking_space_id", nullable = false)
    private CoworkingSpace coworkingSpace;
    
    /**
     * Робочі місця (OneToMany).
     */
    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Workplace> workplaces = new ArrayList<>();
    
    public void addWorkplace(Workplace workplace) {
        workplaces.add(workplace);
        workplace.setRoom(this);
    }
    
    public enum RoomType {
        OPEN_SPACE,     // Відкритий простір
        MEETING_ROOM,   // Переговорна
        PRIVATE_OFFICE, // Приватний офіс
        PHONE_BOOTH     // Телефонна кабіна
    }
}
