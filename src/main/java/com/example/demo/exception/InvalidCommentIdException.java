package com.example.demo.exception;

// InvalidCommentIdException은 댓글 관련 요청이 올바르지 않을 때 사용하는 예외이다.
// 예를 들어 댓글이 없거나, 로그인한 회원을 찾지 못하거나, 삭제 권한이 없을 때 발생시킨다.
public class InvalidCommentIdException extends RuntimeException {

    // 예외 메시지를 부모 클래스인 RuntimeException에 전달한다.
    // 이렇게 하면 GlobalExceptionHandler에서 e.getMessage()로 메시지를 꺼낼 수 있다.
    public InvalidCommentIdException(String message) {
        super(message);
    }
}
