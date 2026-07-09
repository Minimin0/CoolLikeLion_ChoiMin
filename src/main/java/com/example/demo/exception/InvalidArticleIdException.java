package com.example.demo.exception;

// InvalidArticleIdException은 게시글 id가 올바르지 않을 때 사용하는 예외이다.
// 예를 들어 존재하지 않는 게시글에 댓글을 작성하려고 할 때 발생시킨다.
public class InvalidArticleIdException extends RuntimeException {

    // 예외 메시지를 부모 클래스인 RuntimeException에 전달한다.
    // 이렇게 하면 GlobalExceptionHandler에서 e.getMessage()로 메시지를 꺼낼 수 있다.
    public InvalidArticleIdException(String message) {
        super(message);
    }
}
