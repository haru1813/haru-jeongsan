package com.harujeongsan.business.domain;

import com.harujeongsan.global.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 사업장. 다른 테이블은 전부 business_id 를 갖고, 사장님 API 는 항상 "내 사업장" 조건으로만 조회한다.
 *
 * ※ 연관관계(@ManyToOne Owner)가 아니라 ID(ownerId)로만 들고 있다.
 *   도메인끼리 객체로 엮으면 지연 로딩·N+1 같은 문제가 따라온다. 필요한 건 ID 로 따로 조회한다.
 */
@Entity
@Table(name = "business")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", nullable = false)
    private Long ownerId;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(10)")
    private BusinessSize size;

    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer payday;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, columnDefinition = "VARCHAR(10)")
    private ApprovalStatus approvalStatus;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "reject_reason", length = 200)
    private String rejectReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Business(Long ownerId, String name, BusinessSize size, int payday) {
        this.ownerId = ownerId;
        change(name, size, payday);
        this.approvalStatus = ApprovalStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public void change(String name, BusinessSize size, int payday) {
        this.name = name;
        this.size = size;
        this.payday = payday;
    }

    /** 반려된 사장님이 고쳐서 다시 신청 — 대기 줄 맨 뒤로 */
    public void reapply(String name, BusinessSize size, int payday) {
        if (approvalStatus != ApprovalStatus.REJECTED) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 등록된 사업장이 있어요");
        }
        change(name, size, payday);
        this.approvalStatus = ApprovalStatus.PENDING;
        this.rejectReason = null;
        this.createdAt = LocalDateTime.now();
    }

    /** 승인·반려는 대기 중일 때만 — 두 번 누르거나 다른 운영자가 먼저 처리한 경우를 막는다 */
    public void approve(LocalDateTime now) {
        requirePending();
        this.approvalStatus = ApprovalStatus.APPROVED;
        this.approvedAt = now;
    }

    public void reject(String reason) {
        requirePending();
        this.approvalStatus = ApprovalStatus.REJECTED;
        this.rejectReason = reason;
    }

    public boolean isApproved() {
        return approvalStatus == ApprovalStatus.APPROVED;
    }

    private void requirePending() {
        if (approvalStatus != ApprovalStatus.PENDING) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 처리된 신청입니다");
        }
    }
}
