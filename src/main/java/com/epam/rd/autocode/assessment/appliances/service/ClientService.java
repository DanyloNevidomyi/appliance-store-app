package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientResponseDTO;

import java.util.List;
import java.util.Optional;

public interface ClientService {

    List<ClientResponseDTO> getAll();

    ClientResponseDTO getById(Long id);

    Optional<ClientResponseDTO> findByEmail(String email);

    ClientRequestDTO getForEdit(Long id);

    ClientResponseDTO create(ClientRequestDTO dto);

    ClientResponseDTO update(Long id, ClientRequestDTO dto);

    void deleteById(Long id);
}
