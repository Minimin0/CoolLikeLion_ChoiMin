package com.example.demo.DTO;

import com.example.demo.domain.Comment;
import lombok.Data;

import java.time.LocalDateTime;

// CommentDTO는 댓글 API에서 요청과 응답 데이터를 담는 클래스이다.
// Entity를 그대로 주고받지 않고 필요한 값만 담아서 이동시키기 위해 사용한다.
public class CommentDTO {

    // 댓글 생성 요청 DTO이다.
    // 사용자가 댓글을 작성할 때 게시글 id와 댓글 내용을 보낸다.
    @Data
    public static class CommentCreateRequest {

        // 댓글을 달 게시글의 id이다.
        private  Long articleId;

        // 사용자가 작성한 댓글 내용이다.
        private String content;
    }

    // 댓글 수정 요청 DTO이다.
    // 어떤 댓글을 수정할지 commentId로 찾고, content로 새 내용을 받는다.
    @Data
    public static class CommentUpdateRequest {

        // 수정할 댓글의 id이다.
        private Long commentId;

        // 새로 바꿀 댓글 내용이다.
        private String content;
    }

    // 댓글 응답 DTO이다.
    // 클라이언트에게 보여줄 댓글 정보만 골라서 담는다.
    @Data
    public static class CommentResponse{

        // 댓글 내용이다.
        private String content;

        // 댓글 작성 시간이다.
        private LocalDateTime createDate;

        // 댓글이 수정된 적 있는지 나타낸다.
        private boolean isUpdate;

        // 댓글 작성자의 이름이다.
        private String writer;

        // Comment Entity를 응답 DTO로 바꾸는 생성자이다.
        public CommentResponse(Comment comment){
            this.content = comment.getContent();
            this.createDate = comment.getCreateDate();

            // 작성 시간과 수정 시간이 같으면 아직 수정되지 않은 댓글이다.
            this.isUpdate = (comment.getCreateDate().equals(comment.getUpdateDate())) ? false : true;
            this.writer = comment.getWriter().getUsername();
        }
    }
}
