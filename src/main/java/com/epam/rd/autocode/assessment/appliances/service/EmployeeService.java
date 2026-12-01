package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeResponseDTO;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponseDTO> getAll();

    EmployeeResponseDTO getById(Long id);

    EmployeeRequestDTO getForEdit(Long id);

    EmployeeResponseDTO create(EmployeeRequestDTO dto);

    EmployeeResponseDTO update(Long id, EmployeeRequestDTO dto);

    void deleteById(Long id);
}
