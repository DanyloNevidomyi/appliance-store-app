package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerResponseDTO;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ManufacturerMapper {

    private final ModelMapper modelMapper;

    public Manufacturer toEntity(ManufacturerRequestDTO dto) {
        Manufacturer manufacturer = modelMapper.map(dto, Manufacturer.class);
        manufacturer.setId(null);
        return manufacturer;
    }

    public void updateEntity(ManufacturerRequestDTO dto, Manufacturer manufacturer) {
        manufacturer.setName(dto.getName());
    }

    public ManufacturerResponseDTO toDTO(Manufacturer manufacturer) {
        return modelMapper.map(manufacturer, ManufacturerResponseDTO.class);
    }

    public ManufacturerRequestDTO toRequestDTO(Manufacturer manufacturer) {
        return modelMapper.map(manufacturer, ManufacturerRequestDTO.class);
    }
}
