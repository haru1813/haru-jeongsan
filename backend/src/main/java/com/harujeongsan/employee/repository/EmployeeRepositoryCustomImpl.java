package com.harujeongsan.employee.repository;

import static com.harujeongsan.business.domain.QBusiness.business;
import static com.harujeongsan.contract.domain.QContract.contract;
import static com.harujeongsan.employee.domain.QEmployee.employee;

import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.contract.domain.QContract;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.querydsl.core.Tuple;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class EmployeeRepositoryCustomImpl implements EmployeeRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    /**
     * 직원마다 "가장 최근 계약서 한 줄" 만 붙이기.
     *   계약서를 그냥 조인하면 두 번 보낸 직원은 두 줄이 된다 → 서브쿼리로 최신 id(max) 만 골라 left join.
     *   left join 이라 계약서가 없는 직원도 나오고, 그때 status 는 null → NONE.
     * 직원 수만큼 쿼리를 따로 날리지 않고(N+1) 한 번에 가져온다.
     */
    @Override
    public List<EmployeeResponse> findWithContractStatus(Long businessId) {
        QContract latest = new QContract("latest"); // 같은 테이블을 서브쿼리에서 또 쓰려면 별칭이 필요하다

        List<Tuple> rows = queryFactory
                .select(employee, contract.status)
                .from(employee)
                .leftJoin(contract).on(contract.id.eq(
                        JPAExpressions.select(latest.id.max()).from(latest)
                                .where(latest.employeeId.eq(employee.id))))
                .where(employee.businessId.eq(businessId))
                .orderBy(employee.id.asc())
                .fetch();

        return rows.stream()
                .map(row -> {
                    ContractStatus status = row.get(contract.status);
                    return EmployeeResponse.of(row.get(employee), status == null ? ContractStatus.NONE : status);
                })
                .toList();
    }

    @Override
    public List<Employee> findLoginTargets(String phone) {
        return queryFactory
                .selectFrom(employee)
                .join(business).on(business.id.eq(employee.businessId))
                .where(employee.phone.eq(phone), business.approvalStatus.eq(ApprovalStatus.APPROVED))
                .fetch();
    }
}
