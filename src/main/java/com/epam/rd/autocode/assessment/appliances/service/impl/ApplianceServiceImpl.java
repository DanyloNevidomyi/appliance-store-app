package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.security.Roles;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplianceServiceImpl implements ApplianceService {

    private final ApplianceRepository repository;
    private final ApplianceInOrderRepository orderRowRepository;
    private final ApplianceMapper mapper;

    @Override
    public List<ApplianceResponseDTO> getAll() {
        return repository.findAll(Sort.by("name")).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public Page<ApplianceResponseDTO> search(String keyword, Pageable pageable) {
        String safeKeyword = keyword == null ? "" : keyword.trim();
        return repository.search(safeKeyword, pageable).map(mapper::toDTO);
    }

    @Override
    public ApplianceResponseDTO getById(Long id) {
        return mapper.toDTO(findEntity(id));
    }

    @Override
    public ApplianceRequestDTO getForEdit(Long id) {
        return mapper.toRequestDTO(findEntity(id));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Appliance created")
    public ApplianceResponseDTO create(ApplianceRequestDTO dto) {
        return mapper.toDTO(repository.save(mapper.toEntity(dto)));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Appliance updated")
    public ApplianceResponseDTO update(Long id, ApplianceRequestDTO dto) {
        Appliance appliance = findEntity(id);
        mapper.updateEntity(dto, appliance);
        return mapper.toDTO(repository.save(appliance));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Appliance deleted")
    public void deleteById(Long id) {
        Appliance appliance = findEntity(id);
        if (orderRowRepository.existsByApplianceId(id)) {
            throw new EntityInUseException("error.appliance.inUse", appliance.getName());
        }
        repository.delete(appliance);
    }

    private Appliance findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.appliance", id));
    }
}
