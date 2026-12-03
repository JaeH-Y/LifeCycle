package com.lifecycle.life_cycle.member.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AccountPageController {
    @GetMapping("/find-id")
    public String findId() {
        return "member/find-id";
    }

    @GetMapping("/find-password")
    public String findPassword() {
        return "member/find-password";
    }

    @GetMapping("/signup")
    public String signup() {
        return "member/signup";
    }

    // Replace these explicit unavailable responses when the account services are connected.
    @PostMapping({"/find-id", "/find-password", "/signup"})
    public String accountServiceUnavailable(jakarta.servlet.http.HttpServletRequest request,
                                             HttpServletResponse response, Model model) {
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        model.addAttribute("errorMessage", "아직 계정 서비스가 연결되지 않았어요. 잠시 후 다시 이용해 주세요.");
        return switch (request.getServletPath()) {
            case "/find-id" -> "member/find-id";
            case "/find-password" -> "member/find-password";
            default -> "member/signup";
        };
    }
}
