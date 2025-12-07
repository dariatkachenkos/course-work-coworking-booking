package com.coworking.service;

import com.coworking.dto.PriceUpdateDto;
import com.coworking.dto.WorkplaceDto;
import com.coworking.entity.Room;
import com.coworking.entity.Workplace;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.RoomRepository;
import com.coworking.repository.WorkplaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class WorkplaceService {
    
    private static final Logger logger = LoggerFactory.getLogger(WorkplaceService.class);
    private final WorkplaceRepository workplaceRepository;
    private final RoomRepository roomRepository;
    
    public WorkplaceService(WorkplaceRepository workplaceRepository, RoomRepository roomRepository) {
        this.workplaceRepository = workplaceRepository;
        this.roomRepository = roomRepository;
    }
    
    @Transactional(readOnly = true)
    public List<WorkplaceDto> getAvailable() {
        logger.info("Getting all available workplaces");
        return workplaceRepository.findByAvailableTrue().stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<WorkplaceDto> getAvailableByCoworking(Long coworkingId) {
        return workplaceRepository.findAvailableByCoworkingId(coworkingId).stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<WorkplaceDto> getByRoom(Long roomId) {
        return workplaceRepository.findByRoomId(roomId).stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public WorkplaceDto getById(Long id) {
        return toDto(workplaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workplace", "id", id)));
    }
    
    public WorkplaceDto create(Long roomId, WorkplaceDto dto) {
        logger.info("Creating workplace {} in room {}", dto.getNumber(), roomId);
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", roomId));
        
        Workplace workplace = new Workplace();
        updateEntity(workplace, dto);
        workplace.setRoom(room);
        workplace.setAvailable(true);
        return toDto(workplaceRepository.save(workplace));
    }
    
    public WorkplaceDto update(Long id, WorkplaceDto dto) {
        Workplace workplace = workplaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workplace", "id", id));
        updateEntity(workplace, dto);
        return toDto(workplaceRepository.save(workplace));
    }
    
    /**
     * Зміна цін (тільки адміністратор).
     */
    public WorkplaceDto updatePrice(PriceUpdateDto dto) {
        logger.info("Admin updating price for workplace {}", dto.getWorkplaceId());
        Workplace workplace = workplaceRepository.findById(dto.getWorkplaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Workplace", "id", dto.getWorkplaceId()));
        
        if (dto.getNewPricePerHour() != null) {
            workplace.setPricePerHour(dto.getNewPricePerHour());
        }
        if (dto.getNewPricePerDay() != null) {
            workplace.setPricePerDay(dto.getNewPricePerDay());
        }
        
        logger.info("Price updated: hour={}, day={}", workplace.getPricePerHour(), workplace.getPricePerDay());
        return toDto(workplaceRepository.save(workplace));
    }
    
    public void delete(Long id) {
        Workplace workplace = workplaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workplace", "id", id));
        workplaceRepository.delete(workplace);
    }
    
    private void updateEntity(Workplace entity, WorkplaceDto dto) {
        entity.setNumber(dto.getNumber());
        entity.setType(dto.getType());
        entity.setPricePerHour(dto.getPricePerHour());
        entity.setPricePerDay(dto.getPricePerDay());
        entity.setDescription(dto.getDescription());
        if (dto.getHasMonitor() != null) entity.setHasMonitor(dto.getHasMonitor());
        if (dto.getHasLocker() != null) entity.setHasLocker(dto.getHasLocker());
        if (dto.getAvailable() != null) entity.setAvailable(dto.getAvailable());
    }
    
    private WorkplaceDto toDto(Workplace entity) {
        WorkplaceDto dto = new WorkplaceDto();
        dto.setId(entity.getId());
        dto.setNumber(entity.getNumber());
        dto.setType(entity.getType());
        dto.setPricePerHour(entity.getPricePerHour());
        dto.setPricePerDay(entity.getPricePerDay());
        dto.setDescription(entity.getDescription());
        dto.setHasMonitor(entity.getHasMonitor());
        dto.setHasLocker(entity.getHasLocker());
        dto.setAvailable(entity.getAvailable());
        dto.setRoomId(entity.getRoom().getId());
        dto.setRoomName(entity.getRoom().getName());
        dto.setCoworkingSpaceId(entity.getRoom().getCoworkingSpace().getId());
        dto.setCoworkingSpaceName(entity.getRoom().getCoworkingSpace().getName());
        return dto;
    }
}
