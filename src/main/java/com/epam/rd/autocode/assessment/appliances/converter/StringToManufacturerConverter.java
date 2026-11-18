package com.epam.rd.autocode.assessment.appliances.converter;

import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StringToManufacturerConverter implements Converter<String, Manufacturer> {

    private final ManufacturerRepository repository;

    @Override
    public Manufacturer convert(String id) {
        return repository.findById(Long.parseLong(id)).orElse(null);
    }
}