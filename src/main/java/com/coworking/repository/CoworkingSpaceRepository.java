package com.coworking.repository;

import com.coworking.entity.CoworkingSpace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CoworkingSpaceRepository extends JpaRepository<CoworkingSpace, Long> {
    List<CoworkingSpace> findByCity(String city);
    List<CoworkingSpace> findByActiveTrue();
    List<CoworkingSpace> findByNameContainingIgnoreCase(String name);
}
