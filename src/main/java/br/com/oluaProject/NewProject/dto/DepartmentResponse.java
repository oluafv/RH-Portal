package br.com.oluaProject.NewProject.dto;

import br.com.oluaProject.NewProject.entity.Department;
import br.com.oluaProject.NewProject.entity.Employee;

public record DepartmentResponse(

        Long id,
        String deptName,
        String location

) {

    public static DepartmentResponse toResponse(Department dpt) {
        return new DepartmentResponse(dpt.getId(), dpt.getDeptName(), dpt.getLocation());

    }
}