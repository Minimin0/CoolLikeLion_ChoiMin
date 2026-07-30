package com.example.demo.exception;

// InvalidMemberIdException은 요청한 회원을 찾을 수 없을 때 사용하는 예외이다.
// 예를 들어 권한을 변경할 회원의 id가 DB에 없을 때 발생시킨다.
public class InvalidMemberIdException extends RuntimeException {

    // 예외 메시지를 부모 클래스인 RuntimeException에 전달한다.
    // 이렇게 하면 GlobalExceptionHandler에서 e.getMessage()로 메시지를 꺼낼 수 있다.
    public InvalidMemberIdException(String message) {
        super(message);
    }
}
