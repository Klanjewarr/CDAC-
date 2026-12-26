package com.hms.main.reposistory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hms.main.entity.HMSEntity;

public interface HMSRepository extends JpaRepository<HMSEntity, Integer> {

	HMSEntity findByAuthEmail(String email);

}
