package com.example.demo.controller;

import com.example.demo.DTO.MemberDTO;
import com.example.demo.domain.Member;
import com.example.demo.service.MemberService;
import com.example.demo.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

// Controller는 사용자의 요청을 가장 먼저 받는 곳이다.
// 비유하면 식당에서 손님의 주문을 받는 직원이다.
//
// 손님이 회원가입, 로그인, 회원조회, 수정, 삭제 요청을 보내면
// Controller가 먼저 받고, 실제 처리는 Service에게 맡긴다.
@RestController
@RequiredArgsConstructor // final 필드에 대한 생성자를 자동으로 생성해준다. 즉, 필요한 객체를 Spring이 넣어준다.
@RequestMapping("/api") // 이 Controller의 모든 주소 앞에는 /api가 붙는다.
public class MemberController {

    // MemberService는 실제 회원 기능을 처리하는 주방장 역할이다.
    // Controller는 직접 회원가입이나 로그인을 처리하지 않고 Service에게 맡긴다.
    private final MemberService memberService;

    // JwtUtil은 JWT 토큰을 검사하는 도구이다.
    // 비유하면 로그인한 손님이 들고 온 입장권이 진짜인지 확인하는 역할이다.
    private final JwtUtil jwtUtil;

    // 1. 회원가입 API
    // HTTP Method: POST
    // URL: /api/members
    //
    // 사용자가 회원가입 정보를 JSON으로 보내면,
    // Controller가 그 정보를 받아서 Member 객체로 바꾼 뒤 Service에게 넘긴다.
    //
    // 요청 흐름:
    // 사용자 → Controller → Service → Repository → 저장소
    @PostMapping("/members")
    public MemberDTO.Response.Result<Long> saveMember(@RequestBody MemberDTO.Request.Create request) {

        // @RequestBody는 사용자가 보낸 JSON 데이터를 Java 객체로 바꿔준다.
        // 이때 Jackson이라는 도구가 JSON → Java 객체 변환을 도와준다.
        //
        // 예:
        // {
        //   "userId": "hong123",
        //   "password": "1234",
        //   "username": "홍길동"
        // }
        //
        // 위 JSON이 MemberDTO.Request.Create 객체에 담긴다.

        // DTO에서 Domain 객체로 변환한다.
        // DTO는 손님이 적어온 회원가입 주문서이고,
        // Member는 실제 저장할 회원 정보 카드이다.
        Member member = new Member();

        // 회원가입 주문서에 적힌 userId를 Member 정보 카드에 옮겨 적는다.
        member.setUserId(request.getUserId());

        // 회원가입 주문서에 적힌 password를 Member 정보 카드에 옮겨 적는다.
        // 실제 암호화는 Service에서 처리한다.
        member.setPassword(request.getPassword());

        // 회원가입 주문서에 적힌 username을 Member 정보 카드에 옮겨 적는다.
        member.setUsername(request.getUsername());

        // Service에게 회원가입 처리를 맡긴다.
        // Service에서는 비밀번호 암호화 후 Repository에 저장한다.
        Long id = memberService.signUp(member);

        // 회원가입이 끝나면 저장된 회원 id를 Result 포장지에 담아서 반환한다.
        return new MemberDTO.Response.Result<>(id);
    }

    // 2. 로그인 API
    // HTTP Method: POST
    // URL: /api/login
    //
    // 사용자가 아이디와 비밀번호를 보내면
    // Service가 맞는지 확인하고, 성공하면 JWT 토큰을 만들어준다.
    @PostMapping("/login")
    public MemberDTO.Response.Result<String> login(
            @RequestBody MemberDTO.Request.Login request
    ) {
        // 로그인 요청 DTO에서 userId와 password를 꺼내서 Service에게 전달한다.
        // Controller는 비밀번호가 맞는지 직접 검사하지 않는다.
        // 실제 검사는 Service에서 한다.
        String token = memberService.login(
                request.getUserId(),
                request.getPassword()
        );

        // 로그인 성공 시 token이 들어가고,
        // 실패 시 "아이디와 비밀번호를 확인하세요" 메시지가 들어간다.
        return new MemberDTO.Response.Result<>(token);
    }

