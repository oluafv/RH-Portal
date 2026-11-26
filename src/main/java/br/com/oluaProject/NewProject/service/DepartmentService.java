package br.com.oluaProject.NewProject.service;

import br.com.oluaProject.NewProject.dto.DepartmentResponse;
import br.com.oluaProject.NewProject.dto.DepartmentStatsProjection;
import br.com.oluaProject.NewProject.dto.DepartmentStatsResponse;
import br.com.oluaProject.NewProject.dto.RaiseResponse;
import br.com.oluaProject.NewProject.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final JdbcTemplate jdbcTemplate;

    @Transactional(readOnly = true)
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll()
                .stream()
                .map(DepartmentResponse::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DepartmentStatsResponse> getDepartment() {
        return departmentRepository.findDepartmentStats()
                .stream()
                .map(DepartmentStatsResponse::toResponse)
                .toList();
    }

    @Transactional
    public RaiseResponse applyRaise(Long deptId, BigDecimal percent) {
        if(!departmentRepository.existsById(deptId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Departamento não encontrado.");
        } else {
            SimpleJdbcCall call = new SimpleJdbcCall(jdbcTemplate)
                    .withProcedureName("give_dept_raise");
            MapSqlParameterSource in = new MapSqlParameterSource()
                    .addValue("p_dept_id", deptId)
                    .addValue("p_percent", percent);
            Map<String, Object> out = call.execute(in);
            int rowsUpdated = ((Number) out.get("P_ROWS_UPDATED")).intValue();
            return new RaiseResponse(deptId, percent, rowsUpdated);
        }
    }



}


