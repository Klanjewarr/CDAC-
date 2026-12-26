package com.hms.main.controller;

import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.hms.main.service.HMSService;

@Controller
public class HMSController {

	private final HMSService service;

	public HMSController(HMSService service) {
		this.service = service;
	}

	@GetMapping("/")
	public String home(HttpServletRequest request) {
		if (request.isUserInRole("ADMIN"))
			return "redirect:/admin";
		if (request.isUserInRole("PATIENT"))
			return "redirect:/patient/profile";
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@GetMapping("/register")
	public String register() {
		return "register";
	}


	@GetMapping("/patient/profile")
	public String profile(Principal principal, Model model) {
		model.addAttribute("patient", service.getProfile(principal.getName()));
		return "profile";
	}

	@GetMapping("/admin")
	public String admin() {
		return "admin";
	}

}
