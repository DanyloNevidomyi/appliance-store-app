package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.model.Orders;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {

    List<Orders> getAll();
    Orders getById(Long id);
    Orders save(Orders orders);
    void deleteById(Long id);
    void setApproved(Long id, boolean approved);
    void addRow(Long orderId, Long applianceId, Long number, BigDecimal price);
}
