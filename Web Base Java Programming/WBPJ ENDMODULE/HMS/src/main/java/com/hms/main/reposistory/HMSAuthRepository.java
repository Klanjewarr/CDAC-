package com.hms.main.reposistory;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hms.main.entity.HMSAuth;

public interface HMSAuthRepository extends JpaRepository<HMSAuth, Integer> {

	Optional<HMSAuth> findByEmail(String email);

	boolean existsByEmail(String email);
}
