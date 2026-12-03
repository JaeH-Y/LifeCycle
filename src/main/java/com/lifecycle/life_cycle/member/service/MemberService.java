package com.lifecycle.life_cycle.member.service;

import com.lifecycle.life_cycle.common.exception.NotFoundMemberInfo;
import com.lifecycle.life_cycle.member.entity.Member;
import com.lifecycle.life_cycle.member.entity.MemberAuthority;
import com.lifecycle.life_cycle.member.entity.MemberProfile;
import com.lifecycle.life_cycle.member.repository.MemberAuthorityRepository;
import com.lifecycle.life_cycle.member.repository.MemberProfileRepository;
import com.lifecycle.life_cycle.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberService {
    private final MemberRepository memberRepository;
    private final MemberAuthorityRepository memberAuthorityRepository;
    private final MemberProfileRepository memberProfileRepository;

    public Member getMemberByUsername(String username) {
        return memberRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("존재하지 않는 계정입니다."));
    }

    public List<MemberAuthority> getMemberAuthorityByMemberId(Long memberId) {
        return memberAuthorityRepository.findByMember_Id(memberId);
    }

    public MemberProfile getMemberProfileByMemberId(Long memberId) {
        return memberProfileRepository.findByMember_Id(memberId).orElseThrow(() -> new NotFoundMemberInfo("계정 정보가 손상되었을 수 있습니다."));
    }
}
