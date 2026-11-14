package com.harujeongsan.attendance.repository;

import com.harujeongsan.attendance.domain.Attendance;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByIdAndBusinessId(Long id, Long businessId);

    Optional<Attendance> findByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);

    boolean existsByEmployeeIdAndWorkDate(Long employeeId, LocalDate workDate);

    /** Limit — 스프링 데이터 3.2 부터 "최대 몇 개" 를 파라미터로 넘길 수 있다 */
    List<Attendance> findByBusinessIdOrderByWorkDateDescClockInDesc(Long businessId, Limit limit);

    List<Attendance> findByEmployeeIdAndWorkDateBetween(Long employeeId, LocalDate from, LocalDate to);

    List<Attendance> findByBusinessIdAndWorkDateBetween(Long businessId, LocalDate from, LocalDate to);

    /** 한 번에 지우기 — deleteBy... 메서드 이름 방식은 한 줄씩 조회 후 지워서 느리다 */
    @Modifying
    @Query("delete from Attendance a where a.employeeId = :employeeId")
    void deleteAllByEmployeeId(Long employeeId);
}
