package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ApplianceMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository repository;
    @Mock
    private ApplianceInOrderRepository orderRowRepository;
    @Mock
    private ApplianceMapper mapper;
    @InjectMocks
    private ApplianceServiceImpl service;

    private final Appliance claw = new Appliance(1L, "Claw", Category.BIG, "CL-600", new Manufacturer(1L, "Samsung"),
            PowerType.ACCUMULATOR, "Cordless", "Vacuum cleaner", 600, new BigDecimal("249.99"));
    private final ApplianceResponseDTO clawDto = new ApplianceResponseDTO();

    @Test
    void getAllReturnsMappedAppliances() {
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(claw));
        when(mapper.toDTO(claw)).thenReturn(clawDto);

        assertThat(service.getAll()).containsExactly(clawDto);
    }

    @Test
    void searchPassesTrimmedKeywordAndPageable() {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("name"));
        when(repository.search("claw", pageable)).thenReturn(new PageImpl<>(List.of(claw), pageable, 1));
        when(mapper.toDTO(claw)).thenReturn(clawDto);

        Page<ApplianceResponseDTO> result = service.search("  claw ", pageable);

        assertThat(result.getContent()).containsExactly(clawDto);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void searchWithNullKeywordSearchesEverything() {
        Pageable pageable = PageRequest.of(0, 5);
        when(repository.search("", pageable)).thenReturn(Page.empty(pageable));

        assertThat(service.search(null, pageable)).isEmpty();
        verify(repository).search("", pageable);
    }

    @Test
    void getByIdReturnsDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(claw));
        when(mapper.toDTO(claw)).thenReturn(clawDto);

        assertThat(service.getById(1L)).isSameAs(clawDto);
    }

    @Test
    void getByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(9L))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.appliance");
    }

    @Test
    void getForEditReturnsFormData() {
        ApplianceRequestDTO form = new ApplianceRequestDTO();
        when(repository.findById(1L)).thenReturn(Optional.of(claw));
        when(mapper.toRequestDTO(claw)).thenReturn(form);

        assertThat(service.getForEdit(1L)).isSameAs(form);
    }

    @Test
    void createSavesMappedEntity() {
        ApplianceRequestDTO dto = new ApplianceRequestDTO();
        when(mapper.toEntity(dto)).thenReturn(claw);
        when(repository.save(claw)).thenReturn(claw);
        when(mapper.toDTO(claw)).thenReturn(clawDto);

        assertThat(service.create(dto)).isSameAs(clawDto);
    }

    @Test
    void updateCopiesFormOntoExistingEntity() {
        ApplianceRequestDTO dto = new ApplianceRequestDTO();
        when(repository.findById(1L)).thenReturn(Optional.of(claw));
        when(repository.save(claw)).thenReturn(claw);
        when(mapper.toDTO(claw)).thenReturn(clawDto);

        service.update(1L, dto);

        verify(mapper).updateEntity(dto, claw);
    }

    @Test
    void deleteRemovesApplianceThatIsNotOrdered() {
        when(repository.findById(1L)).thenReturn(Optional.of(claw));
        when(orderRowRepository.existsByApplianceId(1L)).thenReturn(false);

        service.deleteById(1L);

        verify(repository).delete(claw);
    }

    @Test
    void deleteIsRejectedWhenApplianceIsInAnOrder() {
        when(repository.findById(1L)).thenReturn(Optional.of(claw));
        when(orderRowRepository.existsByApplianceId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteById(1L)).isInstanceOf(EntityInUseException.class);
        verify(repository, never()).delete(any());
    }
}
