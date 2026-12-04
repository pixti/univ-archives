# 14-2. Git 기초

[🏠 14주차 학습 가이드](README.md) · [◀ 14-1. 소스 코드 버전 관리](14-1-version-control.md) · 다음 주차: [15주차 Git 개요 (2) — Git 활용 ▶](../week15-git-workflow/README.md)

---

## 1. Git(깃)

- **분산형 버전 관리 시스템(DVCS)** 소프트웨어이다.
- **탄생 배경**: 리눅스 커널 프로젝트는 2002년부터 상용 DVCS인 **BitKeeper**를 무료로 사용했다. 2005년 BitKeeper가 유료화를 요청하면서 관계가 틀어지자, **리누스 토발즈**(Linus Torvalds)가 직접 Git을 만들었고 지금까지 발전해 왔다.

### Git의 개발 목표

- 빠른 속도
- 단순한 구조
- 비선형적 개발(동시성): 수천 개의 동시 다발적인 브랜치
- 완벽한 분산
- Linux 커널 같은 대형 프로젝트에도 유용할 것(속도와 데이터 크기 측면)

### GitHub(깃허브)

- **클라우드 방식**으로 관리되는 버전 관리 시스템이다.
- 저장소를 자체 구축하지 않고 **빌려 쓰는** 클라우드 개념이다.
- 오픈 소스는 일정 부분 무료로 저장할 수 있고, 그렇지 않으면 유료로 사용한다.

```mermaid
flowchart TB
    H[("클라우드 저장소<br>GitHub")]
    A["로컬 저장소<br>(Git)"] <--> H
    B["로컬 저장소<br>(Git)"] <--> H
    C["로컬 저장소<br>(Git)"] <--> H
```

- ★ **Git**은 로컬에서 버전 관리를 운영하는 **도구**이고, **GitHub**은 Git 저장소를 클라우드 서버에서 제공하는 **서비스**이다(비유: 깃 = 커피, 깃허브 = 커피숍).
  - 다른 사람과 협업하거나 오픈 소스를 공유하고 의견을 받고 싶을 때는 GitHub을 쓰면 편리하다.
  - 혼자 작업하거나 폐쇄적인 범위 안에서 협업한다면 Git만 사용해도 된다.

### Git 다운로드

| 항목 | 주소 |
|---|---|
| 저장소 (안정화 버전 2.56.1) | https://git.kernel.org/pub/scm/git/git.git |
| Linux 버전 | https://git-scm.com/download/linux |
| Windows 버전 | https://gitforwindows.org , https://git-scm.com/download/win |
| Git for Windows SDK | https://github.com/git-for-windows/build-extra/releases/tag/git-sdk-1.0.8 |

---

## 2. Git의 데이터 관리: 스냅샷

| 구분 | 데이터 관리 방식 |
|---|---|
| **기존 VCS** | 각 파일의 변화를 시간순으로 관리한다. 즉 이전 버전과의 **차이(델타, Δ)** 를 저장한다. |
| **Git** | 데이터를 파일 시스템의 **스냅샷**으로 취급한다. 커밋할 때마다 그 순간의 전체 파일 상태를 저장한다. |

```text
[기존 VCS: 차이 저장]
          Version1  Version2  Version3  Version4  Version5
File A    A         Δ1                  Δ2
File B    B                             Δ1        Δ2
File C    C         Δ1        Δ2                  Δ3

[Git: 스냅샷 저장]
          Version1  Version2  Version3  Version4  Version5
File A    A         A1        A1        A2        A2
File B    B         B         B1        B1        B2
File C    C         C1        C2        C2        C3
```

- **스냅샷**(snapshot)은 특정 시점에 생성되는 복사본이다. 파일 시스템에서는 과거의 한 시점에 존재하던 파일과 디렉터리의 모임을 말한다.
- Git은 변경된 델타값만 저장하는 기존 시스템과 달리 **매 커밋 순간의 스냅샷**을 저장한다.
- 파일이 달라지지 않았다면 새로 저장하지 않고 **이전 상태의 파일에 대한 링크**만 저장한다(위 그림에서 바뀌지 않은 칸).

---

## 3. 거의 모든 명령을 로컬에서 실행

- 거의 모든 명령이 **로컬 파일과 로컬 데이터만** 사용한다.
- 프로젝트의 모든 히스토리가 로컬 디스크에 있으므로 히스토리 조회와 명령 실행 속도가 빠르다.
- 오프라인 상태에서도 문제없이 작업하고 커밋할 수 있다. 필요하다면 원격 저장소를 활용한다.

```mermaid
flowchart LR
    F["파일"] -- commit --> L[("로컬 저장소")]
    L -- push --> R[("원격 저장소")]
    R -- fetch --> L
    L -- merge --> F
    R -. pull = fetch + merge .-> F
```

---

## 4. Git의 데이터 무결성

- 저장할 데이터에 대해 **SHA-1 해시값**으로 **체크섬**을 만든다.
- 체크섬은 **40자 길이의 16진수 문자열**이다. 예: `24b9da6552252987aa493b52f8696cd6d3b00373`
- Git은 파일을 이름으로 저장하지 않고 **해당 파일의 해시**로 저장한다.
- 각 명령에서는 40자 체크섬 중 앞의 **6자리 정도만 사용해도** 식별할 수 있다.
- 💡 **SHA**(Secure Hash Algorithm)는 미국 국가안보국(NSA)이 설계한 안전한 해시 알고리즘으로, 미국 국가 표준으로 지정되었다.
  - MD5를 대체하는 용도로 쓰였다.
  - SHA-0, SHA-1은 충돌하는 값이 발견되어 안전하지 않은 것으로 판명되었으므로, SHA-256, SHA-512 사용이 권장된다.

