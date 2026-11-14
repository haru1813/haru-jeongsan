package com.harujeongsan.employee.repository;

import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeResponse;
import java.util.List;

public interface EmployeeRepositoryCustom {

    /** 직원 목록 + 각자의 최신 근로계약서 상태 (없으면 NONE) */
    List<EmployeeResponse> findWithContractStatus(Long businessId);

    /** 직원 로그인 — 이 번호로 등록된 직원 중 "승인된 사업장" 소속만 */
    List<Employee> findLoginTargets(String phone);
}
