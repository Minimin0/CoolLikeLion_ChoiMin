package com.example.demo.controller;

import com.example.demo.DTO.CommentDTO;
import com.example.demo.domain.Comment;
import com.example.demo.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

// CommentController는 댓글 관련 요청을 가장 먼저 받는 곳이다.
// 사용자가 댓글 작성, 수정, 조회, 삭제 요청을 보내면
// Controller가 요청 데이터를 받고 실제 처리는 Service에게 맡긴다.
//
// 댓글 작성, 수정, 삭제는 로그인한 사용자만 가능한데,
// 토큰 검증은 JwtAuthenticationFilter가 이미 처리했으므로
// Controller는 @AuthenticationPrincipal로 인증된 사용자만 꺼내 쓴다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class CommentController {

    // CommentService는 댓글 기능의 실제 로직을 처리한다.
    // Controller는 댓글을 직접 저장하거나 수정하지 않고 Service에게 요청한다.
    private final CommentService commentService;

    // 1. 댓글 생성 API
    // HTTP Method: POST
    // URL: /api/comment
    //
    // 요청 흐름:
    // 사용자 → Controller → Service → Repository → DB
    @PostMapping("/comment")
    public ResponseEntity<CommentDTO.CommentResponse> createComment(@AuthenticationPrincipal UserDetails userDetails, @RequestBody CommentDTO.CommentCreateRequest request){

        // UserDetails의 username에는 회원의 userId가 담겨 있다.
        String userId = userDetails.getUsername();

        // Service에게 댓글 저장을 맡긴다.
        // userId로 작성자를 찾고, articleId로 게시글을 찾은 뒤 댓글을 저장한다.
        Comment comment = commentService.saveComment(userId, request.getArticleId(), request.getContent());

        // 댓글 생성에 성공했으므로 HTTP 상태 코드는 CREATED(201)를 반환한다.
        return ResponseEntity.status(HttpStatus.CREATED).body(new CommentDTO.CommentResponse(comment));
    }

    // 2. 댓글 수정 API
    // HTTP Method: PUT
    // URL: /api/comment/update
    //
    // commentId로 수정할 댓글을 찾고,
    // 인증된 사용자가 댓글 작성자인지 확인한 뒤 내용을 수정한다.
    @PutMapping("/comment/update")
    public ResponseEntity <CommentDTO.CommentResponse> updateComment(@AuthenticationPrincipal UserDetails userDetails, @RequestBody CommentDTO.CommentUpdateRequest request){

        // Service에게 댓글 수정을 맡긴다.
        // 댓글이 없거나 권한이 없으면 Service에서 예외를 발생시킨다.
        Comment comment = commentService.updateComment(request.getCommentId(), userDetails.getUsername(), request.getContent());

        // 댓글 수정에 성공했으므로 OK(200)와 수정된 댓글 정보를 반환한다.
        return ResponseEntity.status(HttpStatus.OK).body(new CommentDTO.CommentResponse(comment));
    }

    // 3. 특정 게시글의 댓글 목록 조회 API
    // HTTP Method: GET
    // URL: /api/comment/article/{id}
    //
    // 게시글 id를 기준으로 해당 게시글에 달린 댓글 목록을 조회한다.
    @GetMapping("/comment/article/{id}")
    public ResponseEntity <List<CommentDTO.CommentResponse>> articleComment(@PathVariable("id") Long articleId){

        // Entity를 그대로 응답하지 않고 Response DTO로 바꿔서 담을 리스트를 만든다.
        List<CommentDTO.CommentResponse> response = new ArrayList<>();

        // Service에서 가져온 댓글 목록을 하나씩 응답용 DTO로 변환한다.
        for(Comment comment : commentService.articleToComment(articleId)){
            response.add(new CommentDTO.CommentResponse(comment));
        }

        // 조회 요청이 성공했으므로 OK(200)와 댓글 목록을 반환한다.
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // 4. 댓글 삭제 API
    // HTTP Method: DELETE
    // URL: /api/comment/{commentId}
    //
    // 댓글 삭제는 작성자 본인만 가능하므로 인증된 사용자의 userId로 확인한다.
    @DeleteMapping("/comment/{commentId}")
    public ResponseEntity<Void> deleteComment(@AuthenticationPrincipal UserDetails userDetails, @PathVariable("commentId") Long commentId){

        // Service에게 댓글 삭제를 맡긴다.
        // 댓글이 없거나 권한이 없으면 Service에서 예외를 발생시킨다.
        commentService.deleteComment(commentId, userDetails.getUsername());

        // 삭제 성공 시 응답 본문 없이 NO_CONTENT(204)를 반환한다.
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
