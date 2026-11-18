package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Client;

import java.util.List;

public interface ClientService {

    List<Client> getAll();
    Client getById(Long id);
    Client save(Client client);
    void deleteById(Long id);
}
