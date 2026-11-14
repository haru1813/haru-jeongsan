package com.harujeongsan.employee.repository;

import com.harujeongsan.employee.domain.Employee;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, EmployeeRepositoryCustom {

    /** ★IDOR 방지의 핵심★ — id 만으로 찾지 않고 "내 사업장의" 직원인지까지 같이 본다 */
    Optional<Employee> findByIdAndBusinessId(Long id, Long businessId);

    List<Employee> findByBusinessIdOrderByIdAsc(Long businessId);

    boolean existsByBusinessIdAndPhone(Long businessId, String phone);
}
