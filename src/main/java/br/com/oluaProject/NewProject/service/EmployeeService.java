package br.com.oluaProject.NewProject.service;


import br.com.oluaProject.NewProject.dto.EmployeeRequest;
import br.com.oluaProject.NewProject.dto.EmployeeResponse;
import br.com.oluaProject.NewProject.dto.SalaryAuditLogResponse;
import br.com.oluaProject.NewProject.entity.Department;
import br.com.oluaProject.NewProject.entity.Employee;
import br.com.oluaProject.NewProject.entity.SalaryAuditLog;
import br.com.oluaProject.NewProject.exception.DuplicateEmailException;
import br.com.oluaProject.NewProject.exception.ResourceNotFoundException;
import br.com.oluaProject.NewProject.repository.DepartmentRepository;
import br.com.oluaProject.NewProject.repository.EmployeeRepository;
import br.com.oluaProject.NewProject.repository.SalaryAuditLogRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static br.com.oluaProject.NewProject.dto.EmployeeResponse.toResponse;

@Service
@AllArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final SalaryAuditLogRepository salaryAuditLogRepository;


    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(Long deptId) {
        List<Employee> listaEmployee;
        if (deptId != null) {
            listaEmployee = employeeRepository.findByDepartmentId(deptId);

        } else {
            listaEmployee = employeeRepository.findAll();

        }
        return listaEmployee
                .stream()
                .map(EmployeeResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new
                        ResourceNotFoundException("Funcionário não encontrado."));
        return toResponse(employee);

    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Department department = departmentRepository.findById(request.deptId())
                .orElseThrow(() -> new
                        ResourceNotFoundException("Departamento não encontrado.")
                );
        if(employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("Já existe um funcionário com esse email.");
        }
        Employee employee = new Employee();
        employee.setFullName(request.fullName());
        employee.setEmail(request.email());
        employee.setSalary(request.salary());
        employee.setHireDate(LocalDate.now());
        employee.setDepartment(department);
        Employee saved = employeeRepository.save(employee);
        return toResponse(saved);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new
                ResourceNotFoundException("Funcionário não encontrado")
        );
        Department department = departmentRepository.findById(request.deptId()).orElseThrow(() -> new
                ResourceNotFoundException("Departamento não encontrado.")
        );
        if (!employee.getEmail().equalsIgnoreCase(request.email()) && employeeRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException("Email já registrado");
        }
        employee.setFullName(request.fullName());
        employee.setSalary(request.salary());
        employee.setEmail(request.email());
        employee.setDepartment(department);
        Employee updated = employeeRepository.save(employee);
        return toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
        } else {
            throw new ResourceNotFoundException("Funcionário não encontrado.");
        }
    }

    @Transactional(readOnly = true)
    public List<SalaryAuditLogResponse> getSalaryHistory(Long empId) {
        if (!employeeRepository.existsById(empId)) {
            throw new ResourceNotFoundException("Funcionário não existe.");
        }
        return salaryAuditLogRepository.findByEmployeeIdOrderByChangedAtDesc(empId)
                .stream()
                .map(SalaryAuditLogResponse::toResponse)
                .toList();
    }

}
