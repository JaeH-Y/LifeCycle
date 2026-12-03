package com.lifecycle.life_cycle.common.controller;

import com.lifecycle.life_cycle.common.annotation.Annotations.PageAnnotation;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice(annotations = PageAnnotation.class)
public class HeaderControllerAdvice {
}
