package com.harujeongsan.business.service;

import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.dto.AdminBusinessResponse;
import com.harujeongsan.business.dto.BusinessRegisterRequest;
import com.harujeongsan.business.dto.BusinessResponse;
import com.harujeongsan.business.dto.BusinessUpdateRequest;
import com.harujeongsan.business.repository.BusinessRepository;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.minwage.service.MinWageService;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final MinWageService minWageService;

    // ── 다른 도메인이 쓰는 것 ─────────────────────────────

    /**
     * ★사장님 API 는 전부 여기서 시작한다★ — 로그인한 사장님의 "승인된" 사업장.
     * 이 사업장의 id 로만 직원·출퇴근·급여를 조회하니, 남의 사업장 데이터는 애초에 닿지 않는다.
     */
    public Business approvedOf(Long ownerId) {
        Business business = businessRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new BusinessException(HttpStatus.FORBIDDEN, "사업장을 먼저 등록하세요"));
        if (!business.isApproved()) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "가입 승인 후 사용할 수 있어요");
        }
        return business;
    }

    public Business get(Long businessId) {
        return businessRepository.findById(businessId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "없는 사업장입니다"));
    }

    public boolean exists(Long ownerId) {
        return businessRepository.findByOwnerId(ownerId).isPresent();
    }

    // ── 사장님 ────────────────────────────────────────────

    /** 아직 등록 전이면 비어 있다 */
    public Optional<BusinessResponse> findMine(Long ownerId) {
        return businessRepository.findByOwnerId(ownerId).map(this::toResponse);
    }

    /** 처음 등록, 또는 반려된 뒤 다시 신청 */
    @Transactional
    public BusinessResponse register(Long ownerId, BusinessRegisterRequest request) {
        Business business = businessRepository.findByOwnerId(ownerId).orElse(null);
        if (business == null) {
            business = businessRepository.save(new Business(ownerId, request.name(), request.size(), request.payday()));
        } else {
            business.reapply(request.name(), request.size(), request.payday());
        }
        return toResponse(business);
    }

    @Transactional
    public BusinessResponse update(Long ownerId, BusinessUpdateRequest request) {
        Business business = approvedOf(ownerId);
        business.change(request.name(), request.size(), request.payday());
        return toResponse(business);
    }

    // ── 운영자 ────────────────────────────────────────────

    public List<AdminBusinessResponse> searchForAdmin(ApprovalStatus status, String keyword) {
        return businessRepository.searchForAdmin(status, keyword, YearMonth.now().toString());
    }

    @Transactional
    public void approve(Long businessId) {
        get(businessId).approve(LocalDateTime.now());
    }

    @Transactional
    public void reject(Long businessId, String reason) {
        get(businessId).reject(reason.trim());
    }

    private BusinessResponse toResponse(Business business) {
        return BusinessResponse.of(business, minWageService.hourlyWageOf(LocalDateTime.now().getYear()));
    }
}
