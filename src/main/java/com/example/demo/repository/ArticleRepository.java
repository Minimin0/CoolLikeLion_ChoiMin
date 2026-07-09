package com.example.demo.repository;

import com.example.demo.domain.Article;
import com.example.demo.domain.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// ArticleRepository는 게시글 Entity를 DB에서 저장, 조회, 수정, 삭제하는 창구이다.
// JpaRepository를 상속받으면 기본 CRUD 기능을 직접 구현하지 않아도 사용할 수 있다.
public interface ArticleRepository extends JpaRepository<Article, Long> {

    // 특정 회원이 작성한 게시글 목록을 조회한다.
    // Spring Data JPA가 메서드 이름을 보고 자동으로 쿼리를 만들어준다.
    List<Article> findAllByWriter(Member writer);

}
