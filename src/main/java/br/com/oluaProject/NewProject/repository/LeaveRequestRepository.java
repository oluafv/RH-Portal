package br.com.oluaProject.NewProject.repository;

import br.com.oluaProject.NewProject.entity.LeaveRequest;
import br.com.oluaProject.NewProject.entity.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {


    @Query("""
            SELECT l FROM LeaveRequest l
            WHERE (:status IS NULL OR l.status = :status)
            """)
    @EntityGraph(attributePaths = "employee")
    Page<LeaveRequest> findByStatus(@Param("status")LeaveStatus status, Pageable pageable);

}
