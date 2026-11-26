package br.com.oluaProject.NewProject.dto;

import java.math.BigDecimal;

public interface DepartmentStatsProjection {

    Long getDeptId();
    String getDeptName();
    String getLocation();
    Long getEmployeeCount();
    BigDecimal getAvgSalary();




}
