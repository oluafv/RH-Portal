package br.com.oluaProject.NewProject.controller;


import br.com.oluaProject.NewProject.dto.DepartmentResponse;
import br.com.oluaProject.NewProject.dto.DepartmentStatsResponse;
import br.com.oluaProject.NewProject.dto.RaiseRequest;
import br.com.oluaProject.NewProject.dto.RaiseResponse;
import br.com.oluaProject.NewProject.entity.Employee;
import br.com.oluaProject.NewProject.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping()
    public ResponseEntity<List<DepartmentResponse>> getDept() {
        List<DepartmentResponse> dept = departmentService.findAll();
        return ResponseEntity.ok(dept);

    }

    @GetMapping("/stats")
    public ResponseEntity<List<DepartmentStatsResponse>> getDeptStats() {
        List<DepartmentStatsResponse> dept = departmentService.getDepartment();
        return ResponseEntity.ok(dept);
    }

    @PostMapping("/{id}/raise")
    public ResponseEntity<RaiseResponse> applyRaise(@PathVariable Long id, @Valid @RequestBody RaiseRequest request) {
        RaiseResponse raiseResponse = departmentService.applyRaise(id, request.percent());
        return ResponseEntity.ok(raiseResponse);

    }


}
