package br.com.oluaProject.NewProject.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record EmployeeRequest(

        @NotBlank String fullName,
        @NotBlank @Email String email,
        @NotNull @Positive BigDecimal salary,
        @NotNull Long deptId

) {
}
