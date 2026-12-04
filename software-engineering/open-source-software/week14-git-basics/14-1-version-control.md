# 14-1. 소스 코드 버전 관리

[🏠 14주차 학습 가이드](README.md) · 다음: [14-2. Git 기초 ▶](14-2-git-basics.md)

---

## 1. 버전 관리 (Version Control)

- **버전 관리**(Version Control, Revision Control, Source Control)는 동일한 정보에 대한 여러 버전을 관리하는 것이다(Wikipedia).
  - 시간에 따른 **변경 사항**과 그 변경 사항을 **작성한 작업자**를 추적한다.
  - 팀 단위로 개발 중인 소스 코드나 설계도 등의 디지털 문서를 관리한다.
  - 변경 사항들에 숫자나 문자로 이뤄진 **'버전'** 을 부여해서 구분한다.
  - 이를 수행하는 시스템을 **VCS**(Version Control System)라 한다.

### 소프트웨어 버전 관리 (Software Version Management)

- 코드가 수정될 때마다 다른 파일로 저장하거나 수동으로 백업하는 것은 번거롭다.
- 소스 코드만을 관리하는 것을 주로 '버전 관리'라고 정의한다.
- 주요 기능: 특정 시점 및 변경 추적, 버전 관리, 협업을 위한 코드 공유, 접근 통제 등
- 어떤 부분이 수정되었는지 쉽게 볼 수 있고, 수정된 부분을 이전 버전으로 되돌리는(롤백) 기능이 있다. 코드 수정에 따른 위험을 줄이므로 개발자에게 필수적인 시스템이다.

### 소프트웨어 버전 관리 시스템 (Software Version Management System)

- 소스 코드가 **변경된 부분을 모두 기억**해 주는 소프트웨어 시스템이다.
- 종류: **Git**, **SVN**(SubVersioN), Mercurial, Bazaar 등
- 가장 많이 사용하는 버전 관리 시스템은 **Git**이다(강의 자료에는 버전 관리 시스템별 사용 추이를 비교한 그래프가 제시되어 있다).

---

## 2. 버전 관리 시스템(VCS)의 형태

| 형태 | 저장소 위치 | 특징 | 예 |
|---|---|---|---|
| **Local VCS** | 로컬 컴퓨터 | 오직 로컬에서만 변경된 부분(patch-set)을 버전 관리한다. 디렉터리를 이용한 파일 시스템이나 DB를 활용한다. **협업이 불가능**하다. | |
| **Centralized VCS**<br>(중앙 집중형, CVCS) | 중앙 서버 | 중앙 서버에 저장소를 두고 클라이언트의 요청에 따라 patch-set을 관리한다. **중앙 서버에 문제가 생기면 협업이 불가능**하다. | SVN |
| **Distributed VCS**<br>(분산형, DVCS) | 클라이언트와 서버 모두 | 클라이언트와 서버에 저장소를 두고 **동기화**를 통해 patch-set을 관리한다. 원격 저장소에 접근하지 못해도 **오프라인에서 작업**할 수 있다. | Git |

```mermaid
flowchart LR
    subgraph L["Local VCS"]
        direction TB
        LC["로컬 컴퓨터<br>(파일 + VCS DB)"]
    end
    subgraph C["Centralized VCS"]
        direction TB
        CS[("중앙 서버<br>CVCS DB")]
        CA["Computer A<br>(파일만)"] -- checkout --> CS
        CB["Computer B<br>(파일만)"] -- checkout --> CS
    end
    subgraph D["Distributed VCS"]
        direction TB
        DS[("서버<br>DVCS DB")]
        DA["Computer A<br>(파일 + VCS DB)"] <-- sync --> DS
        DB["Computer B<br>(파일 + VCS DB)"] <-- sync --> DS
    end
```

- ★ CVCS는 **저장소가 서버에만** 있고, DVCS는 **모든 클라이언트가 저장소 전체(히스토리 포함)를 복제**하여 가진다.

- 💡 중앙 집중형은 컴퓨터네트워크 [3-1](../../../computer-systems/computer-network/week03-application-layer/3-1-application-architectures.md#클라이언트-서버-구조)의 **클라이언트-서버** 구조와 같다. 분산형은 참여자마다 저장소 전체를 가지고 서로 주고받는다는 점에서 **P2P** 구조와 닮았다(실제로는 GitHub 같은 원격 저장소를 중심에 두는 경우가 많다).

---

## 3. SVN(Subversion)과 Git 비교

| SVN | Git |
|---|---|
| 중앙 집중 모델 | 분산 개발 모델 |
| 소규모 시스템 개발에 적합 | 대규모 시스템 개발에 적합 |
| 간단한 기능과 간편한 조작 | 높은 오픈 소스 활용과 다양한 기능 |
| 브랜치 병합 작업 부담이 큼 | 커밋할 때 메시지 필수 |
| 저장소 서버의 지속적 관리 필요 | 사설 저장소 이용에 대한 비용 발생 |
| 안정된 네트워크 환경 필요 | 사용법에 대한 학습 필요 |

```text
[SVN]  파일 ──commit──▶ 원격 저장소

[Git]  파일 ──commit──▶ 로컬 저장소(사용자 PC) ──push──▶ 원격 저장소
```

- SVN은 커밋하면 바로 원격(중앙) 저장소에 기록된다. Git은 먼저 **로컬 저장소에 커밋**하고, 필요할 때 원격 저장소로 **push**한다.
- Git의 원격 저장소를 제공하는 대표적인 서비스가 **GitHub**이다.
