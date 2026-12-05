package br.com.oluaProject.NewProject.controller;


import br.com.oluaProject.NewProject.dto.EmployeeRequest;
import br.com.oluaProject.NewProject.dto.EmployeeResponse;
import br.com.oluaProject.NewProject.dto.SalaryAuditLogResponse;
import br.com.oluaProject.NewProject.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/employees")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<Page<EmployeeResponse>> listAll(@RequestParam(required = false) Long deptId, @RequestParam(required = false) String search, @PageableDefault(size = 5, sort = "id") Pageable pageable) {

        Page<EmployeeResponse> response = employeeService.findAll(deptId, search, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> findById(@PathVariable Long id){

        EmployeeResponse employee = employeeService.findById(id);
        return ResponseEntity.ok(employee);
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request){
        EmployeeResponse employee = employeeService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(employee);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request  ){
        EmployeeResponse employee = employeeService.update(id, request);
        return ResponseEntity.ok(employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        employeeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/salary-history")
    public ResponseEntity<List<SalaryAuditLogResponse>> getSalaryLog(@PathVariable Long id){
        List<SalaryAuditLogResponse> log = employeeService.getSalaryHistory(id);
        return ResponseEntity.ok(log);
    }


}
