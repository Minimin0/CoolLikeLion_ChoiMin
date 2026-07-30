package com.example.demo.service;

import com.example.demo.domain.Member;
import com.example.demo.enums.RoleType;
import com.example.demo.exception.InvalidMemberIdException;
import com.example.demo.repository.MemberRepository;
import com.example.demo.security.JwtUtility;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Service는 실제 핵심 로직을 처리하는 계층이다.
// 비유하면 Controller가 주문을 받는 직원이고,
// Service는 그 주문을 실제로 처리하는 주방장이다.
//
// 예를 들어 회원가입 요청이 오면
// 비밀번호 암호화, 회원 저장 요청 같은 중요한 일을 여기서 처리한다.
@Service // 이 클래스가 Service 계층이라는 것을 Spring에게 알려준다.
@RequiredArgsConstructor // final로 선언된 필드들을 자동으로 생성자 주입해준다.
@Transactional(readOnly = true)
public class MemberService {

    // Repository는 DB 또는 파일 저장소에 접근하는 역할이다.
    // 비유하면 회원 정보가 들어있는 창고를 관리하는 창고 관리자이다.
    //
    // Service는 직접 창고를 뒤지지 않고,
    // Repository에게 "회원 저장해줘", "회원 찾아줘"라고 부탁한다.
    private final MemberRepository memberRepository;

    // JwtUtil은 로그인에 성공한 회원에게 발급할 토큰을 만드는 도구이다.
    //
    // 토큰 검증은 JwtAuthenticationFilter가 담당하므로
    // Service에서는 토큰을 만들 때만 사용한다.
    private final JwtUtility jwtUtil;

    // 회원가입 메서드
    // 사용자가 회원가입 정보를 보내면 Member 객체를 받아서 저장한다.
    //
    // 흐름:
    // 1. 사용자가 입력한 비밀번호를 암호화한다.
    // 2. 암호화된 비밀번호를 Member 객체에 다시 넣는다.
    // 3. Repository에게 회원 저장을 부탁한다.
    // 4. 저장된 회원의 id를 반환한다.
    @Transactional
    public Long signUp(Member member) {

        // 사용자가 입력한 비밀번호를 그대로 저장하면 위험하다.
        // 그래서 BCrypt를 사용해서 알아보기 어려운 암호문으로 바꾼다.
        //
        // 예: "1234" → "$2a$10$..." 같은 복잡한 문자열
        String hashedPassword = BCrypt.hashpw(member.getPassword(), BCrypt.gensalt());

        // 기존 비밀번호 대신 암호화된 비밀번호를 Member 객체에 저장한다.
        member.setPassword(hashedPassword);

        // Repository에게 회원 정보를 저장해달라고 부탁한다.
        // 실제 저장은 Repository가 담당한다.
        memberRepository.save(member);

        // 저장된 회원의 id를 반환한다.
        // 예: 회원가입 완료 후 1번 회원, 2번 회원 같은 번호를 알려준다.
        return member.getId();
    }

    // 인증된 사용자 식별자(userId)로 회원을 찾는 메서드
    // JwtAuthenticationFilter가 이미 토큰을 검증했으므로
    // Service는 토큰이 아니라 userId만 받아서 회원을 조회한다.
    //
    // 회원을 찾지 못하면 예외를 던져 Controller에서 별도 분기를 하지 않게 한다.
    public Member getByUserId(String userId) {
        Member member = memberRepository.findByUserId(userId);

        if (member == null) {
            throw new InvalidMemberIdException("존재하지 않는 회원입니다.");
        }

        return member;
    }

    // 회원 전체 조회 메서드
    // 저장되어 있는 모든 회원 목록을 가져온다.
    //
    // 비유하면 창고 관리자에게
    // "회원 정보 카드 전부 보여줘"라고 요청하는 것이다.
    public List<Member> findAll() {
        return memberRepository.findAll();
    }

    // 회원 단건 조회 메서드
    // memberId를 이용해서 회원 한 명만 찾는다.
    //
    // 비유하면 "3번 회원 정보 카드 가져와줘"라고 하는 것이다.
    public Member findById(Long memberId) {
        return memberRepository.findById(memberId);
    }

