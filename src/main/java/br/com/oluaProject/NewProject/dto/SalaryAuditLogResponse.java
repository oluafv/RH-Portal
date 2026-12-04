package br.com.oluaProject.NewProject.dto;

import br.com.oluaProject.NewProject.entity.SalaryAuditLog;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SalaryAuditLogResponse(

        Long id,
        BigDecimal oldSalary,
        BigDecimal newSalary,
        LocalDateTime changedAt
) {

    public static SalaryAuditLogResponse toResponse(SalaryAuditLog slr) {
        return new SalaryAuditLogResponse(slr.getId(), slr.getOldSalary(), slr.getNewSalary(), slr.getChangedAt());
    }
}
