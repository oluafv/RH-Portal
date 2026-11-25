package br.com.oluaProject.NewProject.controller;


import br.com.oluaProject.NewProject.dto.DepartmentResponse;
import br.com.oluaProject.NewProject.service.DepartmentService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*")
@AllArgsConstructor
public class DepartmentController {

    public final DepartmentService departmentService;

    @GetMapping()
    public ResponseEntity<List<DepartmentResponse>> getDept() {
        List<DepartmentResponse> dept = departmentService.findAll();
        return ResponseEntity.ok(dept);

    }
}
