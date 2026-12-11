package com.test.spr.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.test.spr.model.User; 

@Controller
@RequestMapping("/register")
public class RegisterController {
@ModelAttribute
public void commonMessages(Model model) {
	System.out.println("Common Message set");
	model.addAttribute("msg1","Welcome to CDAC");
	model.addAttribute("msg2", "Best Place For up Skilling");
}
//@RequestMapping
@GetMapping("/")
public String showRegister(Model model) {
	return "register";
}
@PostMapping("/process")
public String processForm(@ModelAttribute User user) {
	return "success";
}

//@PostMapping("/process")
//public String processForm(
//		@RequestParm('name') String un,
//@RequestParm('email') String mail,
//@RequestParm('password') String pass,
// Model model){
// model.addAttribute("name", un);
// model.addAttribute("email",mail);
//return "success"
//}

}



