package com.test.spr.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class DemoController {

	@RequestMapping("/demo")
	public String demo(Model model) {
		model.addAttribute("org", "Cdac");
		model.addAttribute("inst", "Soft Polynomials");
		return "demo";
	}
	
	@RequestMapping("/help")
	public ModelAndView show() {
		ModelAndView mv = new ModelAndView();
		mv.addObject("msg", "We are always ready to help you");
		mv.setViewName("help");
		return mv;
	}
}
