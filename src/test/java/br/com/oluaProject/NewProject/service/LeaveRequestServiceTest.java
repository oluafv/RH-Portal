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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    LeaveRequestService leaveRequestService;

    private Employee criarFuncionario() {
        Employee emp = new Employee();
        emp.setId(1000L);
        emp.setFullName("Jiraya da Silva");
        return emp;
    }

    private LeaveRequest criarRequest(LeaveStatus status) {
        LeaveRequest request = new LeaveRequest();
        request.setLeaveId(1L);
        request.setEmployee(criarFuncionario());
        request.setStartDate(LocalDate.of(2026, 06, 05));
        request.setEndDate(LocalDate.of(2026, 07, 05));
        request.setReason("Ferias com familia");
        request.setStatus(status);
        return request;
    }

    @Test
    void deveCriarSolicitacaoComStatusPending() {

        LeaveRequestCreateDto dto = new LeaveRequestCreateDto(
                1000L, LocalDate.of(2026, 02,  04), LocalDate.of(2026, 03, 04), "Ferias com familia");


        when(employeeRepository.findById(1000L)).thenReturn(Optional.of(criarFuncionario()));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponse resp = leaveRequestService.createRequest(dto);

        ArgumentCaptor<LeaveRequest> captor = ArgumentCaptor.forClass(LeaveRequest.class);
        verify(leaveRequestRepository).save(captor.capture());
        assertEquals(LeaveStatus.PENDING, captor.getValue().getStatus());
    }

    @Test
    void deveLancarResourceNotFoundQuandoFuncionarioNaoExiste() {

        LeaveRequestCreateDto dto = new LeaveRequestCreateDto(
                999L, LocalDate.of(2026, 05, 04), LocalDate.of(2026, 06, 04), "Viagem");
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> leaveRequestService.createRequest(dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void deveLancarBusinessRuleExceptionQuandoDataFinalAntesDaInicial() {

        LeaveRequestCreateDto dto = new LeaveRequestCreateDto(1000L, LocalDate.of(2026, 06, 04), LocalDate.of(2026, 05, 04), "Viagem");
        when(employeeRepository.findById(1000L)).thenReturn(Optional.of(criarFuncionario()));

        assertThrows(BusinessRuleException.class,
                () -> leaveRequestService.createRequest(dto));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void deveAprovarSolicitacaoPendente() {

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(criarRequest(LeaveStatus.PENDING)));

        LeaveRequestResponse response = leaveRequestService.updateStatus(1L, LeaveStatus.APPROVED);

        assertEquals(LeaveStatus.APPROVED, response.status());
    }

    @Test
    void deveLancarExcecaoAoAlterarSolicitacaoAprovada() {

        LeaveRequestCreateDto dto = new LeaveRequestCreateDto(1L, LocalDate.of(2026, 06, 06), LocalDate.of(2026, 05 ,04), "Viagem");
        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(criarRequest(LeaveStatus.APPROVED)));


        assertThrows(BusinessRuleException.class,
                () -> leaveRequestService.updateStatus(1L, LeaveStatus.REJECTED));


        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void deveLancarNovaExcecaoQuandoNovoStatusForPending() {

        when(leaveRequestRepository.findById(1L)).thenReturn(Optional.of(criarRequest(LeaveStatus.PENDING)));

        assertThrows(BusinessRuleException.class,
                () -> leaveRequestService.updateStatus(1L, LeaveStatus.PENDING));

        verify(leaveRequestRepository, never()).save(any());
    }
}
