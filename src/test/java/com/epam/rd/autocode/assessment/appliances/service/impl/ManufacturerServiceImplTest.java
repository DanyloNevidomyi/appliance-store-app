package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ManufacturerMapper;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

    @Mock
    private ManufacturerRepository repository;
    @Mock
    private ApplianceRepository applianceRepository;
    @Mock
    private ManufacturerMapper mapper;
    @InjectMocks
    private ManufacturerServiceImpl service;

    private final Manufacturer samsung = new Manufacturer(1L, "Samsung");
    private final ManufacturerResponseDTO samsungDto = new ManufacturerResponseDTO(1L, "Samsung");

    @Test
    void getAllReturnsMappedManufacturers() {
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(samsung));
        when(mapper.toDTO(samsung)).thenReturn(samsungDto);

        assertThat(service.getAll()).containsExactly(samsungDto);
    }

    @Test
    void getByIdReturnsDtoWhenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(samsung));
        when(mapper.toDTO(samsung)).thenReturn(samsungDto);

        assertThat(service.getById(1L)).isEqualTo(samsungDto);
    }

    @Test
    void getByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.manufacturer");
    }

    @Test
    void getForEditReturnsFormData() {
        ManufacturerRequestDTO form = new ManufacturerRequestDTO(1L, "Samsung");
        when(repository.findById(1L)).thenReturn(Optional.of(samsung));
        when(mapper.toRequestDTO(samsung)).thenReturn(form);

        assertThat(service.getForEdit(1L)).isSameAs(form);
    }

    @Test
    void createSavesNewManufacturer() {
        ManufacturerRequestDTO dto = new ManufacturerRequestDTO(null, "Bosch");
        Manufacturer newEntity = new Manufacturer(null, "Bosch");
        Manufacturer saved = new Manufacturer(8L, "Bosch");
        when(mapper.toEntity(dto)).thenReturn(newEntity);
        when(repository.save(newEntity)).thenReturn(saved);
        when(mapper.toDTO(saved)).thenReturn(new ManufacturerResponseDTO(8L, "Bosch"));

        ManufacturerResponseDTO result = service.create(dto);

        assertThat(result.getId()).isEqualTo(8L);
        assertThat(result.getName()).isEqualTo("Bosch");
    }

    @Test
    void updateChangesExistingManufacturer() {
        ManufacturerRequestDTO dto = new ManufacturerRequestDTO(1L, "Samsung Electronics");
        when(repository.findById(1L)).thenReturn(Optional.of(samsung));
        when(repository.save(samsung)).thenReturn(samsung);
        when(mapper.toDTO(samsung)).thenReturn(samsungDto);

        service.update(1L, dto);

        verify(mapper).updateEntity(dto, samsung);
        verify(repository).save(samsung);
    }

    @Test
    void updateThrowsNotFoundWhenMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(5L, new ManufacturerRequestDTO()))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void deleteRemovesUnusedManufacturer() {
        when(repository.findById(1L)).thenReturn(Optional.of(samsung));
        when(applianceRepository.existsByManufacturerId(1L)).thenReturn(false);

        service.deleteById(1L);

        verify(repository).delete(samsung);
    }

    @Test
    void deleteIsRejectedWhenAppliancesReferToManufacturer() {
        when(repository.findById(1L)).thenReturn(Optional.of(samsung));
        when(applianceRepository.existsByManufacturerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteById(1L))
                .isInstanceOf(EntityInUseException.class)
                .extracting("messageKey").isEqualTo("error.manufacturer.inUse");
        verify(repository, never()).delete(any());
    }
}
