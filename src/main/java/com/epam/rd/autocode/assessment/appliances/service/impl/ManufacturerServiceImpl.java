package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.security.Roles;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository repository;
    private final ApplianceRepository applianceRepository;
    private final ManufacturerMapper mapper;

    @Override
    public List<ManufacturerResponseDTO> getAll() {
        return repository.findAll(Sort.by("name")).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public ManufacturerResponseDTO getById(Long id) {
        return mapper.toDTO(findEntity(id));
    }

    @Override
    public ManufacturerRequestDTO getForEdit(Long id) {
        return mapper.toRequestDTO(findEntity(id));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Manufacturer created")
    public ManufacturerResponseDTO create(ManufacturerRequestDTO dto) {
        return mapper.toDTO(repository.save(mapper.toEntity(dto)));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Manufacturer updated")
    public ManufacturerResponseDTO update(Long id, ManufacturerRequestDTO dto) {
        Manufacturer manufacturer = findEntity(id);
        mapper.updateEntity(dto, manufacturer);
        return mapper.toDTO(repository.save(manufacturer));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Manufacturer deleted")
    public void deleteById(Long id) {
        Manufacturer manufacturer = findEntity(id);
        if (applianceRepository.existsByManufacturerId(id)) {
            throw new EntityInUseException("error.manufacturer.inUse", manufacturer.getName());
        }
        repository.delete(manufacturer);
    }

    private Manufacturer findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.manufacturer", id));
    }
}
