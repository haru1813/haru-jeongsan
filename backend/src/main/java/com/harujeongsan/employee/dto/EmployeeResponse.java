package com.harujeongsan.employee.dto;

import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.domain.PayType;
import java.time.LocalDate;

/** 사장님 화면 frontend/src/employee/types.ts 의 Employee 와 같은 모양 (id 만 문자열 → 숫자) */
public record EmployeeResponse(
        Long id,
        String name,
        String phone,
        PayType payType,
        Integer wage,
        Integer workDays,
        Integer workHours,
        LocalDate joinedOn,
        Boolean insured,
        ContractStatus contractStatus
) {

    public static EmployeeResponse of(Employee e, ContractStatus contractStatus) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getPhone(), e.getPayType(), e.getWage(),
                e.getWorkDays(), e.getWorkHours(), e.getJoinedOn(), e.getInsured(), contractStatus);
    }
}
