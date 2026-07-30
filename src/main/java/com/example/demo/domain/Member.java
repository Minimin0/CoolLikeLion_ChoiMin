package com.example.demo.domain;

import com.example.demo.enums.RoleType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Member 클래스는 DB에 저장될 "회원 정보 카드"라고 생각하면 된다.
// 회원 한 명의 id, 아이디, 비밀번호, 이름 정보를 담는 역할을 한다.

@Getter // private 변수들을 밖에서 읽을 수 있게 해준다. 예: member.getUserId()
@Setter // private 변수들의 값을 밖에서 수정할 수 있게 해준다. 예: member.setUsername("철수")
@NoArgsConstructor // 아무 값도 받지 않는 기본 생성자를 자동으로 만들어준다.
@Entity
public class Member {
    @Id @GeneratedValue
    // 회원 번호
    // DB에 회원이 저장될 때 1번, 2번, 3번처럼 구분하기 위한 고유 번호라고 생각하면 된다.
    private Long id;
    @Column(unique = true)
    // 사용자가 로그인할 때 입력하는 아이디
    // 예: "hong123"
    private String userId;

    // 사용자가 로그인할 때 입력하는 비밀번호
    // 실제 서비스에서는 보안 때문에 암호화해서 저장하는 것이 좋다.
    private String password;

    // 사용자의 이름 또는 닉네임
    // 예: "홍길동"
    private String username;

    // @NoArgsConstructor 덕분에 아래 같은 기본 생성자를 직접 쓰지 않아도 된다.
    // public Member() {
    // }

    // 회원 정보를 처음 만들 때 사용하는 생성자
    // 예를 들어 회원가입을 하면 userId, password, username을 받아서
    // 하나의 회원 정보 카드(Member 객체)를 만든다.
    public Member(String userId, String password, String username) {
        // this.userId는 Member 클래스 안에 있는 userId 변수라는 뜻이다.
        // 오른쪽 userId는 생성자로 들어온 값이다.
        this.userId = userId;

        // 생성자로 들어온 password 값을 회원 정보 카드의 password 칸에 넣는다.
        this.password = password;

        // 생성자로 들어온 username 값을 회원 정보 카드의 username 칸에 넣는다.
        this.username = username;
    }
    @Enumerated(EnumType.STRING)
    private RoleType roleType = RoleType.MEMBER;
}