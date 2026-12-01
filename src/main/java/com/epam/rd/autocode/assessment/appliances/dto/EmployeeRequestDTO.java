package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.validation.OnCreate;
import com.epam.rd.autocode.assessment.appliances.validation.StrongPassword;
import com.epam.rd.autocode.assessment.appliances.validation.UniqueEmail;
import jakarta.validation.constraints.Email;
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
@UniqueEmail
public class EmployeeRequestDTO implements UserRequest {

    private Long id;

    @NotBlank(message = "{validation.name.required}")
    @Size(max = 100, message = "{validation.size.max}")
    private String name;

    @NotBlank(message = "{validation.email.required}")
    @Email(message = "{validation.email.invalid}")
    @Size(max = 100, message = "{validation.size.max}")
    private String email;

    @NotBlank(groups = OnCreate.class, message = "{validation.password.required}")
    @StrongPassword
    private String password;

    @NotBlank(message = "{validation.department.required}")
    @Size(max = 50, message = "{validation.size.max}")
    private String department;
}
