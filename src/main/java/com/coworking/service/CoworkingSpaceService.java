package com.coworking.service;

import com.coworking.dto.CoworkingSpaceDto;
import com.coworking.entity.CoworkingSpace;
import com.coworking.exception.ResourceNotFoundException;
import com.coworking.repository.CoworkingSpaceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CoworkingSpaceService {
    
    private static final Logger logger = LoggerFactory.getLogger(CoworkingSpaceService.class);
    private final CoworkingSpaceRepository repository;
    
    public CoworkingSpaceService(CoworkingSpaceRepository repository) {
        this.repository = repository;
    }
    
    @Transactional(readOnly = true)
    public List<CoworkingSpaceDto> getAll() {
        logger.info("Getting all coworking spaces");
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<CoworkingSpaceDto> getActive() {
        return repository.findByActiveTrue().stream().map(this::toDto).collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public CoworkingSpaceDto getById(Long id) {
        return toDto(repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coworking", "id", id)));
    }
    
    @Transactional(readOnly = true)
    public List<CoworkingSpaceDto> getByCity(String city) {
        return repository.findByCity(city).stream().map(this::toDto).collect(Collectors.toList());
    }
    
    public CoworkingSpaceDto create(CoworkingSpaceDto dto) {
        logger.info("Creating coworking: {}", dto.getName());
        CoworkingSpace space = new CoworkingSpace();
        updateEntity(space, dto);
        space.setActive(true);
        return toDto(repository.save(space));
    }
    
    public CoworkingSpaceDto update(Long id, CoworkingSpaceDto dto) {
        logger.info("Updating coworking: {}", id);
        CoworkingSpace space = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coworking", "id", id));
        updateEntity(space, dto);
        return toDto(repository.save(space));
    }
    
    public void delete(Long id) {
        logger.info("Deleting coworking: {}", id);
        CoworkingSpace space = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coworking", "id", id));
        repository.delete(space);
    }
    
    private void updateEntity(CoworkingSpace entity, CoworkingSpaceDto dto) {
        entity.setName(dto.getName());
        entity.setAddress(dto.getAddress());
        entity.setCity(dto.getCity());
        entity.setDescription(dto.getDescription());
        entity.setWorkingHours(dto.getWorkingHours());
        entity.setContactPhone(dto.getContactPhone());
        entity.setContactEmail(dto.getContactEmail());
        if (dto.getActive() != null) entity.setActive(dto.getActive());
    }
    
    private CoworkingSpaceDto toDto(CoworkingSpace entity) {
        CoworkingSpaceDto dto = new CoworkingSpaceDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setAddress(entity.getAddress());
        dto.setCity(entity.getCity());
        dto.setDescription(entity.getDescription());
        dto.setWorkingHours(entity.getWorkingHours());
        dto.setContactPhone(entity.getContactPhone());
        dto.setContactEmail(entity.getContactEmail());
        dto.setActive(entity.getActive());
        dto.setRoomCount(entity.getRooms() != null ? entity.getRooms().size() : 0);
        dto.setWorkplaceCount(entity.getRooms() != null ? 
                entity.getRooms().stream().mapToInt(r -> r.getWorkplaces().size()).sum() : 0);
        return dto;
    }
}
