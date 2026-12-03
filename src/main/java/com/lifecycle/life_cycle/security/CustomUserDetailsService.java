package com.lifecycle.life_cycle.security;

import com.lifecycle.life_cycle.common.exception.NotFoundMemberInfo;
import com.lifecycle.life_cycle.member.entity.Member;
import com.lifecycle.life_cycle.member.entity.MemberAuthority;
import com.lifecycle.life_cycle.member.entity.MemberProfile;
import com.lifecycle.life_cycle.member.repository.MemberRepository;
import com.lifecycle.life_cycle.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService implements UserDetailsService {
    private final MemberService memberService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // member 정보 확인
        Member member = memberService.getMemberByUsername(username);
        Long memberId = member.getId();

        // 부가 정보 확인
        List<MemberAuthority> authorities = memberService.getMemberAuthorityByMemberId(memberId);
        if(authorities.isEmpty()){
            throw new NotFoundMemberInfo("계정 정보가 손상되었을 수 있습니다.");
        }
        MemberProfile profile = memberService.getMemberProfileByMemberId(memberId);

        // 필요 정보 담기
        return new CustomUserDetails(member, profile, authorities);
    }
}
