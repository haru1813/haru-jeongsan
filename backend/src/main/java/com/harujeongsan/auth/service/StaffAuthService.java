package com.harujeongsan.auth.service;

import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.global.security.Role;
import com.harujeongsan.global.util.Phones;
import com.harujeongsan.verification.service.VerificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 직원 로그인 — 가입 없이 "사장님이 등록한 번호 + 인증번호" 로만 들어온다 */
@Service
@RequiredArgsConstructor
public class StaffAuthService {

    private final EmployeeService employeeService;
    private final VerificationService verificationService;
    private final TokenService tokenService;

    /** 등록된 번호에만 문자를 보낸다 — 아무 번호로나 문자를 보내는 통로가 되지 않게 */
    @Transactional
    public void sendCode(String rawPhone) {
        String phone = Phones.normalize(rawPhone);
        findTarget(phone);
        verificationService.send(phone);
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public IssuedTokens verify(String rawPhone, String code) {
        String phone = Phones.normalize(rawPhone);
        verificationService.verify(phone, code); // 틀리면 여기서 401
        Employee employee = findTarget(phone);
        return tokenService.issue(new LoginUser(employee.getId(), Role.STAFF));
    }

    /**
     * 같은 번호가 두 사업장에 등록돼 있으면 어느 쪽인지 알 수 없다.
     * TODO 알림톡 링크에 사업장 정보를 실어 보내서 고르게 한다 — 지금은 안내만
     */
    private Employee findTarget(String phone) {
        List<Employee> targets = employeeService.findLoginTargets(phone);
        if (targets.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "등록된 번호가 아니에요. 사장님께 확인해 주세요");
        }
        if (targets.size() > 1) {
            throw new BusinessException(HttpStatus.CONFLICT, "근무지가 여러 곳이에요. 알림톡 링크로 들어와 주세요");
        }
        return targets.getFirst();
    }
}
