package br.com.oluaProject.NewProject.service;

import br.com.oluaProject.NewProject.dto.LeaveRequestCreateDto;
import br.com.oluaProject.NewProject.dto.LeaveRequestResponse;
import br.com.oluaProject.NewProject.entity.Employee;
import br.com.oluaProject.NewProject.entity.LeaveRequest;
import br.com.oluaProject.NewProject.entity.LeaveStatus;
import br.com.oluaProject.NewProject.exception.BusinessRuleException;
import br.com.oluaProject.NewProject.exception.ResourceNotFoundException;
import br.com.oluaProject.NewProject.repository.EmployeeRepository;
import br.com.oluaProject.NewProject.repository.LeaveRequestRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static br.com.oluaProject.NewProject.dto.LeaveRequestResponse.toResponse;

@Service
@AllArgsConstructor
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public LeaveRequestResponse createRequest (LeaveRequestCreateDto dto) {
        Employee emp = employeeRepository.findById(dto.empId()).orElseThrow( () -> new
        ResourceNotFoundException("Funcionário não encontrado."));

        if(dto.endDate().isBefore(dto.startDate())) {
                throw new BusinessRuleException("A data final não pode ser anterior à data inicial.");
        }

        LeaveRequest finalRequest = new LeaveRequest();
        finalRequest.setEmployee(emp);
        finalRequest.setStartDate(dto.startDate());
        finalRequest.setEndDate(dto.endDate());
        finalRequest.setReason(dto.reason());
        finalRequest.setStatus(LeaveStatus.PENDING);

        LeaveRequest saved = leaveRequestRepository.save(finalRequest);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<LeaveRequestResponse> findByStatus(LeaveStatus status, Pageable pageable) {
        return leaveRequestRepository.findByStatus(status, pageable)
                .map(LeaveRequestResponse::toResponse);

    }

    @Transactional
    public LeaveRequestResponse updateStatus(Long id, LeaveStatus newStatus) {
        LeaveRequest request = leaveRequestRepository.findById(id).orElseThrow(() -> new
                ResourceNotFoundException(("Não foi possível encontrar o pedido")));

        if (request.getStatus() != LeaveStatus.PENDING ) {
            throw new BusinessRuleException("Apenas solicitações pendentes podem ser aprovadas ou rejeitadas.");
        } else if (newStatus == LeaveStatus.PENDING) {
            throw new BusinessRuleException("O novo status deve ser APPROVED ou REJECTED");
        }

        request.setStatus(newStatus);
        leaveRequestRepository.save(request);

        return toResponse(request);


    }
}
