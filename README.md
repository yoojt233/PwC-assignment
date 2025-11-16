# 공유 ToDo 리스트 API 서버

Java/Spring Boot 기반의 공유 ToDo 리스트 백엔드 API 서버입니다.
JWT 토큰 인증을 기반으로 사용자의 ToDo를 관리하며, 강력한 필터링 및 타인에게 공유하는 기능을 제공합니다.

---

## 1. ✨ 주요 기능 (요구 사항)

* **ToDo 관리**: ToDo 생성, 조회, 수정, 삭제 (CRUD)
* **소유권**: ToDo는 생성한 소유자(Owner)만 수정/삭제 가능
* **읽기 전용 공유**: ToDo를 다른 사용자에게 **조회만 가능한 상태**로 공유 (`POST /todo/{id}/share`)
* **다중 공유 관리**: 여러 사용자에게 동시에 공유하거나, 여러 사용자의 공유를 동시에 취소 (`DELETE /todo/{id}/unshare`)
* **태그**: `Tag`를 이용한 ToDo 카테고리 분류
* **D-Day**: 마감일(`dueDate`) 기준 `D-Day` 자동 계산
* **순서 변경**: ToDo 항목의 `priority` (우선순위) 관리
* **필터링**:
    * **"내가 볼 수 있는 모든 ToDo"** (내가 소유 + 나에게 공유된) 목록 조회
    * 목록 내에서 **소유자(ownerId)**, **태그(tags)**, **완료 여부(completed)** 로 다중 필터링

---

## 2. 🛠️ 기술 스택

* **언어**: Java 17+
* **프레임워크**: Spring Boot 3.x
* **인증**: Spring Security, JWT (JSON Web Token)
* **데이터**: Spring Data JPA, Hibernate 6.x, RDB (MySQL)
* **유틸리티**: Lombok, ModelMapper (`STRICT` 전략)
* **빌드**: Gradle (또는 Maven)

---

## 3. 📂 프로젝트 패키지 구조

본 프로젝트는 `request`/`response`(VO)를 `controller` 계층에서 사용하고, `service` 계층의 데이터 전달을 위해 `dto`를 별도로 분리하는 아키텍처를 따릅니다.

```

com.pwc.assignment
├── AssignmentApplication.java
│
├── domain                  // 1. 도메인 (엔티티, Enum)
│   ├── Role.java
│   ├── SharedToDoEntity.java
│   ├── TagEntity.java
│   ├── ToDoEntity.java
│   └── UserEntity.java
│
├── controller              // 2. 컨트롤러 (Web Layer)
│   ├── ToDoController.java
│   └── UserController.java
│
├── request                 // 3. Request VOs (Controller Input)
│   ├── LoginRequest.java
│   ├── SharedRequest.java
│   ├── SignRequest.java
│   ├── ToDoCreateRequest.java
│   └── ToDoUpdateRequest.java
│
├── response                // 4. Response VOs (Controller Output)
│   ├── LoginResponse.java
│   ├── SharedResponse.java
│   ├── SignResponse.java
│   └── ToDoResponse.java
│
├── dto                     // 5. DTO (Internal, Service Layer)
│   ├── SharedDto.java
│   ├── ToDoCommonUpdateDto.java
│   ├── ToDoCreateDto.java
│   └── UserDto.java
│
├── service                 // 6. 서비스 (Interface)
│   ├── TagService.java
│   ├── ToDoService.java
│   └── UserService.java
│
├── service.impl            // 7. 서비스 (Implementation)
│   ├── TagServiceImpl.java
│   ├── ToDoServiceImpl.java
│   └── UserServiceImpl.java
│
├── repository              // 8. 리포지토리 (Data Layer)
│   ├── SharedToDoRepository.java
│   ├── TagRepository.java
│   ├── ToDoRepository.java
│   ├── UserRepository.java
│   └── spec  
│       └── ToDoSpecification.java
│
└── global                  // 9. 전역 설정 (Cross-Cutting)
├── config
│   ├── AppConfig.java
│   └── SecurityConfig.java
├── security
│   ├── CustomUserDetails.java
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtTokenProvider.java
└── exception
├── ErrorCode.java
├── ErrorResponse.java
└── GlobalExceptionHandler.java

````

---

## 4. 🗃️ 데이터베이스 설계 (ERD)
![ERD](image/erd.png)

### Table

* **users** : UserEntity과 직접 매핑되는 테이블. todo_list와 1:N으로 참조, shared_todo와 1:N으로 참조
* **todo_list** : ToDoEntity와 직접 매핑되는 테이블. owner_id 컬럼이 users의 id를 가리킨다. shared_todo와 1:N으로 참조
* **shared_todo** : SharedToDoEntity와 직접 매핑되는 테이블. users와 todo_list 간의 공유 관계를 위한 join 테이블로 todo_list의 id와 users의 id를 FK로 가진다.
* **tags** : TagEntity와 직접 매핑되는 테이블
* **todo_list_tags** : tags와 todo_list의 N:M 관계를 위한 중간 join 테이블. Entity에서 직접 매핑되는 테이블은 없다. JPA에서 자동으로 생성하고 관리한다.

### Entity

* **UserEntity**: 사용자 정보
* **ToDoEntity**: ToDo 상세 정보 (Soft Delete를 위한 `@SQLRestriction("deleted_at IS NULL")` 적용)
* **TagEntity**: 태그 정보
* **SharedToDoEntity**: `ToDo`와 `User`를 잇는 N:M 조인 엔티티 (공유 관계)

### 주요 관계

* `ToDoEntity` ↔ `UserEntity` (소유자): **M:1** (`owner`)
* `ToDoEntity` ↔ `TagEntity`: **M:N** (`@ManyToMany`를 통한 `todo_tag` 조인 테이블)
* `ToDoEntity` ↔ `SharedToDoEntity`: **1:N** (`@OneToMany`)
* `UserEntity` ↔ `SharedToDoEntity`: **1:N** (`@OneToMany`)

---

## 5. 📡 API 명세

모든 API는 `http://localhost:8080`을 기준으로 하며, `/user/**`를 제외한 모든 API는 `Authorization: Bearer <JWT Token>` 헤더가 필요합니다.

