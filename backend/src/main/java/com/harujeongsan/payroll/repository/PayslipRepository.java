package com.harujeongsan.payroll.repository;

import com.harujeongsan.payroll.domain.Payslip;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {

    Optional<Payslip> findByEmployeeIdAndPayMonth(Long employeeId, String payMonth);

    List<Payslip> findByBusinessIdAndPayMonth(Long businessId, String payMonth);

    boolean existsByEmployeeId(Long employeeId);

    /** 링크 열람 — 받은 토큰을 해시해서 찾는다 */
    Optional<Payslip> findByLinkToken(String linkTokenHash);
}