---

## 5. 파일 관리를 위한 세 가지 상태

| 상태 | 의미 |
|---|---|
| **Committed** | 데이터가 로컬 데이터베이스에 안전하게 저장된 상태 |
| **Modified** | 수정한 파일 중에서 아직 커밋하지 않은 상태 |
| **Staged** | 현재 수정한 파일을 곧 커밋할 것이라고 표시한 상태 |

- 스냅샷 생성 단계: **원본 파일 → Modified → Staged → Committed**

### 세 가지 영역

```mermaid
sequenceDiagram
    participant W as Working Directory
    participant S as Staging Area
    participant R as .git directory (Repository)
    R->>W: checkout the project
    W->>W: modify
    W->>S: stage fixes
    S->>R: commit
```

| 영역 | 설명 |
|---|---|
| **Working Directory**<br>(워킹 트리) | 프로젝트의 특정 버전을 checkout한 것이다. Git 디렉터리 안의 압축된 데이터베이스에서 파일을 가져와 만든다. |
| **Staging Area** | Git 디렉터리 안에 있는 단순한 파일로, **곧 커밋할 파일에 대한 정보**를 저장한다. **Index**라고도 부르지만 Staging Area라는 명칭이 표준이 되어 가고 있다. |
| **.git directory**<br>(Repository) | Git이 프로젝트의 **메타데이터와 객체 데이터베이스**를 저장하는 곳으로, Git의 핵심이다. 다른 컴퓨터의 저장소를 clone할 때 만들어진다. |

---

## 6. 파일의 상태 변화 (Git File Lifecycle)

```mermaid
stateDiagram-v2
    direction LR
    state "Tracked (관리 대상 파일)" as T {
        Unmodified --> Modified: Edit the file
        Modified --> Staged: Stage the file
        Staged --> Unmodified: Commit
    }
    Untracked --> Staged: Add the file
    Unmodified --> Untracked: Remove the file
```

| 상태 | 의미 |
|---|---|
| **Untracked** | 관리 대상이 아닌 파일들 |
| **Unmodified** | 관리 대상이며, 수정하지 않은 파일들 |
| **Modified** | 관리 대상이며, 수정한 파일들 |
| **Staged** | 저장소에 기록(커밋)할 파일들 |

- 워킹 디렉터리의 파일은 크게 **Tracked**(관리 대상)와 **Untracked**(관리 대상 아님)로 나뉜다. Tracked 파일은 Unmodified, Modified, Staged 중 하나의 상태에 있다.
- 처음 저장소를 clone하면 모든 파일은 **Tracked이면서 Unmodified** 상태이다.
- 어떤 파일을 수정하면 Git은 그 파일을 **Modified** 상태로 인식한다.
- 실제로 커밋하려면 파일을 **Staged** 상태로 만들고, Staged 상태의 파일을 커밋한다.
- Git은 이 라이프사이클을 계속 반복한다.

---

## 7. Git 용어 정리

| 용어 | 의미 |
|---|---|
| **storage**(저장소) | 변경 이력 관리 대상 파일이나 디렉터리를 저장하는 장소. **Local Storage**는 관리 대상을 사용자 컴퓨터에, **Remote Storage**는 서버나 네트워크에 저장한다. |
| **branch** | 병렬로 진행되는 여러 버전을 관리하기 위한 분기점. 같은 저장소에서 각 지점별로 독립적인 버전 관리가 가능하다. |
| **checkout** | 현재 작업 중인 워킹 트리의 일부 혹은 전체를 업데이트하는 것 |
| **commit** | 파일을 추가하거나 변경한 내용을 storage에 저장하는 작업 |
| **push** | 파일을 추가하거나 변경한 내용을 remote storage에 업로드하는 것 |
| **fetch** | remote storage에서 branch의 head ref(최신 커밋 정보)를 가져오는 것 |
| **merge** | 현재 작업 중인 branch에 다른 branch를 합치는 것 |
| **fast-forward** | master branch의 내용을 다른 branch의 최신 내용으로 업데이트하는 작업 |
| **pull** | branch의 내용을 fetch한 후 merge하는 것 |
| **head** | branch의 제일 앞에 있는 commit을 가리키는 레퍼런스 |
| **HEAD** | 현재 branch를 지칭 |
| **index** | 변경 내역이 포함된 파일들의 모음 ('stage area'로 명칭이 바뀌고 있음) |
| **rebase** | 현재 branch를 다른 branch의 head로 이동시키는 것 |

- ⚠ **주의**: 강의 자료에는 checkout이 "clone과 동일"하다고 적혀 있으나, 두 명령은 다르다. **clone**은 원격 저장소 전체를 복제하여 새 로컬 저장소를 만드는 것이고, **checkout**은 이미 있는 저장소에서 특정 branch나 버전의 내용을 워킹 트리로 꺼내는 것이다.
- 💡 **참고**: **fast-forward**는 합치려는 branch가 현재 branch의 커밋을 모두 포함하고 있어서, 새 병합 커밋 없이 현재 branch의 포인터만 앞으로 이동시키는 병합 방식이다.
- ★ **pull = fetch + merge**이다.

---

## 참고 자료

- Scott Chacon, Ben Straub, *Pro Git*, Apress, 2014 — https://git-scm.com/book/en/v2
- 누구나 쉽게 이해할 수 있는 Git 입문 — https://backlog.com/git-tutorial/kr/
- Git의 역사 — https://git-scm.com/book/ko/v2 (시작하기 → 짧게 보는 Git의 역사)
