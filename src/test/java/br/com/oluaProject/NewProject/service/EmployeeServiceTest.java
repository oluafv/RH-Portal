package br.com.oluaProject.NewProject.service;

import br.com.oluaProject.NewProject.dto.EmployeeRequest;
import br.com.oluaProject.NewProject.dto.EmployeeResponse;
import br.com.oluaProject.NewProject.entity.Department;
import br.com.oluaProject.NewProject.entity.Employee;
import br.com.oluaProject.NewProject.exception.DuplicateEmailException;
import br.com.oluaProject.NewProject.exception.ResourceNotFoundException;
import br.com.oluaProject.NewProject.repository.DepartmentRepository;
import br.com.oluaProject.NewProject.repository.EmployeeRepository;
import br.com.oluaProject.NewProject.repository.SalaryAuditLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    DepartmentRepository departmentRepository;

    @Mock
    SalaryAuditLogRepository salaryAuditLogRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void deveCriarFuncionarioComSucesso() {

        // Preparando os objetos e populando os mocks
        Department dept = new Department(10L, "Engenharia", "São Paulo");
        EmployeeRequest request = new EmployeeRequest(
                "Ana Silva", "ana@email.com", new BigDecimal("5000.00"), 10L
        );

        when(departmentRepository.findById(10L)).thenReturn(Optional.of(dept));
        when(employeeRepository.existsByEmail("ana@email.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Executa o metodo real
        EmployeeResponse resp = employeeService.create(request);

        // Valida o resultado e as interações
        assertNotNull(resp);
        assertEquals("Ana Silva", resp.fullName());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void deveLancarDuplicateEmailExceptionQuandoEmailJaExiste() {
        Department dept = new Department(10L, "RH", "Belo Horizonte");
        EmployeeRequest request = new EmployeeRequest(
                "Kelso Jun", "kelso@email.com", new BigDecimal("7800.50"), 10L
        );

        when(departmentRepository.findById(10L)).thenReturn(Optional.of(dept));
        when(employeeRepository.existsByEmail("kelso@email.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> {
            EmployeeResponse resp = employeeService.create(request);
        });
        verify(employeeRepository, never()).save(any());

    }

    @Test
    void deveLancarResourceNotFoundExceptionQuandoIdNaoExiste() {

        when(employeeRepository.findById(1000L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            employeeService.findById(1000L);
        });
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void deveDeletarFuncionarioQuandoIdExiste () {

        when(employeeRepository.existsById(1000L)).thenReturn(true);

        employeeService.delete(1000L);

        verify(employeeRepository, times(1)).deleteById(1000L);


    }
}
