package br.com.oluaProject.NewProject.dto;

import br.com.oluaProject.NewProject.entity.LeaveStatus;
import jakarta.validation.constraints.NotNull;

public record LeaveStatusUpdateDto(
        @NotNull LeaveStatus status
        ) {}
