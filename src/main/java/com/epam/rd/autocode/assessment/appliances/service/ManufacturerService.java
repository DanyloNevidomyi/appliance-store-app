package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerResponseDTO;

import java.util.List;

public interface ManufacturerService {

    List<ManufacturerResponseDTO> getAll();

    ManufacturerResponseDTO getById(Long id);

    ManufacturerRequestDTO getForEdit(Long id);

    ManufacturerResponseDTO create(ManufacturerRequestDTO dto);

    ManufacturerResponseDTO update(Long id, ManufacturerRequestDTO dto);

    void deleteById(Long id);
}
