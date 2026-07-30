package com.example.demo.repository;

import com.example.demo.domain.Member;
import com.example.demo.enums.RoleType;

import java.util.List;
public interface MemberRepository {

    void save(Member member);
    Member findById(Long id);
    List<Member> findAll();
    void remove(Long id);
    Member findByUserId(String userId);

    // 회원의 권한(RoleType)을 변경하고 변경된 회원을 반환한다.
    // 해당 id의 회원이 없으면 null을 반환한다.
    Member updateRole(Long id, RoleType roleType);
}
