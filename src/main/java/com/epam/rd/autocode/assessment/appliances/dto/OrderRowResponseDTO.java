package com.epam.rd.autocode.assessment.appliances.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRowResponseDTO {

    private Long id;
    private ApplianceResponseDTO appliance;
    private Long number;
    private BigDecimal amount;
    private BigDecimal total;
}
