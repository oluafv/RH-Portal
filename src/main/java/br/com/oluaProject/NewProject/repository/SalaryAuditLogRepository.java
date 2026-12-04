package br.com.oluaProject.NewProject.repository;

import br.com.oluaProject.NewProject.entity.SalaryAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaryAuditLogRepository extends JpaRepository<SalaryAuditLog, Long> {

    List<SalaryAuditLog> findByEmployeeIdOrderByChangedAtDesc(Long empId);
}
