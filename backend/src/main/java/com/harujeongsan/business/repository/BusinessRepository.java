package com.harujeongsan.business.repository;

import com.harujeongsan.business.domain.Business;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessRepository extends JpaRepository<Business, Long>, BusinessRepositoryCustom {

    Optional<Business> findByOwnerId(Long ownerId);
}
