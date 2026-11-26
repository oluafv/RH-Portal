package br.com.oluaProject.NewProject.repository;

import br.com.oluaProject.NewProject.dto.DepartmentStatsProjection;
import br.com.oluaProject.NewProject.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {


    @Query(value = """ 
            SELECT 
                d.dept_id AS deptId, 
                d.dept_name AS deptName, 
                d.location AS location, 
                COUNT(e.emp_id) AS employeeCount, 
                ROUND(NVL(AVG(e.salary), 0), 2) AS avgSalary 
            FROM departments d 
            LEFT JOIN employees e ON d.dept_id = e.dept_id 
            GROUP BY d.dept_id, d.dept_name, d.location 
            ORDER BY d.dept_id""",
            nativeQuery = true)
    List<DepartmentStatsProjection> findDepartmentStats();

}
