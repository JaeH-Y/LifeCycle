package com.lifecycle.life_cycle.common.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/main"})
    public String getMain() {
        return "home/index";
    }

    @GetMapping("/login")
    public String getLogin() {
        return "home/login";
    }
}
