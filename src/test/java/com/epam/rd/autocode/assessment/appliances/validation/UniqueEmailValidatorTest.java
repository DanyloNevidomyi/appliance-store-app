package com.epam.rd.autocode.assessment.appliances.validation;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRequestDTO;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UniqueEmailValidatorTest {

    private final ClientRepository clientRepository = mock(ClientRepository.class);
    private final EmployeeRepository employeeRepository = mock(EmployeeRepository.class);
    private final ConstraintValidatorContext context = mock(ConstraintValidatorContext.class, RETURNS_DEEP_STUBS);
    private final UniqueEmailValidator validator = new UniqueEmailValidator(clientRepository, employeeRepository);

    @Test
    void newClientWithFreeEmailIsValid() {
        ClientRequestDTO dto = new ClientRequestDTO(null, "Pluto", "pluto@gmail.com", "x", "1111-2222");

        assertThat(validator.isValid(dto, context)).isTrue();
        verify(clientRepository).existsByEmailIgnoreCaseAndIdNot("pluto@gmail.com", -1L);
    }

    @Test
    void newClientCannotUseAnEmployeesEmail() {
        when(employeeRepository.existsByEmailIgnoreCase("phobos@gmail.com")).thenReturn(true);
        ClientRequestDTO dto = new ClientRequestDTO(null, "Pluto", "phobos@gmail.com", "x", "1111-2222");

        assertThat(validator.isValid(dto, context)).isFalse();
        verify(context).disableDefaultConstraintViolation();
    }

    @Test
    void editingAClientKeepsHisOwnEmail() {
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("mercury@gmail.com", 1L)).thenReturn(false);
        ClientRequestDTO dto = new ClientRequestDTO(1L, "Mercury", "mercury@gmail.com", null, "5326-1111");

        assertThat(validator.isValid(dto, context)).isTrue();
    }

    @Test
    void employeeCannotTakeAnotherEmployeesEmail() {
        when(employeeRepository.existsByEmailIgnoreCaseAndIdNot("moon@gmail.com", 1L)).thenReturn(true);
        EmployeeRequestDTO dto = new EmployeeRequestDTO(1L, "Phobos", "moon@gmail.com", null, "sales");

        assertThat(validator.isValid(dto, context)).isFalse();
    }

    @Test
    void blankEmailIsLeftToNotBlank() {
        assertThat(validator.isValid(new ClientRequestDTO(), context)).isTrue();
        assertThat(validator.isValid(null, context)).isTrue();
    }
}
