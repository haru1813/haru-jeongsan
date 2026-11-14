package com.harujeongsan.employee.service;

import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeRequest;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.employee.repository.EmployeeRepository;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.util.Phones;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 직원. 출퇴근·계약·급여 도메인이 이 서비스를 불러 "내 사업장 직원인지" 확인한다.
 * ※ 이 서비스는 위쪽 도메인(출퇴근·계약·급여)을 부르지 않는다 — 서로 부르면 순환 의존이 생긴다.
 *   직원 삭제처럼 여러 도메인을 건드리는 일은 EmployeeRemoveService 가 맡는다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public List<EmployeeResponse> listWithContractStatus(Long businessId) {
        return employeeRepository.findWithContractStatus(businessId);
    }

    public List<Employee> list(Long businessId) {
        return employeeRepository.findByBusinessIdOrderByIdAsc(businessId);
    }

    /** 내 사업장 직원만 — 남의 직원 id 를 넣으면 "없다" 고 답한다 (있다는 사실도 알려주지 않는다) */
    public Employee getOwned(Long businessId, Long employeeId) {
        return employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "직원을 찾을 수 없어요"));
    }

    /** 직원 본인 — 토큰의 employee id 로만 부른다 */
    public Employee get(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "직원 정보가 없어요. 사장님께 확인해 주세요"));
    }

    public List<Employee> findLoginTargets(String phone) {
        return employeeRepository.findLoginTargets(phone);
    }

    @Transactional
    public EmployeeResponse add(Long businessId, EmployeeRequest request) {
        String phone = Phones.normalize(request.phone());
        if (employeeRepository.existsByBusinessIdAndPhone(businessId, phone)) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 등록된 번호예요");
        }
        Employee employee = employeeRepository.save(Employee.builder()
                .businessId(businessId)
                .name(request.name().trim())
                .phone(phone)
                .payType(request.payType())
                .wage(request.wage())
                .workDays(request.workDays())
                .workHours(request.workHours())
                .joinedOn(request.joinedOn())
                .insured(request.insured())
                .build());
        return EmployeeResponse.of(employee, ContractStatus.NONE);
    }

    @Transactional
    public void delete(Employee employee) {
        employeeRepository.delete(employee);
    }
}
