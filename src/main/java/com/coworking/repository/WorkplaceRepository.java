package com.coworking.repository;

import com.coworking.entity.Workplace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorkplaceRepository extends JpaRepository<Workplace, Long> {
    
    List<Workplace> findByRoomId(Long roomId);
    
    List<Workplace> findByRoomIdAndAvailableTrue(Long roomId);
    
    List<Workplace> findByAvailableTrue();
    
    @Query("SELECT w FROM Workplace w WHERE w.room.coworkingSpace.id = :coworkingId AND w.available = true")
    List<Workplace> findAvailableByCoworkingId(@Param("coworkingId") Long coworkingId);
    
    @Query("SELECT w FROM Workplace w WHERE w.room.coworkingSpace.id = :coworkingId")
    List<Workplace> findByCoworkingId(@Param("coworkingId") Long coworkingId);
}
