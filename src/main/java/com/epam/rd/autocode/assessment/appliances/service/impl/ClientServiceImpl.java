package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.EntityInUseException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.ClientMapper;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.security.Roles;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {

    private final ClientRepository repository;
    private final OrdersRepository ordersRepository;
    private final ClientMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public List<ClientResponseDTO> getAll() {
        return repository.findAll(Sort.by("name")).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    public ClientResponseDTO getById(Long id) {
        return mapper.toDTO(findEntity(id));
    }

    @Override
    public Optional<ClientResponseDTO> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(mapper::toDTO);
    }

    @Override
    public ClientRequestDTO getForEdit(Long id) {
        return mapper.toRequestDTO(findEntity(id));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Client created")
    public ClientResponseDTO create(ClientRequestDTO dto) {
        Client client = mapper.toEntity(dto);
        client.setPassword(passwordEncoder.encode(dto.getPassword()));
        return mapper.toDTO(repository.save(client));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Client updated")
    public ClientResponseDTO update(Long id, ClientRequestDTO dto) {
        Client client = findEntity(id);
        mapper.updateEntity(dto, client);
        if (StringUtils.hasText(dto.getPassword())) { // empty password on edit = keep the old one
            client.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return mapper.toDTO(repository.save(client));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Client deleted")
    public void deleteById(Long id) {
        Client client = findEntity(id);
        if (ordersRepository.existsByClientId(id)) {
            throw new EntityInUseException("error.client.inUse", client.getName());
        }
        repository.delete(client);
    }

    private Client findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.client", id));
    }
}