    // 회원 정보 수정 메서드
    // 인증된 사용자 식별자(userId)로 회원을 찾고
    // 이름과 비밀번호를 새 값으로 바꾼 뒤 수정된 회원을 반환한다.
    //
    // 흐름:
    // 1. userId로 기존 회원을 찾는다.
    // 2. 이름을 새 이름으로 바꾼다.
    // 3. 새 비밀번호가 있으면 암호화해서 바꾼다.
    // 4. 수정된 회원 정보를 다시 저장한다.
    @Transactional
    public Member update(String userId, String newName, String newPassword) {

        // 수정할 회원을 userId로 찾는다.
        // 다른 사람의 정보를 수정할 수 없도록, 수정 대상은 항상 요청한 본인이다.
        Member member = getByUserId(userId);

        // 회원 이름을 새 이름으로 바꾼다.
        member.setUsername(newName);

        // 새 비밀번호가 null이 아니고 빈 문자열도 아닐 때만 비밀번호를 변경한다.
        // 즉, 사용자가 새 비밀번호를 입력했을 때만 바꾸는 것이다.
        if (newPassword != null && !newPassword.isEmpty()) {

            // 새 비밀번호도 그대로 저장하면 위험하므로 암호화한다.
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());

            // 암호화된 새 비밀번호를 회원 정보에 저장한다.
            member.setPassword(hashedPassword);
        }

        // 수정된 회원 정보를 다시 저장한다.
        // Repository의 save는 id가 이미 있으면 기존 회원 정보를 덮어쓴다.
        memberRepository.save(member);

        // 수정 결과를 Controller가 바로 응답에 쓸 수 있도록 회원을 돌려준다.
        return member;
    }

    // 회원 삭제 메서드
    // 인증된 사용자 식별자(userId)로 회원을 찾아 삭제한다.
    @Transactional
    public void delete(String userId) {
        Member member = getByUserId(userId);
        memberRepository.remove(member.getId());
    }

    // 회원 권한 변경 메서드 (Role Update)
    // 관리자가 특정 회원의 권한을 MEMBER에서 ADMIN으로 바꿀 때 사용한다.
    //
    // 흐름:
    // Controller → Service → Repository → DB
    @Transactional
    public Member updateRole(Long memberId, RoleType roleType) {

        // Repository에게 권한 변경을 맡기고 변경된 회원을 받는다.
        Member member = memberRepository.updateRole(memberId, roleType);

        // 해당 id의 회원이 없으면 변경할 대상이 없으므로 예외를 던진다.
        if (member == null) {
            throw new InvalidMemberIdException("존재하지 않는 회원입니다. memberId: " + memberId);
        }

        // 권한이 변경된 회원을 반환해 결과를 확인할 수 있게 한다.
        //
        // 인가 판단에 쓰이는 권한은 요청마다 CustomUserDetailsService가 DB에서 다시 읽어오므로
        // 변경 즉시 적용된다. 다만 이미 발급된 JWT의 role claim은 옛 값 그대로 남아 있다.
        return member;
    }

    // 로그인 메서드
    // 사용자가 입력한 userId와 password가 맞는지 확인한다.
    //
    // 흐름:
    // 1. userId로 회원을 찾는다.
    // 2. 입력한 비밀번호와 저장된 암호화 비밀번호가 맞는지 검사한다.
    // 3. 맞으면 JWT 토큰을 만들어서 반환한다.
    // 4. 틀리면 에러 메시지를 반환한다.
    public String login(String userId, String password) {

        // 입력한 userId를 가진 회원을 찾는다.
        // 예: "hong123"이라는 아이디를 가진 회원 정보 카드를 찾는다.
        Member member = memberRepository.findByUserId(userId);

        // member != null
        // → 해당 아이디를 가진 회원이 존재하는지 확인한다.
        //
        // BCrypt.checkpw(password, member.getPassword())
        // → 사용자가 입력한 비밀번호와 저장된 암호화 비밀번호가 같은지 확인한다.
        //
        // 저장된 비밀번호는 암호화되어 있기 때문에
        // 단순히 password.equals(member.getPassword())로 비교하면 안 된다.
        if (member != null && BCrypt.checkpw(password, member.getPassword())) {

            // 로그인에 성공하면 JWT 토큰을 만든다.
            // 이 토큰은 "이 사용자는 로그인한 사람입니다"라는 입장권 같은 역할을 한다.
            // 토큰의 주체(userId)와 이름, 권한(RoleType)을 Payload에 담는다.
            String token = jwtUtil.generateJwt(member.getUserId(), member.getUsername(), member.getRoleType());

            // 만들어진 토큰을 반환한다.
            return token;
        }

        // 아이디가 없거나 비밀번호가 틀리면 안내 메시지를 반환한다.
        return "아이디와 비밀번호를 확인하세요";
    }

    // userId로 회원 조회 메서드
    // 로그인이나 중복 확인 등에서 사용할 수 있다.
    //
    // 비유하면 회원 번호가 아니라
    // 아이디 이름표를 보고 회원 정보 카드를 찾는 것이다.
    public Member findByUserId(String userId) {
        return memberRepository.findByUserId(userId);
    }
}