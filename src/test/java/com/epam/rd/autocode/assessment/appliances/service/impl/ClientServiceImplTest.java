package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository repository;
    @Mock
    private OrdersRepository ordersRepository;
    @Mock
    private ClientMapper mapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private ClientServiceImpl service;

    private final Client mercury = new Client(1L, "Mercury", "mercury@gmail.com", "OLD_HASH", "5326-1111");
    private final ClientResponseDTO mercuryDto = new ClientResponseDTO(1L, "Mercury", "mercury@gmail.com", "5326-1111");

    @Test
    void getAllReturnsMappedClients() {
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(mercury));
        when(mapper.toDTO(mercury)).thenReturn(mercuryDto);

        assertThat(service.getAll()).containsExactly(mercuryDto);
    }

    @Test
    void getByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.client");
    }

    @Test
    void getByIdReturnsDto() {
        when(repository.findById(1L)).thenReturn(Optional.of(mercury));
        when(mapper.toDTO(mercury)).thenReturn(mercuryDto);

        assertThat(service.getById(1L)).isEqualTo(mercuryDto);
    }

    @Test
    void findByEmailReturnsClientIfPresent() {
        when(repository.findByEmailIgnoreCase("mercury@gmail.com")).thenReturn(Optional.of(mercury));
        when(mapper.toDTO(mercury)).thenReturn(mercuryDto);

        assertThat(service.findByEmail("mercury@gmail.com")).contains(mercuryDto);
    }

    @Test
    void getForEditReturnsFormData() {
        ClientRequestDTO form = new ClientRequestDTO(1L, "Mercury", "mercury@gmail.com", null, "5326-1111");
        when(repository.findById(1L)).thenReturn(Optional.of(mercury));
        when(mapper.toRequestDTO(mercury)).thenReturn(form);

        assertThat(service.getForEdit(1L)).isSameAs(form);
    }

    @Test
    void createStoresOnlyTheBcryptHashOfThePassword() {
        ClientRequestDTO dto = new ClientRequestDTO(null, "Pluto", "pluto@gmail.com", "Strong123!", "1111-2222");
        Client entity = new Client(null, "Pluto", "pluto@gmail.com", null, "1111-2222");
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(passwordEncoder.encode("Strong123!")).thenReturn("BCRYPT_HASH");
        when(repository.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toDTO(any(Client.class))).thenReturn(new ClientResponseDTO());

        service.create(dto);

        ArgumentCaptor<Client> saved = ArgumentCaptor.forClass(Client.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getPassword()).isEqualTo("BCRYPT_HASH");
    }

    @Test
    void updateWithEmptyPasswordKeepsTheOldHash() {
        ClientRequestDTO dto = new ClientRequestDTO(1L, "Mercury 2", "mercury@gmail.com", "", "5326-1111");
        when(repository.findById(1L)).thenReturn(Optional.of(mercury));
        when(repository.save(mercury)).thenReturn(mercury);
        when(mapper.toDTO(mercury)).thenReturn(mercuryDto);

        service.update(1L, dto);

        verify(mapper).updateEntity(dto, mercury);
        verify(passwordEncoder, never()).encode(anyString());
        assertThat(mercury.getPassword()).isEqualTo("OLD_HASH");
    }

    @Test
    void updateWithNewPasswordStoresNewHash() {
        ClientRequestDTO dto = new ClientRequestDTO(1L, "Mercury", "mercury@gmail.com", "NewPass123!", "5326-1111");
        when(repository.findById(1L)).thenReturn(Optional.of(mercury));
        when(passwordEncoder.encode("NewPass123!")).thenReturn("NEW_HASH");
        when(repository.save(mercury)).thenReturn(mercury);
        when(mapper.toDTO(mercury)).thenReturn(mercuryDto);

        service.update(1L, dto);

        assertThat(mercury.getPassword()).isEqualTo("NEW_HASH");
    }

    @Test
    void deleteRemovesClientWithoutOrders() {
        when(repository.findById(1L)).thenReturn(Optional.of(mercury));
        when(ordersRepository.existsByClientId(1L)).thenReturn(false);

        service.deleteById(1L);

        verify(repository).delete(mercury);
    }

    @Test
    void deleteIsRejectedWhenClientHasOrders() {
        when(repository.findById(1L)).thenReturn(Optional.of(mercury));
        when(ordersRepository.existsByClientId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteById(1L)).isInstanceOf(EntityInUseException.class);
        verify(repository, never()).delete(any());
    }
}
