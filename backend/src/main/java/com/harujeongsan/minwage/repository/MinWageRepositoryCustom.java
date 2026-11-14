package com.harujeongsan.minwage.repository;

import com.harujeongsan.minwage.domain.MinWage;
import java.util.List;

/** QueryDSL 로 직접 짜는 쿼리 목록 — 구현은 MinWageRepositoryCustomImpl */
public interface MinWageRepositoryCustom {

    /** fromYear 가 null 이면 전체, 있으면 그 연도 이후만. 최근 연도가 위로 */
    List<MinWage> search(Integer fromYear);
}
