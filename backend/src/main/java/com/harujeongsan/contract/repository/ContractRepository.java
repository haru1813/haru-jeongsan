package com.harujeongsan.contract.repository;

import com.harujeongsan.contract.domain.Contract;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractRepository extends JpaRepository<Contract, Long> {

    /** 가장 최근 계약서 한 줄 — findFirst + OrderBy...Desc */
    Optional<Contract> findFirstByEmployeeIdOrderByIdDesc(Long employeeId);

    boolean existsByEmployeeId(Long employeeId);
}
