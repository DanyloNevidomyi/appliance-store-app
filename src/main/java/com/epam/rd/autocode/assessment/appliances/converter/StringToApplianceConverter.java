package com.epam.rd.autocode.assessment.appliances.converter;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StringToApplianceConverter implements Converter<String, Appliance> {

    private final ApplianceRepository repository;

    @Override
    public Appliance convert(String id) {
        if (id == null || id.isBlank()) return null;
        return repository.findById(Long.parseLong(id)).orElse(null);
    }
}
