package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplianceMapper {

    private final ModelMapper modelMapper;
    private final ManufacturerRepository manufacturerRepository;

    public Appliance toEntity(ApplianceRequestDTO dto) {
        Appliance appliance = new Appliance();
        updateEntity(dto, appliance);
        return appliance;
    }

    public void updateEntity(ApplianceRequestDTO dto, Appliance appliance) {
        appliance.setName(dto.getName());
        appliance.setCategory(dto.getCategory());
        appliance.setModel(dto.getModel());
        appliance.setManufacturer(findManufacturer(dto.getManufacturerId()));
        appliance.setPowerType(dto.getPowerType());
        appliance.setCharacteristic(dto.getCharacteristic());
        appliance.setDescription(dto.getDescription());
        appliance.setPower(dto.getPower());
        appliance.setPrice(dto.getPrice());
    }

    public ApplianceResponseDTO toDTO(Appliance appliance) {
        return modelMapper.map(appliance, ApplianceResponseDTO.class);
    }

    public ApplianceRequestDTO toRequestDTO(Appliance appliance) {
        return new ApplianceRequestDTO(
                appliance.getId(),
                appliance.getName(),
                appliance.getCategory(),
                appliance.getModel(),
                appliance.getManufacturer() == null ? null : appliance.getManufacturer().getId(),
                appliance.getPowerType(),
                appliance.getCharacteristic(),
                appliance.getDescription(),
                appliance.getPower(),
                appliance.getPrice());
    }

    private Manufacturer findManufacturer(Long id) {
        return manufacturerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.manufacturer", id));
    }
}
