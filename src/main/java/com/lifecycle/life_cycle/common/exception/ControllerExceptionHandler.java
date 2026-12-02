package com.lifecycle.life_cycle.common.exception;

import com.lifecycle.life_cycle.common.annotation.Annotations.PageAnnotation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice(annotations = PageAnnotation.class)
@Slf4j
public class ControllerExceptionHandler {

    @ExceptionHandler({NotFoundMemberInfo.class, UsernameNotFoundException.class})
    public ModelAndView handleLoginException(RuntimeException e) {
        ModelAndView mav = new ModelAndView("error/401");
        mav.setStatus(HttpStatus.UNAUTHORIZED);
        mav.addObject("message", e.getMessage());
        mav.addObject("errorCode", "LOGIN_REQUIRED");
        return mav;
    }
}
