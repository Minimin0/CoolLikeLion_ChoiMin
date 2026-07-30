package com.example.demo.security;

import com.example.demo.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Spring Security의 인증 및 인가 설정 커스터마이징
// JwtAuthenticationFilter 같은 커스텀 필터 등록,
// 어떤 요청을 인증 없이 허용할 것인지,
// 어떤 요청을 특정 role을 가진 사람만 허용할 건지 설정
@Configuration          // Spring 설정 클래스임을 나타냄
@EnableWebSecurity      // Spring Security를 활성화하고, 우리가 설정한 보안 설정을 적용
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtility jwtUtility;
    private final CustomUserDetailsService customUserDetailsService;

    // Spring Security 필터 체인 설정 - 어떤 요청을 허용/차단할지 - 어떤 필터가 어떤 순서로 동작할지 정의
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.httpBasic(AbstractHttpConfigurer::disable)      // HTTP Basic 인증 비활성화 (Authorization 헤더 기반 JWT만 사용)
                // 등록한 CORS 설정을 Spring Security에 적용
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .csrf(AbstractHttpConfigurer::disable)       // CSRF 비활성화 (STATELESS + JWT 구조에서는 불필요)
                .formLogin(AbstractHttpConfigurer::disable)  // Spring Security 기본 로그인 폼 비활성화
                // 세션을 생성하거나 사용하지 않도록 설정 (완전한 JWT 기반)
                // JWT를 사용하기 때문에 세션을 사용하지 않도록 STATELESS로 설정
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 요청 URL별 접근 권한 설정
                .authorizeHttpRequests(auth -> auth
                        // 회원가입 / 로그인 / 에러 페이지는 인증 없이 허용
                        // URL이 같아도 HTTP Method별로 권한이 다르므로 Method까지 지정한다.
                        // (예: POST /api/members는 회원가입이지만 PUT /api/members는 내 정보 수정)
                        .requestMatchers(HttpMethod.POST, "/api/members").permitAll()     // 회원가입
                        .requestMatchers(HttpMethod.POST, "/api/login").permitAll()       // 로그인
                        .requestMatchers(HttpMethod.GET, "/api/members").permitAll()      // 회원 목록 조회
                        .requestMatchers("/error").permitAll()

                        // 회원 권한 변경(Role Update)은 관리자만 할 수 있어야 하므로 ADMIN 권한을 요구한다.
                        .requestMatchers(HttpMethod.PATCH, "/api/members/*/role").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/article/**").permitAll()   // 게시글 조회(GET)은 인증 없이 허용
                        .requestMatchers(HttpMethod.GET, "/api/articles/**").permitAll()  // 게시글 목록 조회(GET)도 인증 없이 허용
                        .requestMatchers(HttpMethod.GET, "/api/comment/**").permitAll()   // 댓글 조회(GET)은 인증 없이 허용
                        .requestMatchers("/api/article/**").hasAnyRole("ADMIN", "MEMBER") // 게시글 작성/수정/삭제는 ADMIN 또는 MEMBER 권한 필요
                        .requestMatchers("/api/comment/**").hasAnyRole("ADMIN", "MEMBER") // 댓글 작성/수정/삭제는 ADMIN 또는 MEMBER 권한 필요
                        .anyRequest().authenticated()                                     // 위에서 정의되지 않은 모든 요청은 인증 필요
                )

                // 인증/인가 실패 시 기본 HTML 응답 대신 JSON 응답으로 처리
                .exceptionHandling(exception -> exception
                        // 인증(Authentication) 실패 처리
                        // - JWT 토큰이 없는 경우
                        // - 토큰이 만료되었거나 위조된 경우
                        // - 인증 자체가 이루어지지 않았을 때 호출됨
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED); // 401
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");

                            // REST API 서버이므로 기본 HTML 에러 페이지 대신
                            // JSON 형식의 에러 응답을 직접 반환
                            response.getWriter().write(
                                    "{\"error\":\"UNAUTHORIZED\",\"message\":\"인증이 필요합니다.\"}"
                            );
                        })

                        // 인가(Authorization) 실패 처리
                        // - 인증은 되었으나(Role/권한은 있음)
                        // - 요청한 API에 접근할 권한이 없는 경우 호출됨
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(jakarta.servlet.http.HttpServletResponse.SC_FORBIDDEN); // 403
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.setCharacterEncoding("UTF-8");

                            // 권한 부족 시 클라이언트가 명확히 구분할 수 있도록
                            // JSON 형태의 에러 메시지 반환
                            response.getWriter().write(
                                    "{\"error\":\"FORBIDDEN\",\"message\":\"접근 권한이 없습니다.\"}"
                            );
                        })
                )

                // JWT 인증 필터를 UsernamePasswordAuthenticationFilter 앞에 배치
                // → 요청이 들어오면 가장 먼저 JWT 검증을 수행하도록 보장
                .addFilterBefore(
                        jwtAuthenticationFilter(),
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // 커스텀 필터인 JwtAuthenticationFilter 생성
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtUtility, customUserDetailsService);
    }

    // CORS 설정 - 허용할 프론트엔드 주소 - 허용할 HTTP Method - 허용할 요청 Header를 설정
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        // 요청을 허용할 프론트엔드 주소
        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173"
        ));

        // 허용할 HTTP Method
        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "PATCH",
                "DELETE",
                "OPTIONS"
        ));

        // 클라이언트가 보낼 수 있는 Header
        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        // 클라이언트가 응답에서 접근할 수 있는 Header
        configuration.setExposedHeaders(List.of(
                "Authorization"
        ));

        // 모든 API 주소에 위 CORS 설정 적용
        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
