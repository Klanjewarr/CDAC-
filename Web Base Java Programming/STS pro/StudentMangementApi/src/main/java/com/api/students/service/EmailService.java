package com.api.students.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
	
	@Autowired
	JavaMailSender sender;
	
	public void sendWelcomeMessage(String to, String name) {
		SimpleMailMessage msg = new SimpleMailMessage();
		msg.setFrom("kanchankumar200312@gmail.com");
		msg.setTo(to);
		msg.setSubject("Student Management System");
		msg.setText("Welcome " + name + ",\nYou are successfully registered to\nStudent Management System\n\n"
				+ "Regards\nStudent Management team\nSoft Polynomials (I) Pvt Ltd");
		sender.send(msg);
	}

}
