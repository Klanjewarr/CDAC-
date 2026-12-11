package com.dac.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class TestController {
    
    @RequestMapping("/test")
    public String welcome(Model model){
        model.addAttribute("name","Cdac");
        return "home";
    }

    @RequestMapping("/goodby")
    public String goodBy(){
        return "last";
    }
}