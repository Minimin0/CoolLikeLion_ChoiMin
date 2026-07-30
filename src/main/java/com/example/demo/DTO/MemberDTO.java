package com.example.demo.DTO;

import com.example.demo.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

public class MemberDTO {

    private MemberDTO() {
    }

    public static class Request {

        @Data
        @NoArgsConstructor
        public static class Create {
            private String userId;
            private String password;
            private String username;
        }

        @Data
        @NoArgsConstructor
        public static class Update {
            private String username;
            private String password;
        }

        @Data
        @NoArgsConstructor
        public static class Login {
            private String userId;
            private String password;
        }

        // 권한 변경 요청
        // RoleType은 Enum이므로 JSON 값이 Enum에 정의한 이름과 정확히 일치해야 한다.
        // 예) { "roleType": "ADMIN" }
        @Data
        @NoArgsConstructor
        public static class UpdateRole {
            private RoleType roleType;
        }
    }

    public static class Response {

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Member {
            private Long id;
            private String userId;
            private String username;
        }

        // 권한 변경 결과 응답
        // 변경된 권한과, 누가 변경했는지를 함께 담아 결과를 확인할 수 있게 한다.
        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class MemberRole {
            private Long id;
            private String userId;
            private RoleType roleType;
            private String changedBy;
        }

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class Result<T> {
            private T data;
        }
    }
}
