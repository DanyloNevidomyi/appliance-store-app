package com.epam.rd.autocode.assessment.appliances.converter;

import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StringToClientConverter implements Converter<String, Client> {

    private final ClientRepository repository;

    @Override
    public Client convert(String id) {
        if (id == null || id.isBlank()) return null;
        return repository.findById(Long.parseLong(id)).orElse(null);
    }
}
