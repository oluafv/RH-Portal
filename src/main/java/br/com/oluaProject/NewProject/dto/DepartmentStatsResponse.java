package br.com.oluaProject.NewProject.dto;

import java.math.BigDecimal;

public record DepartmentStatsResponse(

        Long deptId,
        String deptName,
        String location,
        Long employeeCount,
        BigDecimal avgSalary

) {


    public static DepartmentStatsResponse toResponse(DepartmentStatsProjection p) {
        return new DepartmentStatsResponse(p.getDeptId(), p.getDeptName(), p.getLocation(), p.getEmployeeCount(), p.getAvgSalary());
    }
}
