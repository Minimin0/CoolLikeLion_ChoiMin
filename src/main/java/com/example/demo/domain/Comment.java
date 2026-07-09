package com.example.demo.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;


import java.time.LocalDateTime;

// Comment 클래스는 DB에 저장될 "댓글 정보 카드"라고 생각하면 된다.
// 댓글 하나의 id, 작성자, 게시글, 내용, 작성 시간, 수정 시간을 담는다.
@Getter
@NoArgsConstructor
@Entity
public class Comment {

    // 댓글을 구분하기 위한 기본키이다.
    // DB에 저장될 때 자동으로 값이 만들어진다.
    @Id @GeneratedValue
    private Long id;

    // 댓글 작성자이다.
    // 댓글 여러 개가 한 명의 회원에게 연결될 수 있으므로 ManyToOne 관계이다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "writer_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Member writer;

    // 댓글이 달린 게시글이다.
    // 댓글 여러 개가 하나의 게시글에 연결될 수 있으므로 ManyToOne 관계이다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Article article;

    // 댓글 내용이다.
    private String content;

    // 댓글이 처음 작성된 시간이다.
    private LocalDateTime createDate;

    // 댓글이 마지막으로 수정된 시간이다.
    private LocalDateTime updateDate;

    // 댓글을 처음 만들 때 사용하는 생성자이다.
    // 작성자, 게시글, 내용을 받아서 댓글 객체를 만든다.
    public Comment(Member writer, Article article, String content){
        this.writer = writer;
        this.article = article;
        this.content = content;
        this.createDate = LocalDateTime.now();
        this.updateDate = LocalDateTime.now();
    }

    // 댓글 내용을 수정할 때 사용하는 메서드이다.
    // 내용이 바뀌면 수정 시간도 현재 시간으로 바꾼다.
    public void updateComment(String content){
        this.content = content;
        this.updateDate = LocalDateTime.now();
    }
}


