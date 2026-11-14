package com.harujeongsan.minwage.repository;

import com.harujeongsan.minwage.domain.MinWage;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 기본 CRUD(findById, save ...) 는 JpaRepository 가,
 * 직접 짜는 조회는 MinWageRepositoryCustom(QueryDSL) 이 맡는다. 쓰는 쪽은 이 인터페이스 하나만 알면 된다.
 */
public interface MinWageRepository extends JpaRepository<MinWage, Integer>, MinWageRepositoryCustom {
}
