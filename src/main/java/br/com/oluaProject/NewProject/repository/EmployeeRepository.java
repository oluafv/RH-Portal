package br.com.oluaProject.NewProject.repository;

import br.com.oluaProject.NewProject.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.JpqlQueryBuilder;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {


    List<Employee> findByDepartmentId(Long deptId);
    boolean existsByEmail (String email);
    @EntityGraph(attributePaths = "department")
    @Query("""
    SELECT e FROM Employee e
    WHERE (:deptId IS NULL OR e.department.id = :deptId)
      AND (:search IS NULL
           OR LOWER(e.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
           OR LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%')))
""")
    Page<Employee> searchEmployees(
            @Param("deptId") Long deptId,
            @Param("search") String search,
            Pageable pageable
    );
}
