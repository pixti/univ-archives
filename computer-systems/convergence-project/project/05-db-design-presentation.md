# 05. DB 설계 발표와 최종 요구사항 변경

[🏠 팀 프로젝트](README.md) · [◀ 04. 네트워크 설계 발표 안내](04-network-design-guide.md) · 다음: [06. 네트워크 프로그래밍 설계 발표 ▶](06-network-design-presentation.md)

---

> 출처: 블로그 9강 "DB 설계 발표" (2026-11-09), 첨부 「요구사항 변경.pptx」, 「crowdfunding-db_3.zip」(팀의 DB 파트 코드), 「과제2 수정.pptx」(네트워크 설계 과제 수정본 → [06](06-network-design-presentation.md)에 정리)

## 1. 최종 구현 요구사항 변경

DB 설계 발표 시간에 최종 구현 요구사항이 바뀌었다. 이해되지 않는 부분은 검사 후 질문한다. 번호는 [07의 기능 점검표](07-term-project-inspection.md#3-기능-구현-여부-점검표) 번호이다.

| 항목 | 기존 | 변경 |
|---|---|---|
| **요구사항 2** | 리워드 등록(리워드 등록 후 프로젝트 신청) | 리워드 등록(리워드 등록 후 프로젝트 신청) **– 대표 이미지 1개도 함께 등록** |
| 요구사항 추가 | — | 등록된 이미지를 다운로드했을 때, **원본 이미지와 다른 로컬 디렉터리**에 다운로드되는지 검사 |
| **요구사항 20** | 로그인 기능 | 채점 대상이 아니라 **검사를 위한 기본 조건**으로 간주 |
| 프로젝트 카테고리 | — | 하나의 프로젝트는 **하나의 카테고리**에 속한다. 검색 기능 검사를 위해 시스템에 두 개 이상의 카테고리가 있도록 사전 데이터를 준비한다. |
| **리워드 수량** | 리워드 하나 신청 | 한 번의 후원에서 하나의 리워드를 요청할 때, 그 리워드를 **"여러 개" 요청**할 수 있다. |

- 대표 이미지는 [4-1의 파일 저장 방법](../week04-db-design/4-1-transaction-and-db-design.md#6-파일-저장-방법)대로 **DB 테이블에 BLOB으로 직접 저장**한다. "다운로드"는 DB에서 바이트를 꺼내 다른 폴더에 파일로 쓰는 것이다.
- 수량 요청이 생기면서 후원 테이블에 `quantity`(신청 수량)가 필요하고, 동시성 제어는 "잔여 수량 ≥ 신청 수량"을 확인해야 한다(06의 이벤트 ② 참고).

## 2. 팀 DB 설계 (ERD)

블로그에 첨부한 팀의 DB 파트 코드(`crowdfunding-db_3`)의 `sql/schema.sql`을 ERD로 옮겼다. 11월 2일 [DB 검사](03-db-inspection-guide.md)에 쓴 설계이다.

```mermaid
erDiagram
    member ||--o{ project : "메이커가 등록 (maker_id)"
    member |o--o{ project : "관리자가 승인 (approved_by)"
    category ||--o{ project : "분류"
    project ||--|{ reward : "리워드 2개 이상"
    member ||--o{ funding : "서포터가 후원 (supporter_id)"
    project ||--o{ funding : "후원받음"
    reward ||--o{ funding : "선택됨 (reward_id, project_id)"
    funding ||--o| review : "후원 1건당 리뷰 1개"
    member ||--o{ project_like : "좋아요"
    project ||--o{ project_like : "좋아요 받음"

    member {
        bigint member_id PK "AUTO_INCREMENT"
        varchar login_id UK
        varchar password
        varchar role "MAKER / SUPPORTER / ADMIN"
        varchar name
        varchar phone
        varchar address
    }
    category {
        bigint category_id PK
        varchar name UK
    }
    project {
        bigint project_id PK "AUTO_INCREMENT"
        bigint maker_id FK
        bigint category_id FK
        varchar name
        text description
        bigint target_amount "CHECK > 0"
        date start_date
        date end_date "CHECK >= start_date"
        varchar approval_status "DRAFT/PENDING/APPROVED/REJECTED"
        varchar rejection_reason "NULL"
        datetime created_at
        bigint approved_by FK "NULL"
        datetime approved_at "NULL"
    }
    reward {
        bigint reward_id PK "AUTO_INCREMENT"
        bigint project_id FK
        varchar name
        text description
        bigint amount "후원 금액"
        int total_quantity "제공 가능 수량"
        int remaining_quantity "잔여 수량"
        date delivery_date "제공 시기"
        varchar image_name "대표 이미지"
        varchar image_type
        longblob image_data
    }
    funding {
        bigint funding_id PK "AUTO_INCREMENT"
        bigint supporter_id FK "UNIQUE(supporter_id, project_id)"
        bigint project_id FK
        bigint reward_id FK
        int quantity "신청 수량"
        bigint unit_amount "후원 당시 단가"
        varchar status "ACTIVE / CANCELLED"
        datetime funded_at
        datetime cancelled_at "NULL"
        varchar delivery_name "후원 시점 복사"
        varchar delivery_phone
        varchar delivery_address
    }
    review {
        bigint review_id PK "AUTO_INCREMENT"
        bigint funding_id FK, UK
        int rating "1~5"
        text content
        datetime created_at
    }
    project_like {
        bigint project_like_id PK "AUTO_INCREMENT"
        bigint member_id FK "UNIQUE(member_id, project_id)"
        bigint project_id FK
        datetime created_at
    }
```

| 테이블 | 담는 주제 | 주요 제약 |
|---|---|---|
| `member` | 사용자(메이커 · 서포터 · 관리자를 `role`로 구분) | `login_id` UNIQUE, `role` CHECK |
| `category` | 카테고리 | `name` UNIQUE |
| `project` | 펀딩 프로젝트 | FK 3개(메이커, 카테고리, 승인자), 목표 금액 > 0, 종료일 ≥ 시작일 |
| `reward` | 리워드(+ 대표 이미지) | `0 ≤ remaining_quantity ≤ total_quantity`, `UNIQUE(reward_id, project_id)` |
| `funding` | 후원(사건) | `UNIQUE(supporter_id, project_id)`, 복합 FK `(reward_id, project_id) → reward` |
| `review` | 리뷰와 별점 | `UNIQUE(funding_id)`, `rating BETWEEN 1 AND 5` |
| `project_like` | 좋아요 | `UNIQUE(member_id, project_id)` |

## 3. 4주차 설계 규칙과 연결해 보기

| 4주차 규칙 ([4-1](../week04-db-design/4-1-transaction-and-db-design.md#5-db-설계-기본-요소)) | 이 설계에서 |
|---|---|
| 테이블 하나 = 주제 하나 | 사용자, 프로젝트, 리워드, 후원, 리뷰, 좋아요를 각각 테이블로 나눴다. |
| 인조키(AUTO_INCREMENT, 크게) | 모든 PK가 `BIGINT`. 단, `category_id`는 팀이 정한 고정 번호라 AUTO_INCREMENT가 아니다. |
| PK와 FK 이름을 같게 | `project_id`, `reward_id`, `funding_id`는 같은 이름. `member`를 여러 역할로 참조하는 곳만 `maker_id`, `supporter_id`, `approved_by`처럼 역할 이름을 붙였다(같은 테이블을 두 번 참조하므로 이름이 같을 수 없다). |
| 1:N의 FK는 "다" 쪽 | `project.maker_id`, `reward.project_id`, `funding.*` 모두 "다" 쪽에 있다. |
| N:M은 중간 테이블, **비식별 관계** 권장 | 서포터–프로젝트(후원), 회원–프로젝트(좋아요)의 N:M을 `funding`, `project_like`로 풀었다. 둘 다 인조키 PK + FK 일반 속성 + `UNIQUE` 제약이다. "한 프로젝트에 한 번만 후원", "좋아요는 하나"라는 규칙은 UNIQUE가 지킨다. |
| 1:1의 FK 위치 | 후원–리뷰는 1:1(후원 1건당 리뷰 하나)이고, FK를 **대상 테이블**(`review.funding_id` + UNIQUE)에 뒀다. 정책이 "여러 리뷰"로 바뀌면 UNIQUE만 지우면 된다. |
| 계산된 필드를 두지 않는다 | 프로젝트의 총 펀딩 금액 · 서포터 수 · 달성률, 진행/마감, 성공/실패는 **저장하지 않고** 조회할 때 `SUM(quantity × unit_amount)`와 날짜로 계산한다. |
| 파일은 DB에 BLOB | `reward.image_data LONGBLOB` (요구사항 2 변경) |

💡 **참고:** 일부러 규칙에서 벗어난 곳도 있다.

- `reward.remaining_quantity`는 `total_quantity − 신청 수량 합`으로 계산할 수 있는 값이다. 그래도 저장하는 이유는 **동시성 제어** 때문이다. 이 값 하나에 행 잠금을 걸고 조건부로 줄이면(`… SET remaining_quantity = remaining_quantity - ? WHERE … AND remaining_quantity >= ?`) 동시에 신청해도 음수가 되지 않는다(일종의 역정규화).
- `funding.unit_amount`와 `delivery_*`는 다른 테이블 값을 복사한 것처럼 보이지만, "**후원한 그 시점**"의 금액과 배송지라는 별개의 사실이다. 나중에 회원이 주소를 바꿔도 이미 접수된 배송지는 바뀌면 안 된다.
- `funding`의 복합 FK `(reward_id, project_id) → reward(reward_id, project_id)`는 "고른 리워드가 그 프로젝트의 리워드인가"를 DB가 직접 보장한다. 이를 위해 `reward`에 `UNIQUE(reward_id, project_id)`를 두었다.

## 4. 상태 흐름

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 프로젝트 기본 정보 등록
    DRAFT --> PENDING: 리워드 등록 후 승인 신청
    PENDING --> APPROVED: 관리자 승인
    PENDING --> REJECTED: 관리자 거절 (사유 작성)
    REJECTED --> PENDING: 수정 후 재신청
    APPROVED --> [*]
```

- 승인된(`APPROVED`) 프로젝트의 **진행 / 마감**은 오늘 날짜와 `end_date`로, 마감된 프로젝트의 **성공 / 실패**는 총 펀딩 금액 ≥ `target_amount`로 계산한다(저장하지 않음).
- 후원은 `ACTIVE` ↔ `CANCELLED`. 취소한 후원은 다시 신청할 수 있으며, 이때 새 행을 만들지 않고 기존 행을 `ACTIVE`로 되살린다(`UNIQUE(supporter_id, project_id)`를 지키기 위해).

## 5. 동적 쿼리 (MyBatis)

[07](07-term-project-inspection.md)에서 프로젝트 검색 동적 쿼리는 반드시 MyBatis로 작성하라고 했다. 팀은 [5주차의 `@SelectProvider` + SQL 빌더](../week05-mybatis/5-1-mybatis.md#8-동적-sql-selectprovider) 방식으로 만들었다. 핵심만 줄이면 다음과 같다.

```java
public interface ProjectMapper {
    @SelectProvider(type = ProjectSqlProvider.class, method = "search")
    List<ProjectDTO> search(ProjectFilter filter);
}

public class ProjectSqlProvider {
    public String search(ProjectFilter filter) {
        SQL sql = new SQL()
                .SELECT("p.project_id AS projectId", "p.name AS name", "c.name AS categoryName" /* … */)
                .FROM("project p")
                .INNER_JOIN("category c ON c.category_id = p.category_id")
                .WHERE("p.approval_status = 'APPROVED'")       // 승인된 것만 공개
                .WHERE("p.start_date <= CURRENT_DATE");
        if (filter.getCategoryId() != null) sql.WHERE("p.category_id = #{categoryId}");
        if ("ONGOING".equals(filter.getPeriodStatus())) sql.WHERE("p.end_date >= CURRENT_DATE");
        if ("CLOSED".equals(filter.getPeriodStatus()))  sql.WHERE("p.end_date < CURRENT_DATE");
        if (filter.getKeyword() != null && !filter.getKeyword().isBlank())
            sql.WHERE("p.name LIKE CONCAT('%', #{keyword}, '%')");
        return sql.ORDER_BY("p.project_id DESC").toString();   // 기본: 최신순
    }
}
```

- 파라미터가 DTO 하나(`ProjectFilter`)이므로 `#{categoryId}`, `#{keyword}`는 그 DTO의 프로퍼티에서 꺼낸다.
- 컬럼에 `AS projectId`처럼 별칭을 붙여 `resultType`의 자동 매핑(카멜 케이스 필드)에 맞췄다.
