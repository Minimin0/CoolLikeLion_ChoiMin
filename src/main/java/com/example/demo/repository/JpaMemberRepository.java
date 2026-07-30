package com.example.demo.repository;

import com.example.demo.domain.Member;
import com.example.demo.enums.RoleType;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

// JpaMemberRepository는 MemberRepository 인터페이스를 JPA 방식으로 구현한 클래스이다.
// 실제 DB에 회원 정보를 저장하고 조회하는 역할을 한다.
@Repository
@RequiredArgsConstructor
public class JpaMemberRepository implements MemberRepository {

    // EntityManager는 JPA에서 DB 작업을 직접 수행할 때 사용하는 도구이다.
    private final EntityManager em;

    // 회원 저장 메서드
    // 새 회원 Entity를 DB에 저장한다.
    @Override
    public void save(Member member) {em.persist(member);}

    // id로 회원 한 명을 조회한다.
    @Override
    public Member findById(Long id) {
        return em.find(Member.class, id);
    }

    // id로 회원을 찾아 삭제한다.
    @Override
    public void remove(Long id) {
        Member member = findById(id);
        em.remove(member);
    }

    // 전체 회원 목록을 조회한다.
    @Override
    public List<Member> findAll(){
        return em.createQuery("select m from Member m", Member.class)
        .getResultList();
    }

    // userId로 회원 한 명을 조회한다.
    // 로그인하거나 인증된 사용자 식별자로 회원을 찾을 때 사용한다.
    //
    // getSingleResult()는 결과가 없으면 NoResultException을 던지기 때문에
    // 없는 아이디로 로그인하는 경우까지 예외가 되어버린다.
    // 그래서 목록으로 받아 첫 번째 회원을 돌려주고, 없으면 null을 반환한다.
    @Override
    public Member findByUserId(String userId) {
        List<Member> members = em.createQuery("select m from Member m where m.userId = :userId", Member.class)
                .setParameter("userId",userId)
                .getResultList();

        if (members.isEmpty()) {
            return null;
        }

        return members.get(0);
    }

    // 회원의 권한을 변경한다.
    // 조회한 Member는 영속 상태이므로 setter로 값을 바꾸면
    // 트랜잭션이 끝날 때 변경 감지(Dirty Checking)로 UPDATE 쿼리가 실행된다.
    @Override
    public Member updateRole(Long id, RoleType roleType) {
        Member member = findById(id);

        if (member == null) {
            return null;
        }

        member.setRoleType(roleType);
        return member;
    }

}
