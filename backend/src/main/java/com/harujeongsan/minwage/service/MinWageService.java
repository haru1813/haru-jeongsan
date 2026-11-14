package com.harujeongsan.minwage.service;

import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.minwage.domain.MinWage;
import com.harujeongsan.minwage.dto.MinWageResponse;
import com.harujeongsan.minwage.repository.MinWageRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor // final 필드를 받는 생성자 → 스프링이 Repository 를 넣어준다
@Transactional(readOnly = true)
public class MinWageService {

    private final MinWageRepository minWageRepository;

    public List<MinWageResponse> list(Integer fromYear) {
        return minWageRepository.search(fromYear).stream()
                .map(MinWageResponse::from)
                .toList();
    }

    /** 그해 최저시급 — 운영자가 아직 안 넣었으면 null */
    public Integer hourlyWageOf(int year) {
        return minWageRepository.findById(year).map(MinWage::getHourlyWage).orElse(null);
    }

    /** 있는 연도면 고치고, 없는 연도면 추가한다 */
    @Transactional
    public MinWageResponse save(int year, int hourlyWage) {
        if (year < 2000 || year > 2100) {
            throw new BusinessException("연도를 확인하세요");
        }

        MinWage minWage = minWageRepository.findById(year).orElse(null);
        if (minWage == null) {
            minWage = minWageRepository.save(new MinWage(year, hourlyWage));
        } else {
            minWage.changeHourlyWage(hourlyWage); // save() 안 불러도 트랜잭션 끝날 때 UPDATE 된다 (변경 감지)
        }
        return MinWageResponse.from(minWage);
    }
}
