# 1-1. 오픈 소스 소프트웨어 개념

[🏠 1주차 학습 가이드](README.md) · 다음: [1-2. 솔루션 맵, 기업, 커뮤니티 ▶](1-2-solution-map-companies-community.md)

---

## 1. 오픈 소스 소프트웨어의 등장 배경

- 소프트웨어는 컴퓨터가 등장한 이후 1980년대까지 하드웨어에 부수적으로 뒤따르는 존재였다.
- 오픈 소스 소프트웨어는 소프트웨어가 하드웨어와 분리되어 **상품화**되어 가는 과정에서 그 반작용으로 등장했다.
- 상업화 과정에서 소스 코드는 기업의 **영업 비밀**로 인식되어 비공개되었다.
  - 따라서 구매자는 소프트웨어 자체가 아니라, 소프트웨어를 **제한적으로 사용할 수 있는 권리**를 구매하는 것이다.

### 자유 소프트웨어 운동 (Free Software Movement)

| 연도 | 사건 |
|---|---|
| 1983 | **GNU(GNU's Not Unix) 프로젝트** 시작. 리처드 스톨먼(Richard Stallman)이 주도했으며, 컴파일러 · 편집기 · 디버거 · 빌드 도구 등을 개발하고 배포했다. |
| 1984 | **FSF(Free Software Foundation, 자유 소프트웨어 재단)** 설립 |
| 1989 | **카피레프트(CopyLeft) 운동** 전개, **GPL(General Public License)** 발표 |
| 1994 | **리눅스 커널 1.0** 출시. 리누스 베네딕트 토르발스(Linus Benedict Torvalds)가 개발했다. |

- **GNU**는 "GNU는 유닉스가 아니다"를 뜻하는 영어 표현 `GNU's Not Unix`의 머리글자를 딴 재귀적 약어이다.
- 리눅스의 마스코트는 펭귄 **턱스(TUX, 1996)** 이다.
- 자유 소프트웨어와 오픈 소스 소프트웨어를 함께 부를 때 **FOSS(Free & Open Source Software)** 라고 한다.

---

## 2. 오픈 소스 소프트웨어의 정의

- **소스 코드 공유 관점**: 소프트웨어의 프로그램 소스 코드를 공개하여 누구나 개량하고 재배포할 수 있는 소프트웨어이다.
- **저작권 관점**: 저작권은 존재하지만 저작권자가 소스 코드를 공개하여 누구나 자유롭게 사용, 복제, 수정, 활용할 수 있는 소프트웨어이다.
  - 단, **재배포할 때는 저작권자가 정한 라이선스 규정을 준수**해야 한다.
- 오픈 소스 소프트웨어(OSS) = 공개 소프트웨어(FS) = FOSS

### 소프트웨어의 분류

```mermaid
flowchart TD
    SW["소프트웨어"] --> C["비공개 SW<br/>(소스 코드 비공개)"]
    SW --> O["공개 SW"]
    C --> C1["상용 SW"]
    C --> C2["Freeware"]
    C --> C3["Shareware"]
    C --> C4["ADware"]
    O --> O1["Open Source Software"]
```

| 구분 | 설명 |
|---|---|
| 상용 SW | 비용을 내고 사용권을 구매하는 소프트웨어 |
| 프리웨어(Freeware) | 무료로 사용할 수 있지만 소스 코드는 공개하지 않는다. |
| 셰어웨어(Shareware) | 일정 기간이나 일부 기능만 무료로 쓰게 하고, 계속 쓰려면 비용을 내게 한다. |
| 애드웨어(ADware) | 광고를 보여 주는 대신 무료로 제공한다. |
| 오픈 소스 소프트웨어 | 소스 코드를 공개하여 사용 · 복제 · 수정 · 재배포를 허용한다. |

- 💡 **참고**: 프리웨어는 "무료"이지만 소스 코드가 비공개이므로 오픈 소스 소프트웨어가 아니다. 오픈 소스 소프트웨어의 기준은 가격이 아니라 **소스 코드 공개와 수정 · 재배포의 자유**이다.

---

## 3. 오픈 소스 소프트웨어의 조건 (OSI의 10가지 조건)

**OSI(Open Source Initiative)** 는 공개 소프트웨어의 활성화와 인증을 관장하는 비영리 기관이다. OSI는 오픈 소스 소프트웨어가 갖추어야 할 10가지 조건(Open Source Definition)을 제시했다.

| 번호 | 조건 | 의미 |
|---|---|---|
| 1 | 자유로운 재배포 (Free Redistribution) | 누구나 소프트웨어를 판매하거나 무료로 재배포할 수 있다. |
| 2 | 소스 코드 (Source Code) | 소스 코드를 포함하여 배포하거나, 소스 코드를 쉽게 얻을 수 있어야 한다. |
| 3 | 파생 저작물 (Derived Works) | 수정과 파생 저작물 작성을 허용하고, 같은 라이선스로 배포할 수 있어야 한다. |
| 4 | 원작자 소스 코드의 무결성 (Integrity of The Author's Source Code) | 원작자의 코드와 수정된 코드를 구분할 수 있도록 할 수 있다. |
| 5 | 개인 또는 집단에 대한 차별 금지 (No Discrimination Against Persons or Groups) | 특정 개인이나 집단을 사용에서 배제하지 않는다. |
| 6 | 특정 분야에서의 사용에 대한 차별 금지 (No Discrimination Against Fields of Endeavor) | 상업용, 연구용 등 사용 분야를 제한하지 않는다. |
| 7 | 라이선스 배포 (Distribution of License) | 재배포받은 사람도 추가 계약 없이 같은 권리를 갖는다. |
| 8 | 라이선스는 특정 제품에 한정되어서는 안 됨 (License must not be specific to a product) | 특정 배포판의 일부일 때만 권리가 생기게 해서는 안 된다. |
| 9 | 라이선스는 다른 소프트웨어를 제한해서는 안 됨 (License must not contaminate other software) | 함께 배포되는 다른 소프트웨어까지 오픈 소스가 되도록 강제해서는 안 된다. |
| 10 | 라이선스는 기술 중립적이어야 함 (License must be Technology-Neutral) | 특정 기술이나 인터페이스 방식을 전제로 해서는 안 된다. |

---

## 4. 오픈 소스 소프트웨어 라이선스

- **라이선스**는 OSS 개발자와 이용자 사이에 사용 방법과 조건의 범위를 명시한 **계약**이다.
- OSS를 이용하려면 개발자가 규정한 라이선스를 지켜야 하며, 위반하면 **라이선스 위반에 따른 법적 책임**을 져야 한다.
- OSI가 공식 인증한 공개 소프트웨어 라이선스는 약 80여 개이다.

### 주요 라이선스 비교

| 구분 | 무료 이용 가능 | 배포 허용 가능 | 소스 코드 취득 가능 | 소스 코드 수정 가능 | 2차적 저작물 재공개 의무 |
|---|:-:|:-:|:-:|:-:|:-:|
| GPL | ○ | ○ | ○ | ○ | ○ |
| LGPL | ○ | ○ | ○ | ○ | ○ |
| MPL | ○ | ○ | ○ | ○ | ○ |
| BSD license | ○ | ○ | ○ | ○ | X |
| Apache license | ○ | ○ | ○ | ○ | X |

- ★ 다섯 라이선스는 모두 무료 이용, 배포, 소스 코드 취득 · 수정을 허용한다. 차이는 **2차적 저작물을 다시 공개할 의무**에 있다. GPL, LGPL, MPL은 재공개 의무가 있고, BSD와 Apache는 없다.

**2차적 저작물을 배포할 때 공개해야 하는 범위**를 그림으로 보면 아래와 같다. 위에서 아래로 갈수록 조건이 느슨하다.

```mermaid
flowchart TD
    GPL["GPL<br/>GPL 코드를 일부라도 쓰면<br/>프로그램 전체 공개"] --> LGPL["LGPL<br/>라이브러리로 쓰기만 하면 공개 X (사용 사실만 명시)<br/>수정 · 파생 라이브러리는 공개"]
    LGPL --> MPL["MPL<br/>파일 단위 공개<br/>(MPL 코드가 들어간 파일만)"]
    MPL --> BA["BSD · Apache<br/>재공개 의무 없음"]
```

### 4.1 GNU GPL (General Public License)

- FSF(Free Software Foundation)에서 만든 자유 소프트웨어 라이선스이다.
- 프로그램을 개발할 때 **GPL 코드를 일부라도 사용하면 그 프로그램 전체에 GPL이 적용**된다.
- GPL 코드를 사용한 프로그램을 **개인 · 기관 · 단체 내부에서 사용**할 때는 소스 코드를 공개할 필요가 없다.
- GPL 코드를 사용한 프로그램을 어떤 형태로든(유료 · 무료) **외부에 공표(배포)할 때는 전체 소스 코드를 공개**해야 한다.

**예제**: 다음 소프트웨어 중 소스 코드 공개 대상은?

| SW | 구성 | 공개 대상 여부 |
|---|---|---|
| SW 1 | 자체 개발 코드 | 공개 의무 없음 |
| SW 2 | 자체 개발 코드 + GPL 코드 | GPL 코드를 사용했으므로 **전체 공개** |
| SW 3 | 자체 개발 코드 + GPL 파생 코드 | GPL 파생 코드를 사용했으므로 **전체 공개** |

### 4.2 GNU LGPL (Lesser General Public License)

- GPL보다 훨씬 **완화된(lesser) 조건**의 라이선스이다.
- LGPL 코드를 **정적 또는 동적 라이브러리로 사용**한 프로그램은 소스 코드를 공개하지 않아도 된다. 단, **LGPL 코드를 사용했다는 것을 명시**해야 한다.
- LGPL 코드를 **수정하거나 LGPL에서 파생된 라이브러리**를 개발하여 배포하는 경우에는 전체 코드를 공개해야 한다.

**예제**: 다음 소프트웨어 중 소스 코드 공개 대상은?

| SW | 구성 | 공개 대상 |
|---|---|---|
| SW 1 | 자체 개발 코드 + LGPL Lib. | LGPL 라이브러리를 그대로 사용했으므로 공개 의무 없음(사용 사실만 명시) |
| SW 2 | 자체 개발 코드 + LGPL 파생 Lib. | 파생 라이브러리를 공개해야 함 |
| SW 3 | 자체 개발 코드 + 수정된 LGPL Lib. | 수정된 라이브러리를 공개해야 함 |

### 4.3 MPL (Mozilla Public License)

- **넷스케이프(Netscape) 웹 브라우저**의 소스 코드를 공개하기 위해 개발된 라이선스이다.
- **MPL 원래의 소스 코드는 공개**해야 하지만, **새로운 파일에 작성된 소스 코드는 공개 의무가 없다**. 즉 공개 범위가 **파일 단위**로 정해진다.

**예제**: 배포 파일이 총 10개이다. 6개 파일은 자체 개발했고, 3개 파일은 MPL 원본을 복사했으며, 1개 파일은 자체 개발 코드에 MPL 코드를 일부 삽입했다. 소스 코드를 공개해야 하는 범위는?

- 자체 개발한 파일은 MPL의 적용을 받지 않으므로 공개하지 않아도 된다.
- MPL 원본 파일 3개는 소스 코드를 공개해야 한다.
- 자체 개발 코드에 MPL 코드를 일부 삽입한 파일 1개는 공개해야 한다.
- 따라서 **공개 대상은 4개 파일**(MPL 원본 3개 + MPL 코드를 삽입한 1개)이다.

### 4.4 BSD (Berkeley Software Distribution) License

- **캘리포니아 대학**이 관장하는 공개 라이선스 및 라이선스 문장이다.
- **소스 코드 공개 의무가 없으며**, 상용(상업적) 소프트웨어에서도 무제한 사용할 수 있다.
- 재배포할 때는 저작권 표시와 라이선스 문장을 유지해야 한다. 아래는 `License.txt`에 들어가는 BSD 라이선스 문장의 예이다.

```text
Copyright (c) 2026 se.kumoh.ac.kr
Redistribution and use in source and binary forms, with or without modification, are permitted
provided that the following conditions are met:
1. Redistributions of source code must retain the above copyright notice, this list of conditions
   and the following disclaimer.
2. Redistributions in binary form must reproduce the above copyright notice, this list of conditions
   and the following disclaimer in the documentation and/or other materials provided with the distribution.
THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND ANY EXPRESS OR IMPLIED
WARRANTIES, ... ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR ANY
DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES ... ARISING IN ANY WAY OUT OF
THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```

- 문장의 핵심은 다음 두 가지이다.
  - 소스 코드와 바이너리를 재배포할 때 위의 **저작권 표시, 조건 목록, 면책 조항을 유지**해야 한다.
  - 소프트웨어는 **"있는 그대로(AS IS)"** 제공되며, 사용으로 생긴 손해에 대해 저작권자는 책임지지 않는다.

### 4.5 Apache License

- **Apache Software Foundation**의 모든 소프트웨어에 적용되는 라이선스이다.
- BSD 라이선스와 같이 **소스 코드 공개 의무가 없다**.
- **"Apache"라는 이름의 상표권과 특허권**을 침해하지 않아야 한다.
- 소스 코드를 수정하여 배포하는 경우에는 **아파치 라이선스에 대한 정보**와 **아파치 재단에서 만든 소프트웨어임**을 밝혀야 한다. 이를 위해 `LICENSE` 파일과 `NOTICE` 파일을 함께 배포한다.

---

## 5. 소프트웨어 개발 단계에 따른 법적 보호 범위

소프트웨어는 **저작권, 특허권, 상표권, 영업 비밀** 등의 지적재산권으로 보호받을 수 있다. 개발 단계마다 적용되는 보호 수단이 다르다.

| 개발 단계 | 산출물 | 법적 보호 |
|---|---|---|
| 순서도 작성 | 알고리즘 | 특허를 출원하면 **특허권**으로 보호, **영업 비밀** 가능 |
| 프로그래밍 언어로 코딩 | 소스 코드 | **저작권**에 의한 보호, **영업 비밀** 가능 |
| 컴파일을 통한 실행 코드 생성 | 실행 코드 | **저작권**에 의한 보호. 실행 코드로 배포되므로 **영업 비밀 불가** |

---

## 6. 오픈 소스 소프트웨어의 중요성

### 6.1 비용 절감

- 유지보수 비용 절약 효과로 연간 약 1천억 원의 경제적 이득이 있다.
- 제품 개발 시간, 인력 등 개발 투입비를 절감할 수 있다.
- **총소유비용(TCO)** 은 시스템 도입 후 5년간의 비용으로 계산한다.
  - 5년간 총소유비용 = 초기 도입 비용 + 4년간 유지보수 비용

**정보 시스템 소프트웨어 영역별 평균 총소유비용** (단위: 만 원)

| 영역 | 비공개 SW | 공개 SW |
|---|--:|--:|
| DBMS | 16,326 | 5,931 |
| WAS | 15,476 | 5,356 |
| Web | 10,659 | 3,227 |
| OS | 12,095 | 5,485 |
| **계** | **54,556** | **19,999** (절감 비용 63.3%) |

| 영역 | 비공개 SW | 공개 SW |
|---|--:|--:|
| 가상화 | 26,000 | 12,000 |
| OS | - | 10,500 |
| Web/WAS | - | 11,833 |
| DBMS | - | 12,000 |
| DFS | 30,000 | 19,333 |
| 클라우드 관리 | 65,000 | 28,250 |
| **평균** | **40,333** | **15,653** (절감 비용 61.2%) |

### 6.2 시장 측면

- 독점적 시장 구조에서 비싼 상용 소프트웨어를 사용해야 하는 부담이 줄어든다.
- 불특정 다수에 의해 **품질이 검증된 소스 코드**를 사용할 수 있다.
- 2018년 국내 시장 규모는 2,337억 원(전년 대비 23.7% 증가)이며, 2022년까지 연평균 19.9% 성장하여 4,687억 원 규모가 될 것으로 예상되었다.
- 솔루션 분야별 시장 규모는 **OS/Server, Web/WAS, DB/DBMS** 순서이다.
