package com.coworking.service;

import com.coworking.dto.RoomDto;
import com.coworking.entity.CoworkingSpace;
import com.coworking.entity.Room;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.CoworkingSpaceRepository;
import com.coworking.repository.RoomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RoomService {
    
    private static final Logger logger = LoggerFactory.getLogger(RoomService.class);
    private final RoomRepository roomRepository;
    private final CoworkingSpaceRepository coworkingRepository;
    
    public RoomService(RoomRepository roomRepository, CoworkingSpaceRepository coworkingRepository) {
        this.roomRepository = roomRepository;
        this.coworkingRepository = coworkingRepository;
    }
    
    @Transactional(readOnly = true)
    public List<RoomDto> getByCoworking(Long coworkingId) {
        return roomRepository.findByCoworkingSpaceId(coworkingId).stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public RoomDto getById(Long id) {
        return toDto(roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id)));
    }
    
    public RoomDto create(Long coworkingId, RoomDto dto) {
        logger.info("Creating room {} in coworking {}", dto.getName(), coworkingId);
        CoworkingSpace coworking = coworkingRepository.findById(coworkingId)
                .orElseThrow(() -> new ResourceNotFoundException("Coworking", "id", coworkingId));
        
        Room room = new Room();
        updateEntity(room, dto);
        room.setCoworkingSpace(coworking);
        room.setActive(true);
        return toDto(roomRepository.save(room));
    }
    
    public RoomDto update(Long id, RoomDto dto) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        updateEntity(room, dto);
        return toDto(roomRepository.save(room));
    }
    
    public void delete(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        roomRepository.delete(room);
    }
    
    private void updateEntity(Room entity, RoomDto dto) {
        entity.setName(dto.getName());
        entity.setFloor(dto.getFloor());
        entity.setType(dto.getType());
        entity.setDescription(dto.getDescription());
        entity.setCapacity(dto.getCapacity());
        if (dto.getHasProjector() != null) entity.setHasProjector(dto.getHasProjector());
        if (dto.getHasWhiteboard() != null) entity.setHasWhiteboard(dto.getHasWhiteboard());
        if (dto.getActive() != null) entity.setActive(dto.getActive());
    }
    
    private RoomDto toDto(Room entity) {
        RoomDto dto = new RoomDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setFloor(entity.getFloor());
        dto.setType(entity.getType());
        dto.setDescription(entity.getDescription());
        dto.setCapacity(entity.getCapacity());
        dto.setHasProjector(entity.getHasProjector());
        dto.setHasWhiteboard(entity.getHasWhiteboard());
        dto.setActive(entity.getActive());
        dto.setCoworkingSpaceId(entity.getCoworkingSpace().getId());
        dto.setCoworkingSpaceName(entity.getCoworkingSpace().getName());
        dto.setWorkplaceCount(entity.getWorkplaces() != null ? entity.getWorkplaces().size() : 0);
        return dto;
    }
}
