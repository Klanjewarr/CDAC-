package com.hms.main.service;


import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.hms.main.entity.HMSEntity;
import com.hms.main.reposistory.HMSAuthRepository;
import com.hms.main.reposistory.HMSRepository;

@Service
public class HMSService {

	private final HMSAuthRepository authRepo;
	private final HMSRepository patientRepo;
	private final BCryptPasswordEncoder encoder;

	public HMSService(HMSAuthRepository authRepo, HMSRepository patientRepo, BCryptPasswordEncoder encoder) {
		this.authRepo = authRepo;
		this.patientRepo = patientRepo;
		this.encoder = encoder;
	}


	public HMSEntity getProfile(String email) {
		return patientRepo.findByAuthEmail(email);
	}

}