### 👤 User (인증)

| 기능 | Method | URL | Auth | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **회원가입** | `POST` | `/user` | ✕ | `SignRequest` | `201 CREATED` (SignResponse) |
| **로그인** | `POST` | `/user/login` | ✕ | `LoginRequest` | `200 OK` (LoginResponse with Token) |

### 📝 ToDo (핵심 기능)

| 기능 | Method | URL | Auth | Request Body | Response |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **ToDo 생성** | `POST` | `/todo` | O | `ToDoCreateRequest` | `201 CREATED` (ToDoResponse) |
| **ToDo 조회** | `GET` | `/todo/{id}` | O | X | `200 OK` (ToDoResponse) |
| **ToDo 목록 조회** (필터링) | `GET` | `/todo` | O | ✕ (Query Params) | `200 OK` (List<ToDoResponse>) |
| **ToDo 부분 수정** | `PATCH` | `/todo/{id}/update` | O | `ToDoUpdateRequest` | `200 OK` (ToDoResponse) |
| **ToDo 완료/복구** | `PATCH` | `/todo/{id}/complete` | O | ✕ | `200 OK` (ToDoResponse) |
| **ToDo 삭제** (Soft Delete) | `DELETE` | `/todo/{id}/delete` | O | ✕ | `200 OK` (Void) |
| **ToDo 공유 추가** | `POST` | `/todo/{id}/share` | O | `SharedRequest` | `200 OK` (SharedResponse) |
| **ToDo 공유 취소** | `DELETE` | `/todo/{id}/unshare` | O | `SharedRequest` | `200 OK` (Void) |

---

## 6. 🚀 Application.yaml

**`application.yaml` 설정**
    `src/main/resources/application.yaml` (또는 `.yml`) 파일을 열고, 본인의 환경에 맞게 DB 정보와 JWT 비밀키를 설정합니다.

    spring:
      datasource:
        url: jdbc:mysql://localhost:3306/{DB이름}?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8
        username: {DB_유저명}
        password: {DB_비밀번호}
    
    # ... (JPA, Hibernate 설정)
    
    # JWT 비밀키 (필수)
    security:
      jwt:
        token:
          key: {base64로 인코딩된 256비트 이상의 매우 긴 문자열}
          length: 3600000 # 1시간 (ms)
