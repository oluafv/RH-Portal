package br.com.oluaProject.NewProject.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "salary_audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalaryAuditLog {

    @Id
    @Column(name = "audit_id", nullable = false)
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "audit_seq_gen")
    @SequenceGenerator(sequenceName = "audit_seq", name = "audit_seq_gen", allocationSize = 1)
    private long id;
    @Column(name = "old_salary", nullable = false, length = 120)
    private BigDecimal oldSalary;
    @Column(name = "new_salary", nullable = false, length = 120)
    private BigDecimal newSalary;
    @Column (name = "changed_at", nullable = false)
    private LocalDateTime changedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emp_id")
    private Employee employee;


}
