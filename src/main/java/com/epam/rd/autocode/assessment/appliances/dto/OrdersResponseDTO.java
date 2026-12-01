package com.epam.rd.autocode.assessment.appliances.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdersResponseDTO {

    private Long id;
    private ClientResponseDTO client;
    private EmployeeResponseDTO employee;
    private boolean approved;
    private BigDecimal amount;
    private List<OrderRowResponseDTO> rows = new ArrayList<>();
}
