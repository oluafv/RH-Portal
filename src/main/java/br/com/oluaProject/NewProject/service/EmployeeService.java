package br.com.oluaProject.NewProject.service;


import br.com.oluaProject.NewProject.dto.EmployeeRequest;
import br.com.oluaProject.NewProject.dto.EmployeeResponse;
import br.com.oluaProject.NewProject.entity.Department;
import br.com.oluaProject.NewProject.entity.Employee;
import br.com.oluaProject.NewProject.repository.DepartmentRepository;
import br.com.oluaProject.NewProject.repository.EmployeeRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static br.com.oluaProject.NewProject.dto.EmployeeResponse.toResponse;

@Service
@AllArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;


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

    @Transactional
    public EmployeeResponse findById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new
                        ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado."));
        return toResponse(employee);

    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Department department = departmentRepository.findById(request.deptId())
                .orElseThrow(() -> new
                        ResponseStatusException(HttpStatus.NOT_FOUND, "Departamento não encontrado.")
                );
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
                ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado")
        );
        Department department = departmentRepository.findById(request.deptId()).orElseThrow(() -> new
                ResponseStatusException(HttpStatus.NOT_FOUND, "Departamento não encontrado.")
        );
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
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Funcionário não encontrado.");
        }
    }


}
