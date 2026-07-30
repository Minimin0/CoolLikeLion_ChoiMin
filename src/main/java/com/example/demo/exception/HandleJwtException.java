package com.example.demo.exception;

// JWT 관련 예외를 처리하는 커스텀 예외 클래스
// super(message)를 호출하면 HandleJwtException 객체가 생성될 때
// 부모 클래스 RuntimeException에 메시지를 전달
// 덕분에 getMessage() 메서드로 메시지를 가져올 수 있음
public class HandleJwtException extends RuntimeException {
    public HandleJwtException(String message) {
        super(message);
    }
}
