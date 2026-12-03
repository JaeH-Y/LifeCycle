package com.lifecycle.life_cycle.security;

import com.lifecycle.life_cycle.member.service.MemberService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public class CustomLoginFailureHandler implements AuthenticationFailureHandler {

    private final MemberService memberService;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {
        String username =  request.getParameter("username");
        String message = null;

        switch (exception) {
            case LockedException lockedException -> message = "관리자에 의해 정지 된 계정입니다.";
            case CredentialsExpiredException credentialsExpiredException -> message = "1년 이상 이용하지 않아 휴면계정으로 전환되었습니다.";
            case BadCredentialsException badCredentialsException -> message = "아이디 또는 비밀번호가 일치하지 않습니다.";
            default -> {
            }
        }

        String encodedMessage = URLEncoder.encode(!StringUtils.hasText(message) ? "로그인하지 못했습니다." : message,
                StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/login?error=" + encodedMessage);

    }
}
