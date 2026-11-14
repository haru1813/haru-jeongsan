package com.harujeongsan.business.repository;

import static com.harujeongsan.business.domain.QBusiness.business;
import static com.harujeongsan.employee.domain.QEmployee.employee;
import static com.harujeongsan.owner.domain.QOwner.owner;
import static com.harujeongsan.payroll.domain.QPayslip.payslip;

import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.business.dto.AdminBusinessResponse;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * ★QueryDSL 이 진짜 빛나는 곳★ — 조인 + 서브쿼리 + 동적 조건 + 화면 모양(DTO)으로 바로 꺼내기.
 * 화면에 보여줄 "읽기 전용 조합" 이라 여러 테이블을 한 번에 읽는다. (값을 바꾸는 건 각 도메인 서비스가 한다)
 */
@RequiredArgsConstructor
public class BusinessRepositoryCustomImpl implements BusinessRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<AdminBusinessResponse> searchForAdmin(ApprovalStatus status, String keyword, String thisMonth) {
        return queryFactory
                .select(Projections.constructor(AdminBusinessResponse.class,
                        business.id,
                        business.name,
                        owner.name,
                        owner.phone,
                        business.size,
                        business.payday,
                        business.approvalStatus,
                        business.createdAt,
                        business.approvedAt,
                        business.rejectReason,
                        // 서브쿼리: 이 사업장의 직원 수
                        JPAExpressions.select(employee.count()).from(employee)
                                .where(employee.businessId.eq(business.id)),
                        // 서브쿼리: 이번 달 보낸 명세서 수
                        JPAExpressions.select(payslip.count()).from(payslip)
                                .where(payslip.businessId.eq(business.id), payslip.payMonth.eq(thisMonth))))
                .from(business)
                // 연관관계가 없어도 on 조건으로 조인할 수 있다
                .join(owner).on(owner.id.eq(business.ownerId))
                .where(statusEq(status), nameContains(keyword))
                .orderBy(order(status))
                .fetch();
    }

    private BooleanExpression statusEq(ApprovalStatus status) {
        return status == null ? null : business.approvalStatus.eq(status);
    }

    /** 사업장 이름 또는 사장님 이름에 포함 */
    private BooleanExpression nameContains(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return business.name.contains(keyword).or(owner.name.contains(keyword));
    }

    /** 승인 대기는 오래 기다린 순서대로, 나머지는 최근 신청부터 */
    private OrderSpecifier<?> order(ApprovalStatus status) {
        return status == ApprovalStatus.PENDING ? business.createdAt.asc() : business.createdAt.desc();
    }
}
