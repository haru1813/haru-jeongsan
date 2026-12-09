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
import java.time.temporal.ChronoUnit;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 근로계약서 한 장. 한 직원에게 여러 줄이 쌓일 수 있고, 상태는 가장 최근 줄이 정한다.
 *   서명 전에 고치면 → 같은 줄을 고쳐 쓴다 (서명 안 한 내용은 효력이 없으니까)
 *   서명 후에 바뀌면 → 새 줄 = 변경 계약서 (서명한 계약서는 절대 고치지 않는다)
 */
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

    /** ContractTerms 를 JSON 으로 — 서명은 "이 문자열" 에 한다 */
    @Column(columnDefinition = "TEXT")
    private String terms;

    /** terms 의 SHA-256 — 서명 직전·열람 때마다 다시 계산해서 비교한다 */
    @Column(name = "terms_hash", columnDefinition = "CHAR(64)")
    private String termsHash;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @Column(name = "signed_at")
    private LocalDateTime signedAt;

    /** 링크 토큰의 SHA-256 (원문은 문자에만) */
    @Column(name = "link_token", columnDefinition = "CHAR(64)")
    private String linkToken;

    @Column(name = "link_expires_at")
    private LocalDateTime linkExpiresAt;

    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;

    /** 서명 증빙 — 직원이 직접 입력한 이름 · 접속 IP · 브라우저 */
    @Column(name = "signed_name", length = 50)
    private String signedName;

    @Column(name = "signed_ip", length = 45)
    private String signedIp;

    @Column(name = "signed_user_agent", length = 255)
    private String signedUserAgent;

    public Contract(Long businessId, Long employeeId, String terms, String termsHash,
                    LocalDateTime now, String linkTokenHash, LocalDateTime linkExpiresAt) {
        this.businessId = businessId;
        this.employeeId = employeeId;
        this.status = ContractStatus.SENT;
        rewrite(terms, termsHash, now, linkTokenHash, linkExpiresAt);
    }

    /**
     * 서명 전에 내용을 고쳐서 다시 보내기.
     * 링크도 새로 — ★예전 링크는 이 순간 죽는다★ (고치기 전 내용에 서명하는 일이 없게)
     */
    public void rewrite(String terms, String termsHash, LocalDateTime now,
                        String linkTokenHash, LocalDateTime linkExpiresAt) {
        if (status != ContractStatus.SENT) {
            throw new BusinessException(HttpStatus.CONFLICT, "서명한 계약서는 고칠 수 없어요. 변경 계약서를 새로 보내 주세요");
        }
        this.terms = terms;
        this.termsHash = termsHash;
        this.sentAt = toSeconds(now);
        this.linkToken = linkTokenHash;
        this.linkExpiresAt = linkExpiresAt;
        this.viewedAt = null; // 새 내용은 아직 아무도 안 봤다
    }

    public void sign(LocalDateTime now, String signedName, String ip, String userAgent) {
        if (status != ContractStatus.SENT) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 서명한 계약서예요");
        }
        this.status = ContractStatus.SIGNED;
        this.signedAt = toSeconds(now);
        this.signedName = signedName;
        this.signedIp = ip;
        this.signedUserAgent = userAgent == null ? null : userAgent.substring(0, Math.min(userAgent.length(), 255));
        markViewed(now);
    }

    public boolean hasTerms() {
        return terms != null;
    }

    public boolean isLinkExpired(LocalDateTime now) {
        return linkExpiresAt == null || now.isAfter(linkExpiresAt);
    }

    /** 처음 열었을 때만 기록 */
    public void markViewed(LocalDateTime now) {
        if (viewedAt == null) {
            viewedAt = toSeconds(now);
        }
    }

    /** DATETIME 은 초 단위 — 밀리초를 안 자르면 첫 응답과 다음 조회 값이 달라 보인다 (Payslip 과 같은 이유) */
    private static LocalDateTime toSeconds(LocalDateTime t) {
        return t.truncatedTo(ChronoUnit.SECONDS);
    }
}
