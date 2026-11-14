package com.harujeongsan.payroll.repository;

import com.harujeongsan.payroll.domain.Payslip;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PayslipRepository extends JpaRepository<Payslip, Long> {

    Optional<Payslip> findByEmployeeIdAndPayMonth(Long employeeId, String payMonth);

    List<Payslip> findByBusinessIdAndPayMonth(Long businessId, String payMonth);

    boolean existsByEmployeeId(Long employeeId);
}
