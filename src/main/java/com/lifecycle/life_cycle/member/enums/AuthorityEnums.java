package com.lifecycle.life_cycle.member.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuthorityEnums {
    ADMIN("관리자"),
    SUPERADMIN("최고관리자"),
    USER("일반 사용자"),
    SLEEP("휴면 계정"),
    BLOCKED("정지 된 사용자");

    private final String description;
}
