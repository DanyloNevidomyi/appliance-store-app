package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ApplianceService {

    List<ApplianceResponseDTO> getAll();

    Page<ApplianceResponseDTO> search(String keyword, Pageable pageable);

    ApplianceResponseDTO getById(Long id);

    ApplianceRequestDTO getForEdit(Long id);

    ApplianceResponseDTO create(ApplianceRequestDTO dto);

    ApplianceResponseDTO update(Long id, ApplianceRequestDTO dto);

    void deleteById(Long id);
}
