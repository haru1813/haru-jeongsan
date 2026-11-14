package com.harujeongsan.contract.domain;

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

@Entity
@Table(name = "contract")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "VARCHAR(10)")
    private ContractStatus status;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @Column(name = "signed_at")
    private LocalDateTime signedAt;

    /** 서명 요청 = 줄 하나 생성 */
    public Contract(Long businessId, Long employeeId, LocalDateTime now) {
        this.businessId = businessId;
        this.employeeId = employeeId;
        this.status = ContractStatus.SENT;
        this.sentAt = now;
    }

    public void sign(LocalDateTime now) {
        if (status != ContractStatus.SENT) {
            throw new BusinessException(HttpStatus.CONFLICT, "서명할 계약서가 없어요");
        }
        this.status = ContractStatus.SIGNED;
        this.signedAt = now;
    }

    /** 아직 서명 전이면 다시 보내기 (알림톡 재발송) */
    public void resend(LocalDateTime now) {
        this.sentAt = now;
    }
}
