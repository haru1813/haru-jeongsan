package com.harujeongsan.owner.service;

import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.PasswordLogin;
import com.harujeongsan.global.util.Phones;
import com.harujeongsan.owner.domain.Owner;
import com.harujeongsan.owner.repository.OwnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordLogin passwordLogin;

    /** 회원가입 — 비밀번호는 여기서 BCrypt 해시로 바꾸고 원문은 버린다 */
    @Transactional
    public Owner join(String loginId, String rawPassword, String name, String phone) {
        String id = loginId.trim().toLowerCase();
        if (ownerRepository.existsByLoginId(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 쓰고 있는 아이디예요");
        }
        return ownerRepository.save(new Owner(id, passwordEncoder.encode(rawPassword), name.trim(), Phones.normalize(phone)));
    }

    /** 로그인 — 틀리면 실패 횟수가 저장돼야 하므로 업무 예외에서 롤백하지 않는다 */
    @Transactional(noRollbackFor = BusinessException.class)
    public Owner login(String loginId, String rawPassword) {
        Owner owner = ownerRepository.findByLoginId(loginId.trim().toLowerCase()).orElseThrow(PasswordLogin::notFound);
        passwordLogin.check(owner.getLoginAttempts(), owner.getPasswordHash(), rawPassword);
        return owner;
    }
}
