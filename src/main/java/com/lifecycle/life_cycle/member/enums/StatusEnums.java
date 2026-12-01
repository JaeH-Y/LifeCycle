package com.lifecycle.life_cycle.member.enums;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StatusEnums {
    ACTIVE("활성화 회원"),
    INACTIVE("휴면 회원"),
    SUSPENDED("정지된 회원"),
    WITHDRAWN("탈퇴한 회원");

    private final String description;
}
