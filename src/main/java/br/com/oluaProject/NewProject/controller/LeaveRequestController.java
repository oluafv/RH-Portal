package br.com.oluaProject.NewProject.controller;

import br.com.oluaProject.NewProject.dto.LeaveRequestCreateDto;
import br.com.oluaProject.NewProject.dto.LeaveRequestResponse;
import br.com.oluaProject.NewProject.dto.LeaveStatusUpdateDto;
import br.com.oluaProject.NewProject.entity.LeaveStatus;
import br.com.oluaProject.NewProject.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leaves")
@CrossOrigin("*")
@AllArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;


    @GetMapping
    public ResponseEntity<Page<LeaveRequestResponse>> getLeave(@RequestParam(required = false) LeaveStatus status, @PageableDefault(size = 5, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<LeaveRequestResponse> response = leaveRequestService.findByStatus(status, pageable);

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<LeaveRequestResponse> createLeave (@Valid @RequestBody LeaveRequestCreateDto response) {

        LeaveRequestResponse newLeave = leaveRequestService.createRequest(response);

        return ResponseEntity.status(HttpStatus.CREATED).body(newLeave);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<LeaveRequestResponse> updateLeave (@PathVariable Long id , @Valid @RequestBody LeaveStatusUpdateDto dto) {

        LeaveRequestResponse body = leaveRequestService.updateStatus(id, dto.status());

        return ResponseEntity.ok(body);
    }

}
