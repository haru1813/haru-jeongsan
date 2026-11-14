package com.harujeongsan.minwage.repository;

import static com.harujeongsan.minwage.domain.QMinWage.minWage;

import com.harujeongsan.minwage.domain.MinWage;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import lombok.RequiredArgsConstructor;

/**
 * 이름 규칙이 중요하다: 인터페이스 이름 + "Impl".
 * 이 규칙을 지키면 스프링 데이터가 알아서 MinWageRepository 에 이 구현을 붙여준다.
 */
@RequiredArgsConstructor
public class MinWageRepositoryCustomImpl implements MinWageRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<MinWage> search(Integer fromYear) {
        return queryFactory
                .selectFrom(minWage)          // QMinWage — 컴파일할 때 자동으로 만들어진 클래스
                .where(yearGoe(fromYear))
                .orderBy(minWage.year.desc())
                .fetch();
    }

    /** 조건이 없으면 null 을 돌려준다 → where 는 null 조건을 그냥 건너뛴다 (동적 쿼리의 핵심) */
    private BooleanExpression yearGoe(Integer fromYear) {
        return fromYear == null ? null : minWage.year.goe(fromYear); // goe = greater or equal (>=)
    }
}
