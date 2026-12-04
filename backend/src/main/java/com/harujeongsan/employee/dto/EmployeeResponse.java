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

    /**
     * 문자 링크로 여는 명세서용 — 로그인 없이 보이는 화면이라 전화번호는 가리고, 계약 상태는 싣지 않는다.
     * (링크가 다른 사람에게 전달돼도 드러나는 걸 줄인다)
     */
    public static EmployeeResponse forPayslipLink(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), maskPhone(e.getPhone()), e.getPayType(), e.getWage(),
                e.getWorkDays(), e.getWorkHours(), e.getJoinedOn(), e.getInsured(), null);
    }

    /** 01012345678 → 010-****-5678 */
    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 8) {
            return "***";
        }
        return phone.substring(0, 3) + "-****-" + phone.substring(phone.length() - 4);
    }
}
