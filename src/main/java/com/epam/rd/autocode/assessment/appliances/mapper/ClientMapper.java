package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientResponseDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientMapper {

    private final ModelMapper modelMapper;

    public Client toEntity(ClientRequestDTO dto) {
        Client client = modelMapper.map(dto, Client.class);
        client.setId(null);
        client.setPassword(null);
        return client;
    }

    public void updateEntity(ClientRequestDTO dto, Client client) {
        client.setName(dto.getName());
        client.setEmail(dto.getEmail());
        client.setCard(dto.getCard());
    }

    public ClientResponseDTO toDTO(Client client) {
        return modelMapper.map(client, ClientResponseDTO.class);
    }

    public ClientRequestDTO toRequestDTO(Client client) {
        ClientRequestDTO dto = modelMapper.map(client, ClientRequestDTO.class);
        dto.setPassword(null);
        return dto;
    }
}
