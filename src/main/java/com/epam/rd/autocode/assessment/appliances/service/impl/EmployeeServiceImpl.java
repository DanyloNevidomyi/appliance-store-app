package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.security.Roles;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final OrdersRepository ordersRepository;
    private final EmployeeMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<EmployeeResponseDTO> getAll() {
        return repository.findAll(Sort.by("name")).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public EmployeeResponseDTO getById(Long id) {
        return mapper.toDTO(findEntity(id));
    }

    @Override
    public EmployeeRequestDTO getForEdit(Long id) {
        return mapper.toRequestDTO(findEntity(id));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Employee created")
    public EmployeeResponseDTO create(EmployeeRequestDTO dto) {
        Employee employee = mapper.toEntity(dto);
        employee.setPassword(passwordEncoder.encode(dto.getPassword()));
        return mapper.toDTO(repository.save(employee));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Employee updated")
    public EmployeeResponseDTO update(Long id, EmployeeRequestDTO dto) {
        Employee employee = findEntity(id);
        mapper.updateEntity(dto, employee);
        if (StringUtils.hasText(dto.getPassword())) {
            employee.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return mapper.toDTO(repository.save(employee));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Employee deleted")
    public void deleteById(Long id) {
        Employee employee = findEntity(id);
        if (ordersRepository.existsByEmployeeId(id)) {
            throw new EntityInUseException("error.employee.inUse", employee.getName());
        }
        repository.delete(employee);
    }

    private Employee findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.employee", id));
    }
}
