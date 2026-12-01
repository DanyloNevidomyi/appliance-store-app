package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplianceRequestDTO {

    private Long id;

    @NotBlank(message = "{validation.name.required}")
    @Size(max = 100, message = "{validation.size.max}")
    private String name;

    @NotNull(message = "{validation.required}")
    private Category category;

    @NotBlank(message = "{validation.required}")
    @Size(max = 50, message = "{validation.size.max}")
    private String model;

    @NotNull(message = "{validation.required}")
    private Long manufacturerId;

    @NotNull(message = "{validation.required}")
    private PowerType powerType;

    @NotBlank(message = "{validation.required}")
    @Size(max = 255, message = "{validation.size.max}")
    private String characteristic;

    @NotBlank(message = "{validation.required}")
    @Size(max = 255, message = "{validation.size.max}")
    private String description;

    @NotNull(message = "{validation.required}")
    @Min(value = 1, message = "{validation.power.range}")
    @Max(value = 100000, message = "{validation.power.range}")
    private Integer power;

    @NotNull(message = "{validation.required}")
    @DecimalMin(value = "0.01", message = "{validation.price.positive}")
    @Digits(integer = 10, fraction = 2, message = "{validation.price.format}")
    private BigDecimal price;
}
