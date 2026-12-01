package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.EmployeeMapper;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository repository;
    @Mock
    private OrdersRepository ordersRepository;
    @Mock
    private EmployeeMapper mapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private EmployeeServiceImpl service;

    private final Employee phobos = new Employee(1L, "Phobos", "phobos@gmail.com", "OLD_HASH", "sales");
    private final EmployeeResponseDTO phobosDto = new EmployeeResponseDTO(1L, "Phobos", "phobos@gmail.com", "sales");

    @Test
    void getAllReturnsMappedEmployees() {
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(phobos));
        when(mapper.toDTO(phobos)).thenReturn(phobosDto);

        assertThat(service.getAll()).containsExactly(phobosDto);
    }

    @Test
    void getByIdReturnsDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(phobos));
        when(mapper.toDTO(phobos)).thenReturn(phobosDto);

        assertThat(service.getById(1L)).isEqualTo(phobosDto);
    }

    @Test
    void getByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(7L))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.employee");
    }

    @Test
    void getForEditReturnsFormData() {
        EmployeeRequestDTO form = new EmployeeRequestDTO(1L, "Phobos", "phobos@gmail.com", null, "sales");
        when(repository.findById(1L)).thenReturn(Optional.of(phobos));
        when(mapper.toRequestDTO(phobos)).thenReturn(form);

        assertThat(service.getForEdit(1L)).isSameAs(form);
    }

    @Test
    void createHashesThePassword() {
        EmployeeRequestDTO dto = new EmployeeRequestDTO(null, "Titan", "titan@gmail.com", "Strong123!", "sales");
        Employee entity = new Employee(null, "Titan", "titan@gmail.com", null, "sales");
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(passwordEncoder.encode("Strong123!")).thenReturn("BCRYPT_HASH");
        when(repository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toDTO(any(Employee.class))).thenReturn(new EmployeeResponseDTO());

        service.create(dto);

        ArgumentCaptor<Employee> saved = ArgumentCaptor.forClass(Employee.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getPassword()).isEqualTo("BCRYPT_HASH");
    }

    @Test
    void updateWithEmptyPasswordKeepsTheOldHash() {
        EmployeeRequestDTO dto = new EmployeeRequestDTO(1L, "Phobos", "phobos@gmail.com", null, "security");
        when(repository.findById(1L)).thenReturn(Optional.of(phobos));
        when(repository.save(phobos)).thenReturn(phobos);
        when(mapper.toDTO(phobos)).thenReturn(phobosDto);

        service.update(1L, dto);

        verify(mapper).updateEntity(dto, phobos);
        verify(passwordEncoder, never()).encode(anyString());
        assertThat(phobos.getPassword()).isEqualTo("OLD_HASH");
    }

    @Test
    void updateWithNewPasswordStoresNewHash() {
        EmployeeRequestDTO dto = new EmployeeRequestDTO(1L, "Phobos", "phobos@gmail.com", "NewPass123!", "sales");
        when(repository.findById(1L)).thenReturn(Optional.of(phobos));
        when(passwordEncoder.encode("NewPass123!")).thenReturn("NEW_HASH");
        when(repository.save(phobos)).thenReturn(phobos);
        when(mapper.toDTO(phobos)).thenReturn(phobosDto);

        service.update(1L, dto);

        assertThat(phobos.getPassword()).isEqualTo("NEW_HASH");
    }

    @Test
    void deleteRemovesEmployeeWithoutOrders() {
        when(repository.findById(1L)).thenReturn(Optional.of(phobos));
        when(ordersRepository.existsByEmployeeId(1L)).thenReturn(false);

        service.deleteById(1L);

        verify(repository).delete(phobos);
    }

    @Test
    void deleteIsRejectedWhenEmployeeHandlesOrders() {
        when(repository.findById(1L)).thenReturn(Optional.of(phobos));
        when(ordersRepository.existsByEmployeeId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteById(1L)).isInstanceOf(EntityInUseException.class);
        verify(repository, never()).delete(any());
    }
}
