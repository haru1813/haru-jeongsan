package com.harujeongsan.owner.repository;

import com.harujeongsan.owner.domain.Owner;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Optional<Owner> findByLoginId(String loginId);

    boolean existsByLoginId(String loginId);
}
