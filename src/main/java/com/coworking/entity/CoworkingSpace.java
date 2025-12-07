package com.coworking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Сутність Коворкінг.
 * CoworkingSpace має Room (OneToMany).
 */
@Entity
@Table(name = "coworking_spaces")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoworkingSpace {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String address;
    
    @Column(nullable = false)
    private String city;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private String workingHours; // "08:00-22:00"
    
    private String contactPhone;
    
    private String contactEmail;
    
    private Boolean active = true;
    
    /**
     * Кімнати коворкінгу (OneToMany).
     */
    @OneToMany(mappedBy = "coworkingSpace", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Room> rooms = new ArrayList<>();
    
    public void addRoom(Room room) {
        rooms.add(room);
        room.setCoworkingSpace(this);
    }
}
