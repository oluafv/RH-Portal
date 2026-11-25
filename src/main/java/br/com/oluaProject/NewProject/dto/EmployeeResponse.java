package br.com.oluaProject.NewProject.dto;

import br.com.oluaProject.NewProject.entity.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(

        Long id,
        String fullName,
        String email,
        BigDecimal salary,
        LocalDate hireDate,
        Long deptId,
        String deptName

) {

    public static EmployeeResponse toResponse(Employee emp) {
        return new EmployeeResponse(emp.getId(), emp.getFullName(), emp.getEmail(), emp.getSalary(), emp.getHireDate(), emp.getDepartment().getId(), emp.getDepartment().getDeptName());

    }
}
