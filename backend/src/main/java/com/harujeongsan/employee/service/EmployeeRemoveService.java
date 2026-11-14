package com.harujeongsan.employee.service;

import com.harujeongsan.attendance.service.AttendanceService;
import com.harujeongsan.auth.service.TokenService;
import com.harujeongsan.contract.service.ContractService;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.global.security.Role;
import com.harujeongsan.payroll.service.PayrollService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 직원 삭제 — 여러 도메인을 한 트랜잭션으로 묶는 "조율자".
 * EmployeeService 에 넣으면 EmployeeService ↔ AttendanceService 가 서로를 부르는 순환이 생겨서 따로 뺐다.
 *
 * ★명세서·계약서가 있는 직원은 지우지 못한다★
 *   근로기준법상 임금대장·근로계약서는 3년 보존 의무가 있다. 지울 수 있는 건 "잘못 등록한 직원" 뿐이다.
 *   (퇴사 처리는 employee 에 퇴사일 칸을 추가해서 따로 만들 예정)
 */
@Service
@RequiredArgsConstructor
public class EmployeeRemoveService {

    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;
    private final ContractService contractService;
    private final PayrollService payrollService;
    private final TokenService tokenService;

    @Transactional
    public void remove(Long businessId, Long employeeId) {
        Employee employee = employeeService.getOwned(businessId, employeeId);

        if (payrollService.hasPayslip(employeeId) || contractService.hasContract(employeeId)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "명세서나 계약서가 있는 직원은 지울 수 없어요 (3년 보존 의무)");
        }

        attendanceService.deleteAllOf(employeeId);                        // FK 때문에 자식 먼저
        tokenService.revokeAll(new LoginUser(employeeId, Role.STAFF));    // 그 직원의 로그인도 끊는다
        employeeService.delete(employee);
    }
}
