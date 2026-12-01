package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ManufacturerRequestDTO {

    private Long id;

    @NotBlank(message = "{validation.name.required}")
    @Size(max = 100, message = "{validation.size.max}")
    private String name;
}
