package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.AddRowRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersResponseDTO;

import java.util.List;

public interface OrderService {

    List<OrdersResponseDTO> getAll();

    List<OrdersResponseDTO> getByClientEmail(String email);

    OrdersResponseDTO getById(Long id);

    OrdersResponseDTO create(OrdersRequestDTO dto);

    void deleteById(Long id);

    void setApproved(Long id, boolean approved);

    void addRow(Long orderId, AddRowRequestDTO dto);

    void removeRow(Long orderId, Long rowId);
}