    // 3. 전체 회원 조회 API
    // HTTP Method: GET
    // URL: /api/members
    //
    // 저장된 모든 회원 목록을 조회한다.
    // 단, 비밀번호는 응답으로 보내면 위험하므로 제외하고 보낸다.
    @GetMapping("/members")
    public MemberDTO.Response.Result<List<MemberDTO.Response.Member>> findAllMembers() {

        // Service에게 전체 회원 목록을 가져와 달라고 요청한다.
        // 결과는 DB 저장용 객체인 Member 리스트이다.
        List<Member> findMembers = memberService.findAll();

        // Member Entity 목록을 Response DTO 목록으로 변환한다.
        //
        // 왜 변환할까?
        // Member Entity에는 password도 들어있다.
        // 그런데 비밀번호는 사용자에게 다시 보여주면 안 되는 중요한 정보이다.
        // 그래서 id, userId, username만 담은 DTO로 바꿔서 응답한다.
        List<MemberDTO.Response.Member> collect = findMembers.stream()
                .map(member -> new MemberDTO.Response.Member(
                        member.getId(),
                        member.getUserId(),
                        member.getUsername()
                ))
                .collect(Collectors.toList());

        // 변환된 회원 목록을 Result 포장지에 담아서 반환한다.
        return new MemberDTO.Response.Result<>(collect);
    }

    // 4. 회원 정보 수정 API
    // HTTP Method: PUT
    // URL: /api/members
    //
    // 로그인한 사용자가 자신의 이름이나 비밀번호를 수정할 때 사용한다.
    //
    // 이 API는 Authorization 헤더에 담긴 JWT 토큰을 보고
    // "누가 수정 요청을 보냈는지" 확인한다.
    @PutMapping("/members")
    public MemberDTO.Response.Result<?> updateMember(
            @RequestBody MemberDTO.Request.Update request,
            @RequestHeader("Authorization") String token
    ) {
        // @RequestBody는 수정할 username, password를 받는다.
        // @RequestHeader("Authorization")는 요청 헤더에 담긴 토큰을 받는다.

        // 먼저 토큰이 유효한지 검사한다.
        // 비유하면 손님이 들고 온 입장권이 진짜인지 확인하는 과정이다.
        if (!jwtUtil.validateJwt(token)) {

            // 토큰이 잘못되었으면 수정하지 않고 에러 메시지를 반환한다.
            return new MemberDTO.Response.Result<>("유효한 토큰이 아닙니다.");
        }

        // 토큰이 유효하다면,
        // 토큰 안에 들어있는 userId를 이용해 현재 로그인한 회원을 찾고,
        // 그 회원의 id를 꺼낸다.
        //
        // 즉, "이 토큰의 주인이 누구인지" 찾는 과정이다.
        Long id = memberService.tokenToMember(token).getId();

        // Service에게 회원 정보 수정을 맡긴다.
        // Controller는 직접 수정하지 않고,
        // Service가 기존 회원을 찾고 이름/비밀번호를 바꾼다.
        memberService.update(
                id,
                request.getUsername(),
                request.getPassword()
        );

        // 수정이 끝난 뒤, 수정된 회원 정보를 다시 조회한다.
        Member findMember = memberService.findById(id);

        // 수정된 회원 정보를 Response DTO로 바꿔서 반환한다.
        // 이때도 비밀번호는 응답에 포함하지 않는다.
        return new MemberDTO.Response.Result<>(
                new MemberDTO.Response.Member(
                        findMember.getId(),
                        findMember.getUserId(),
                        findMember.getUsername()
                )
        );
    }

    // 5. 회원 삭제 API
    // HTTP Method: DELETE
    // URL: /api/members
    //
    // 로그인한 사용자가 자신의 회원 정보를 삭제할 때 사용한다.
    // 수정과 마찬가지로 토큰을 확인해서 누구인지 알아낸다.
    @DeleteMapping("/members")
    public MemberDTO.Response.Result<String> deleteMember(
            @RequestHeader("Authorization") String token
    ) {
        // Authorization 헤더에 담긴 JWT 토큰을 받는다.
        // 이 토큰을 통해 삭제 요청을 보낸 사람이 누구인지 확인한다.

        // 토큰이 유효하지 않으면 삭제를 진행하지 않는다.
        if (!jwtUtil.validateJwt(token)) {
            return new MemberDTO.Response.Result<>("유효한 토큰이 아닙니다.");
        }

        // 토큰이 유효하면,
        // 토큰의 주인인 회원을 찾고 그 회원의 id를 가져온다.
        Long id = memberService.tokenToMember(token).getId();

        // Service에게 회원 삭제를 맡긴다.
        // 실제 삭제는 Service → Repository 순서로 진행된다.
        memberService.delete(id);

        // 삭제가 끝났다는 메시지를 반환한다.
        return new MemberDTO.Response.Result<>("회원삭제 완료");
    }
}