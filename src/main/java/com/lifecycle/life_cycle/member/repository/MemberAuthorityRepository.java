package com.lifecycle.life_cycle.member.repository;

import com.lifecycle.life_cycle.member.entity.MemberAuthority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MemberAuthorityRepository extends JpaRepository<MemberAuthority, Long> {

    List<MemberAuthority> findByMember_Id(Long memberId);
}
