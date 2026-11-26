package br.com.oluaProject.NewProject.dto;


import java.math.BigDecimal;

public record RaiseResponse(

        Long deptId,
        BigDecimal percent,
        Integer rowsUpdated

) {
}
