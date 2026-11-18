package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersRepository repository;
    private final ApplianceRepository applianceRepository;

    @Override
    public List<Orders> getAll() {
        return repository.findAll();
    }

    @Override
    public Orders getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    @Override
    public Orders save(Orders orders) {
        if (orders.getApproved() == null) {
            orders.setApproved(false);
        }
        return repository.save(orders);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public void setApproved(Long id, boolean approved) {
        Orders order = getById(id);
        order.setApproved(approved);
        repository.save(order);
    }

    @Override
    @Transactional
    public void addRow(Long orderId, Long applianceId, Long number, BigDecimal price) {
        Orders order = getById(orderId);
        Appliance appliance = applianceRepository.findById(applianceId)
                .orElseThrow(() -> new RuntimeException("Appliance not found: " + applianceId));

        OrderRow row = new OrderRow(null, appliance, number, price);

        if (order.getOrderRowSet() == null) {
            order.setOrderRowSet(new HashSet<>());
        }
        order.getOrderRowSet().add(row);
        repository.save(order);
    }
}
