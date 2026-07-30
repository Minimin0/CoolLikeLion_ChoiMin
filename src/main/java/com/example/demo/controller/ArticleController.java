package com.example.demo.controller;

import com.example.demo.DTO.ArticleDTO;
import com.example.demo.domain.Article;
import com.example.demo.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

// ArticleController는 게시글 관련 요청을 가장 먼저 받는 곳이다.
// 사용자가 게시글 작성, 수정, 삭제, 조회 요청을 보내면
// Controller가 요청을 받고 실제 처리는 ArticleService에게 맡긴다.
//
// 로그인이 필요한 요청은 JwtAuthenticationFilter가 토큰을 검증한 뒤
// SecurityContext에 Authentication 객체를 저장해두므로,
// Controller는 @AuthenticationPrincipal로 인증된 사용자만 꺼내 쓴다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class ArticleController {

    // ArticleService는 게시글 기능의 실제 로직을 처리한다.
    private final ArticleService articleService;

    // 1. 게시글 생성
    // HTTP Method: POST
    // URL: /api/article/add
    //
    // 로그인한 사용자가 title, content를 보내면 게시글을 생성한다.
    @PostMapping("/article/add")
    public ArticleDTO.ArticleRes createArticle(@AuthenticationPrincipal UserDetails userDetails, @RequestBody ArticleDTO.AddArticleReq request){

        // UserDetails의 username에는 회원의 userId가 담겨 있다.
        String userId = userDetails.getUsername();

        // Service에게 게시글 생성을 맡긴다.
        // Service에는 JWT가 아니라 사용자 식별자(userId)를 전달한다.
        Article article = articleService.addArticle(userId, request.getTitle(), request.getContent());

        // 생성된 게시글 Entity를 응답 DTO로 바꿔서 반환한다.
        return new ArticleDTO.ArticleRes(article);
    }

    // 2. 게시글 수정
    // HTTP Method: PUT
    // URL: /api/article/update
    //
    // 게시글 작성자 본인만 제목과 내용을 수정할 수 있다.
    @PutMapping("/article/update")
    public ArticleDTO.ArticleRes updateArticle(@AuthenticationPrincipal UserDetails userDetails, @RequestBody ArticleDTO.ArticleReq request){

        // 작성자 본인인지는 Service에서 userId로 조회한 회원과 비교해 확인한다.
        Article article = articleService.updateArticle(
                request.getArticleId(),
                request.getTitle(),
                request.getContent(),
                userDetails.getUsername()
        );

        // 수정된 게시글을 응답 DTO로 바꿔서 반환한다.
        return new ArticleDTO.ArticleRes(article);
    }

    // 3. 게시글 삭제
    // HTTP Method: DELETE
    // URL: /api/article/{articleId}
    //
    // 게시글 작성자 본인만 삭제할 수 있다.
    @DeleteMapping("/article/{articleId}")
    public String deleteArticle(@AuthenticationPrincipal UserDetails userDetails, @PathVariable Long articleId){

        // Service에게 게시글 삭제를 맡기고 결과 메시지를 반환한다.
        return articleService.deleteArticle(articleId, userDetails.getUsername());
    }

    // 4. 게시글 기본키(id)로 조회
    // HTTP Method: GET
    // URL: /api/article/{articleId}
    @GetMapping("/article/{articleId}")
    public ArticleDTO.ArticleRes getArticle(@PathVariable Long articleId){

        // articleId로 게시글 하나를 조회한다.
        Article article = articleService.findById(articleId);

        // 조회한 게시글을 응답 DTO로 변환한다.
        return new ArticleDTO.ArticleRes(article);
    }

    // 5. 게시글 전체 조회
    // HTTP Method: GET
    // URL: /api/articles/all
    @GetMapping("/articles/all")
    public List<ArticleDTO.ArticleRes> allArticleList(){

        // Entity 목록을 바로 반환하지 않고 응답 DTO 목록으로 바꾸기 위한 리스트이다.
        List<ArticleDTO.ArticleRes> responseArticles = new ArrayList<>();

        // 전체 게시글을 하나씩 응답 DTO로 변환한다.
        for (Article article : articleService.findAll()) {
            responseArticles.add(new ArticleDTO.ArticleRes(article));
        }

        // 변환된 게시글 목록을 반환한다.
        return responseArticles;
    }

    // 6. 게시글 유저 id로 조회
    // HTTP Method: GET
    // URL: /api/articles/all/{memberId}
    //
    // 특정 userId를 가진 회원이 작성한 게시글 목록을 조회한다.
    @GetMapping("/articles/all/{memberId}")
    public List<ArticleDTO.ArticleRes> writerArticleList(@PathVariable String memberId){

        // 작성자별 게시글 목록을 응답 DTO로 담기 위한 리스트이다.
        List<ArticleDTO.ArticleRes> responseArticles = new ArrayList<>();

        // Service에서 가져온 게시글 목록을 하나씩 응답 DTO로 변환한다.
        for (Article article : articleService.findAllByWriter(memberId)) {
            responseArticles.add(new ArticleDTO.ArticleRes(article));
        }

        // 변환된 게시글 목록을 반환한다.
        return responseArticles;
    }
}
