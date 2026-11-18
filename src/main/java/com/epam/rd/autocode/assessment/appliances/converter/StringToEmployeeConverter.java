package com.epam.rd.autocode.assessment.appliances.converter;

import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StringToEmployeeConverter implements Converter<String, Employee> {

    private final EmployeeRepository repository;

    @Override
    public Employee convert(String id) {
        if (id == null || id.isBlank()) return null;
        return repository.findById(Long.parseLong(id)).orElse(null);
    }
}
