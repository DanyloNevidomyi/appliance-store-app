package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AddRowRequestDTO {

    @NotNull(message = "{validation.required}")
    private Long applianceId;

    @NotNull(message = "{validation.required}")
    @Min(value = 1, message = "{validation.quantity.range}")
    @Max(value = 1000, message = "{validation.quantity.range}")
    private Long numbers;

    @DecimalMin(value = "0.01", message = "{validation.price.positive}")
    private BigDecimal price;
}
