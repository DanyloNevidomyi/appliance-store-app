package com.epam.rd.autocode.assessment.appliances.validation;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.UserRequest;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, UserRequest> {

    // not null on purpose: "id <> null" is never true in sql
    private static final long NO_ID = -1L;

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public boolean isValid(UserRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {
            return true;
        }
        String email = request.getEmail().trim();
        long ownId = request.getId() == null ? NO_ID : request.getId();
        boolean isClient = request instanceof ClientRequestDTO;

        boolean usedByClient = isClient
                ? clientRepository.existsByEmailIgnoreCaseAndIdNot(email, ownId)
                : clientRepository.existsByEmailIgnoreCase(email);
        boolean usedByEmployee = isClient
                ? employeeRepository.existsByEmailIgnoreCase(email)
                : employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, ownId);

        if (usedByClient || usedByEmployee) {
            context.disableDefaultConstraintViolation();
            // attach to email field, otherwise it's a global error and the input isn't highlighted
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("email")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}
