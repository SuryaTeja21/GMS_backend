package com.gms.backend.admin.customerAppointments.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateCustomerDto {

    @NotBlank(message = "Customer name is required")
    private String name;

    @NotBlank(message = "Vehicle is required")
    private String vehicle;

    @NotBlank(message = "Phone is required")
    private String phone;

    @Email(message = "Invalid email")
    private String email;
}