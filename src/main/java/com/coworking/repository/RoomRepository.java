package com.coworking.repository;

import com.coworking.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByCoworkingSpaceId(Long coworkingSpaceId);
    List<Room> findByCoworkingSpaceIdAndActiveTrue(Long coworkingSpaceId);
    List<Room> findByType(Room.RoomType type);
}
