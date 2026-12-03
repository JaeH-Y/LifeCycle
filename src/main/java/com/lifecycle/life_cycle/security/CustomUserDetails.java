package com.lifecycle.life_cycle.security;

import com.lifecycle.life_cycle.member.entity.Member;
import com.lifecycle.life_cycle.member.entity.MemberAuthority;
import com.lifecycle.life_cycle.member.entity.MemberProfile;
import lombok.Data;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Data
public class CustomUserDetails implements UserDetails {

    // Defaults
    private String username;
    private String password;
    List<SimpleGrantedAuthority> authorities;

    // Extras
    private String displayName;
    private Long memberId;
    private boolean isLocked;
    private boolean isSleeping;

    @Override
    public boolean isAccountNonLocked() {
        return !isLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() { return !isSleeping; }

    public CustomUserDetails(Member member, MemberProfile profile, List<MemberAuthority> authorities) {
        // Defaults
        this.username = member.getUsername();
        this.password = member.getPassword();
        this.authorities = authorities.stream()
                .map(auth -> new SimpleGrantedAuthority(auth.getAuthority().getAuthorityName().name()))
                .toList();

        // Extras
        this.memberId = member.getId();
        this.displayName = profile.getNickname();
        this.isLocked = authorities.getFirst().getAuthority().getAuthorityName().name().equals("BLOCKED");
        this.isSleeping = authorities.getFirst().getAuthority().getAuthorityName().name().equals("SLEEP");
    }
}
