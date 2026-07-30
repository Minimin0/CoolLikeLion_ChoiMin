package com.example.demo.security;

import com.example.demo.exception.HandleJwtException;
import com.example.demo.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// JWT 기반 인증을 처리하는 커스텀 필터
// OncePerRequestFilter: Spring Security에서 제공하는 Filter의 일종으로, 각 요청당 한 번만 실행되는 필터
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtility jwtUtility;
    private final CustomUserDetailsService customUserDetailsService;

    // 요청마다 JWT를 검증해 유효한 경우 사용자 인증을 설정하고,
    // 실패 시 401 HTTP status code를 반환하는 인증 필터입니다.
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String jwt = resolveJwt(request);                            // 1. Authorization 헤더에서 JWT 토큰 추출
            if (jwt != null && jwtUtility.validateJwt(jwt)) {            // 2. JWT가 존재하고 유효한 경우
                Authentication auth = getAuthentication(jwt);            // 3. JWT에서 사용자 정보를 추출하여 Authentication 객체 생성
                SecurityContextHolder.getContext().setAuthentication(auth); // 4. SecurityContext에 인증 정보 설정
            }
            filterChain.doFilter(request, response);                     // 5. 다음 필터로 요청 전달

        } catch (HandleJwtException e) {
            // JWT 검증 실패 시 401 Unauthorized 응답
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("error: " + e.getMessage());
        }
    }

    // Authentication 객체 생성 메서드
    private Authentication getAuthentication(String jwt) {
        // JWT의 subject(userId)를 이용해 사용자 정보 로드
        String userId = jwtUtility.getClaimsFromJwt(jwt).getSubject();
        UserDetails userDetails = customUserDetailsService.loadUserByUsername(userId);

        // UsernamePasswordAuthenticationToken 생성
        // 파라미터: principal(사용자 정보), credentials(자격 증명), authorities(권한)
        return new UsernamePasswordAuthenticationToken(
                userDetails, // principal: 인증된 사용자 정보
                jwt, // credentials: JWT 토큰
                userDetails.getAuthorities() // authorities: 사용자 권한 목록
        );
    }

    private String resolveJwt(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");

        // Authorization 헤더가 없거나 "Bearer "로 시작하지 않으면 null 반환
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }

        // "Bearer " 접두사 제거 후 토큰 반환
        return authorizationHeader.substring(7);
    }
}
