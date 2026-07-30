package com.example.demo.service;

import com.example.demo.domain.Article;
import com.example.demo.domain.Member;
import com.example.demo.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

// ArticleService는 게시글 기능의 핵심 로직을 처리하는 계층이다.
// 게시글 생성, 수정, 삭제, 조회 같은 실제 작업을 담당한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArticleService {

    // ArticleRepository는 게시글 데이터를 DB에 저장하거나 조회할 때 사용한다.
    private final ArticleRepository articleRepository;

    // MemberService는 userId를 이용해 회원을 찾을 때 사용한다.
    private final MemberService memberService;

    // 게시글 생성 메서드
    // 인증된 사용자 식별자(userId)로 작성자를 찾고, title과 content로 게시글을 만든다.
    @Transactional
    public Article addArticle(String userId, String title, String content) {

        // Controller가 전달한 userId로 현재 로그인한 회원을 찾는다.
        Member member = memberService.getByUserId(userId);

        // 제목, 내용, 작성자를 이용해 게시글 Entity를 만든다.
        Article article = new Article(title, content, member);

        // Repository에게 저장을 맡기고 저장된 게시글을 반환한다.
        return articleRepository.save(article);
    }

    // 게시글 수정 메서드
    // 작성자 본인이 요청한 경우에만 제목과 내용을 수정한다.
    @Transactional
    public Article updateArticle(Long articleId, String title, String content, String userId) {

        // userId로 요청한 회원을 찾는다.
        Member member = memberService.getByUserId(userId);

        // articleId로 수정할 게시글을 찾는다.
        Optional<Article> article = articleRepository.findById(articleId);

        // 게시글이 없으면 수정할 수 없으므로 null을 반환한다.
        if (article.isEmpty()) {
            return null;
        }

        // 게시글 작성자와 요청한 회원이 같을 때만 수정한다.
        if (article.get().getWriter().equals(member)) {
            article.get().update(title, content);
        }

        // 수정되었거나 기존 상태 그대로인 게시글을 반환한다.
        return article.get();
    }

    // 게시글 삭제 메서드
    // 게시글이 존재하는지, 요청한 사용자가 작성자인지 확인한 뒤 삭제한다.
    @Transactional
    public String deleteArticle(Long articleId, String userId) {

        // userId로 요청한 회원을 찾는다.
        Member member = memberService.getByUserId(userId);

        // 삭제할 게시글을 id로 찾는다.
        Optional<Article> article = articleRepository.findById(articleId);

        // 게시글이 없으면 안내 메시지를 반환한다.
        if (article.isEmpty()) {
            return "해당 게시글이 없습니다.";
        }

        // 게시글 작성자와 요청한 회원이 같으면 삭제한다.
        if (article.get().getWriter().equals(member)) {
            articleRepository.deleteById(articleId);
            return "성공적으로 삭제되었습니다.";
        } else {
            // 작성자가 아니면 삭제할 수 없다.
            return "회원님의 게시글이 아닙니다.";
        }
    }

    // 게시글 단건 조회 메서드
    // articleId를 이용해 게시글 하나를 찾는다.
    public Article findById(Long articleId) {

        // Repository에서 Optional 형태로 게시글을 조회한다.
        Optional<Article> article = articleRepository.findById(articleId);

        // 게시글이 없으면 null을 반환한다.
        if (article.isEmpty()) {
            return null;
        }

        // 게시글이 있으면 Optional 안에서 꺼내 반환한다.
        return article.get();
    }

    // 게시글 전체 조회 메서드
    // DB에 저장된 모든 게시글을 반환한다.
    public List<Article> findAll() {
        return articleRepository.findAll();
    }

    // 작성자별 게시글 조회 메서드
    // userId로 회원을 찾고, 그 회원이 작성한 게시글 목록을 반환한다.
    public List<Article> findAllByWriter(String writerId) {

        // userId로 작성자 회원을 찾는다.
        Member member = memberService.findByUserId(writerId);

        // 회원이 없으면 게시글 목록도 없으므로 빈 리스트를 반환한다.
        if (member == null) {
            return List.of();
        }

        // Repository에게 특정 작성자의 게시글 목록 조회를 맡긴다.
        return articleRepository.findAllByWriter(member);
    }
}
