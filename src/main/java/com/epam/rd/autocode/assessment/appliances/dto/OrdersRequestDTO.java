package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrdersRequestDTO {

    private Long id;

    @NotNull(message = "{validation.required}")
    private Long clientId;

    @NotNull(message = "{validation.required}")
    private Long employeeId;
}
