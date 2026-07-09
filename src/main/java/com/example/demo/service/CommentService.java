package com.example.demo.service;

import com.example.demo.domain.Article;
import com.example.demo.domain.Comment;
import com.example.demo.domain.Member;
import com.example.demo.exception.InvalidArticleIdException;
import com.example.demo.exception.InvalidCommentIdException;
import com.example.demo.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// CommentService는 댓글 기능의 핵심 로직을 처리하는 계층이다.
// Controller가 요청을 받으면 댓글 저장, 수정, 조회, 삭제 같은 실제 일은 이 클래스가 담당한다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentService {

    // CommentRepository는 댓글 데이터를 DB에 저장하거나 조회할 때 사용한다.
    private final CommentRepository commentRepository;

    // MemberService는 token을 이용해 현재 로그인한 회원을 찾을 때 사용한다.
    private final MemberService memberService;

    // ArticleService는 댓글이 달릴 게시글을 찾을 때 사용한다.
    private final ArticleService articleService;

    // 댓글 생성 메서드
    // token으로 작성자를 찾고, articleId로 게시글을 찾은 뒤 댓글을 저장한다.
    @Transactional
    public Comment saveComment(String token, Long articleId, String content) {

        // 토큰에 들어있는 userId를 이용해 댓글 작성자를 찾는다.
        Member member = memberService.tokenToMember(token);

        // 댓글은 반드시 게시글에 달려야 하므로 articleId로 게시글을 찾는다.
        Article article = articleService.findById((articleId));

        // 게시글이 없으면 댓글을 달 수 없으므로 예외를 발생시킨다.
        if(article == null) {
            throw new InvalidArticleIdException("존재하지 않는 articleId");
        }

        // 작성자, 게시글, 내용을 이용해 댓글 Entity를 만든다.
        Comment comment = new Comment(member, article, content);

        // Repository에게 댓글 저장을 맡긴다.
        commentRepository.save(comment);

        // 저장된 댓글을 Controller에게 돌려준다.
        return comment;
    }

    // 댓글 수정 메서드
    // commentId로 댓글을 찾고, 요청한 사용자가 작성자인지 확인한 뒤 내용을 수정한다.
    @Transactional
    public Comment updateComment(Long commentId, String token, String content){

        // Optional에서 댓글을 꺼낸다.
        // 댓글이 없으면 null을 반환하지 않고 예외를 발생시킨다.
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new InvalidCommentIdException("존재하지 않는 댓글입니다."));

        // token을 이용해 요청한 회원을 찾는다.
        Member member = memberService.tokenToMember(token);

        // token은 있어도 해당 회원을 찾지 못하면 인증되지 않은 사용자로 처리한다.
        if(member == null) {
            throw new InvalidCommentIdException("인증되지 않은 사용자입니다.");
        }

        // 댓글 작성자와 요청한 회원이 다르면 수정 권한이 없다.
        if(!comment.getWriter().getId().equals(member.getId())){
            throw new InvalidCommentIdException("댓글 수정 권한이 없습니다.");
        }

        // 권한 확인이 끝나면 댓글 내용을 수정한다.
        comment.updateComment(content);

        // 수정된 댓글을 반환한다.
        return comment;
    }

    // 특정 게시글에 달린 댓글 목록 조회 메서드
    // articleId로 게시글을 찾고, 그 게시글에 연결된 댓글들을 반환한다.
    public List<Comment> articleToComment(Long articleId){

        // articleId가 없으면 조회할 게시글도 없으므로 빈 리스트를 반환한다.
        if (articleId == null) return List.of();

        // 게시글 id로 게시글을 찾는다.
        Article article = articleService.findById(articleId);

        // 게시글이 없으면 댓글 목록도 없으므로 빈 리스트를 반환한다.
        if (article == null) return List.of();

        // Repository에게 해당 게시글의 댓글 목록 조회를 맡긴다.
        return commentRepository.findByArticle(article);
    }

    // 댓글 삭제 메서드
    // 댓글이 존재하는지, 요청한 사용자가 작성자인지 확인한 뒤 삭제한다.
    @Transactional
    public void deleteComment(Long commentId, String token){

        // commentId로 댓글을 찾는다.
        // 과제 조건에 따라 Optional.isEmpty() + return 대신 orElseThrow()를 사용한다.
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new InvalidCommentIdException("존재하지 않는 댓글입니다."));

        // token을 이용해 요청한 회원을 찾는다.
        Member member = memberService.tokenToMember(token);

        // 회원을 찾지 못하면 인증되지 않은 사용자로 보고 예외를 발생시킨다.
        if (member == null) {
            throw new InvalidCommentIdException("인증되지 않은 사용자입니다.");
        }

        // 댓글 작성자와 요청한 회원이 다르면 삭제 권한이 없다.
        if(!comment.getWriter().getId().equals(member.getId())) {
            throw new InvalidCommentIdException("댓글 삭제 권한이 없습니다.");
        }

        // 모든 검사가 끝나면 댓글을 삭제한다.
        commentRepository.delete(comment);
    }
}
