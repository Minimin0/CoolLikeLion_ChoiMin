package com.example.demo.controller;

import com.example.demo.DTO.CommentDTO;
import com.example.demo.domain.Comment;
import com.example.demo.service.CommentService;
import com.example.demo.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

// CommentController는 댓글 관련 요청을 가장 먼저 받는 곳이다.
// 사용자가 댓글 작성, 수정, 조회, 삭제 요청을 보내면
// Controller가 요청 데이터를 받고 실제 처리는 Service에게 맡긴다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class CommentController {

    // CommentService는 댓글 기능의 실제 로직을 처리한다.
    // Controller는 댓글을 직접 저장하거나 수정하지 않고 Service에게 요청한다.
    private final CommentService commentService;

    // JwtUtil은 Authorization 헤더에 담긴 토큰이 유효한지 확인할 때 사용한다.
    // 댓글 작성, 수정, 삭제처럼 로그인한 사용자만 가능한 기능에서 필요하다.
    private final JwtUtil jwtUtil;

    // 1. 댓글 생성 API
    // HTTP Method: POST
    // URL: /api/comment
    //
    // 요청 흐름:
    // 사용자 → Controller → Service → Repository → DB
    @PostMapping("/comment")
    public ResponseEntity<CommentDTO.CommentResponse> createComment(@RequestHeader("Authorization") String token, @RequestBody CommentDTO.CommentCreateRequest request){

        // 댓글 작성은 로그인한 사용자만 가능하므로 먼저 토큰을 검사한다.
        if(!jwtUtil.validateJwt(token)){
            return null;
        }

        // Service에게 댓글 저장을 맡긴다.
        // token으로 작성자를 찾고, articleId로 게시글을 찾은 뒤 댓글을 저장한다.
        Comment comment = commentService.saveComment(token, request.getArticleId(), request.getContent());

        // 댓글 생성에 성공했으므로 HTTP 상태 코드는 CREATED(201)를 반환한다.
        return ResponseEntity.status(HttpStatus.CREATED).body(new CommentDTO.CommentResponse(comment));
    }

    // 2. 댓글 수정 API
    // HTTP Method: PUT
    // URL: /api/comment/update
    //
    // commentId로 수정할 댓글을 찾고,
    // token으로 요청한 사용자가 댓글 작성자인지 확인한 뒤 내용을 수정한다.
    @PutMapping("/comment/update")
    public ResponseEntity <CommentDTO.CommentResponse> updateComment(@RequestHeader("Authorization") String token, @RequestBody CommentDTO.CommentUpdateRequest request){

        // 토큰이 유효하지 않으면 수정 작업을 진행하지 않는다.
        if(!jwtUtil.validateJwt(token)){
            return null;
        }

        // Service에게 댓글 수정을 맡긴다.
        Comment comment = commentService.updateComment(request.getCommentId(), token, request.getContent());

        // 수정할 댓글이 없거나 권한이 없는 경우 null이 반환될 수 있도록 작성된 기존 구조이다.
        // 현재 Service에서는 이런 상황을 예외로 처리한다.
        if(comment == null) return null;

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
    // 댓글 삭제는 작성자 본인만 가능하므로 token으로 사용자를 확인한다.
    @DeleteMapping("/comment/{commentId}")
    public ResponseEntity<Void> deleteComment(@RequestHeader("Authorization") String token, @PathVariable("commentId") Long commentId){

        // 토큰이 잘못된 경우 JwtUtil에서 예외가 발생한다.
        jwtUtil.validateJwt(token);

        // Service에게 댓글 삭제를 맡긴다.
        // 댓글이 없거나 권한이 없으면 Service에서 예외를 발생시킨다.
        commentService.deleteComment(commentId, token);

        // 삭제 성공 시 응답 본문 없이 NO_CONTENT(204)를 반환한다.
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
