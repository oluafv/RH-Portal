package br.com.oluaProject.NewProject.dto;

import br.com.oluaProject.NewProject.entity.LeaveRequest;
import br.com.oluaProject.NewProject.entity.LeaveStatus;

import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long empId,
        String employeeName,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        LeaveStatus status
) {

    public static LeaveRequestResponse toResponse(LeaveRequest req) {
        return new LeaveRequestResponse(req.getLeaveId(), req.getEmployee().getId(), req.getEmployee().getFullName(), req.getStartDate(), req.getEndDate(), req.getReason(), req.getStatus());
    }
}
