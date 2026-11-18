package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;

import java.util.List;

public interface ApplianceService {

    List<Appliance> getAll();
    Appliance getById(Long id);
    Appliance save(Appliance appliance);
    void deleteById(Long id);
}
