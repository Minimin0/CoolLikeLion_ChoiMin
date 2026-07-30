package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// GlobalExceptionHandler는 프로젝트 전체에서 발생한 예외를 한곳에서 처리한다.
// Service에서 예외를 던지면 Controller를 지나 이 클래스에서 HTTP 응답으로 바꿔준다.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 존재하지 않는 게시글에 댓글을 달려고 할 때 발생한 예외를 처리한다.
    @ExceptionHandler(InvalidArticleIdException.class)
    public ResponseEntity<String> handleInvalidArticleId(InvalidArticleIdException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    // 존재하지 않는 댓글, 인증되지 않은 사용자, 권한 없는 요청 같은 댓글 예외를 처리한다.
    @ExceptionHandler(InvalidCommentIdException.class)
    public ResponseEntity<String> handleInvalidComment(InvalidCommentIdException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    // 존재하지 않는 회원을 조회하거나 권한을 변경하려 할 때 발생한 예외를 처리한다.
    @ExceptionHandler(InvalidMemberIdException.class)
    public ResponseEntity<String> handleInvalidMemberId(InvalidMemberIdException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(e.getMessage());
    }

    // JWT 관련 예외를 처리한다.
    @ExceptionHandler(HandleJwtException.class)
    public ResponseEntity<String> handleJwt(HandleJwtException e) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED) // 보통 인증 문제면 401이기 때문에 UNAUTHORIZED사용
                .body(e.getMessage());
    }

}
