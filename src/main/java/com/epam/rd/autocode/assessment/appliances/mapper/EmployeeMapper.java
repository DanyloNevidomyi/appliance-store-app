package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeResponseDTO;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeMapper {

    private final ModelMapper modelMapper;

    public Employee toEntity(EmployeeRequestDTO dto) {
        Employee employee = modelMapper.map(dto, Employee.class);
        employee.setId(null);
        employee.setPassword(null);
        return employee;
    }

    public void updateEntity(EmployeeRequestDTO dto, Employee employee) {
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
    }

    public EmployeeResponseDTO toDTO(Employee employee) {
        return modelMapper.map(employee, EmployeeResponseDTO.class);
    }

    public EmployeeRequestDTO toRequestDTO(Employee employee) {
        EmployeeRequestDTO dto = modelMapper.map(employee, EmployeeRequestDTO.class);
        dto.setPassword(null);
        return dto;
    }
}
