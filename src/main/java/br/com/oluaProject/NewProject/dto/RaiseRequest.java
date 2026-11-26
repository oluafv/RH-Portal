package br.com.oluaProject.NewProject.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;


public record RaiseRequest(

        @NotNull
        @Positive
        BigDecimal percent

) {
}
