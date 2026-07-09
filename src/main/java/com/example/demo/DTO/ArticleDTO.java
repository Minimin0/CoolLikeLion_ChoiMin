package com.example.demo.DTO;

import com.example.demo.domain.Article;
import lombok.Data;

import java.time.LocalDateTime;

// ArticleDTO는 게시글 API에서 요청과 응답 데이터를 담는 클래스이다.
// Entity를 그대로 주고받지 않고 필요한 값만 담아서 이동시키기 위해 사용한다.
public class ArticleDTO {

    // 게시글 응답 DTO이다.
    // 클라이언트에게 보여줄 게시글 정보만 골라서 담는다.
    @Data
    public static class ArticleRes {

        // 게시글 제목이다.
        private String title;

        // 게시글 내용이다.
        private String content;

        // 게시글 작성자 이름이다.
        private String writer;

        // 게시글 작성 시간이다.
        private LocalDateTime createDate;

        // 게시글이 수정된 적 있는지 나타낸다.
        private boolean isChange;

        // Article Entity를 응답 DTO로 바꾸는 생성자이다.
        public ArticleRes(Article article) {
            this.title = article.getTitle();
            this.content = article.getContent();
            this.writer = article.getWriter().getUsername();
            this.createDate = article.getCreateDate();

            // 작성 시간과 수정 시간이 같으면 아직 수정되지 않은 게시글이다.
            if (article.getCreateDate().equals(article.getUpdateDate())) {
                this.isChange = false;
            } else {
                this.isChange = true;
            }
        }

    }

    // 게시글 수정 요청 DTO이다.
    // 어떤 게시글을 수정할지 articleId로 찾고, title과 content로 새 내용을 받는다.
    @Data
    public static class ArticleReq{

        // 수정할 게시글의 id이다.
        private Long articleId;

        // 새로 바꿀 게시글 제목이다.
        private String title;

        // 새로 바꿀 게시글 내용이다.
        private String content;
    }

    // 게시글 생성 요청 DTO이다.
    // 처음 게시글을 만들 때는 아직 articleId가 없으므로 제목과 내용만 받는다.
    @Data
    public static class AddArticleReq{

        // 새 게시글 제목이다.
        private String title;

        // 새 게시글 내용이다.
        private String content;
    }
}
