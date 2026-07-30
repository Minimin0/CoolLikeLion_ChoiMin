package com.example.demo.service;

import com.example.demo.domain.Member;
import com.example.demo.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

// CustomUserDetailsService는 JWT에서 꺼낸 사용자 식별값(userId)을 이용해
// 실제 회원을 조회하고, 회원의 권한을 Spring Security가 이해할 수 있는
// UserDetails로 변환하여 Authentication 생성에 필요한 정보를 제공한다.
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        Member member = memberRepository.findByUserId(userId);
        if (member == null) {
            throw new UsernameNotFoundException("해당 userId를 찾을수 없습니다: " + userId);
        }
        // DB의 RoleType 앞에 "ROLE_"를 붙여 Spring Security의 권한(GrantedAuthority)으로 변환
        // 예) MEMBER → ROLE_MEMBER (SecurityConfig의 .hasRole("MEMBER") 와 매칭)
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + member.getRoleType());
        return new User(member.getUserId(), member.getPassword(), List.of(authority));
    }
}
