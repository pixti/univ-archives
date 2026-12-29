# 3-3. DNS (Domain Name System)

[🏠 3\~4주차 학습 가이드](README.md) · [◀ 3-2. 전자 메일](3-2-electronic-mail.md) · 다음 주차: [5주차 데이터 흐름 ▶](../week05-data-flow/README.md)

---

## 1. DNS란

사람에게는 주민등록번호, 이름, 여권 번호처럼 여러 식별자가 있다. 인터넷의 호스트와 라우터에도 두 가지 식별자가 있다.

| 식별자 | 사용처 |
|---|---|
| IP 주소(32비트) | 데이터그램의 주소 지정에 사용한다. |
| 이름. 예: www.yahoo.com | 사람이 사용한다. |

질문: IP 주소와 이름을 서로 어떻게 대응시키는가? 그 답이 DNS이다.

**DNS(Domain Name System)** 는 다음 두 가지이다.

- **분산 데이터베이스**: 계층 구조로 배치한 많은 네임 서버로 구현한다. 호스트 이름(hostname)과 IP 주소를 쌍으로 저장한다.
- **응용 계층 프로토콜**: 호스트와 네임 서버가 통신하여 이름을 해석(resolve)한다. 즉 주소와 이름을 변환한다.
  - 인터넷의 핵심 기능이지만 응용 계층 프로토콜로 구현했다.
  - 복잡한 기능을 네트워크 "엣지"에 둔 예이다.

DNS는 서버이기도 하고 프로토콜이기도 하다. 저장하는 쪽에 초점을 두면 서버이고, 찾아서 돌려주는 쪽에 초점을 두면 프로토콜이다.

### 도메인 이름 (Domain Name)

- 인터넷에서 컴퓨터를 식별하는 호스트 이름이다.
- 사용자가 웹 사이트에 접속할 때 쓰며, 숫자로 된 IP 주소에 대응하는 문자열이다.

```text
     www   .  example  .  com
     ───      ───────     ───
   호스트 이름  2차 도메인   최상위 도메인(TLD)

     www   .  ebs  .  co  .  kr
     ───      ───     ──     ──
   호스트 이름  서브 도메인  2차 도메인  최상위 도메인
```

---

## 2. DNS 서비스

| 서비스 | 설명 |
|---|---|
| 호스트 이름 → IP 주소 변환 | DNS의 기본 기능이다. |
| **호스트 별칭**(host aliasing) | 정식(canonical) 이름과 별칭(alias) 이름을 대응시킨다. 이름이 여러 개일 수 있다. 예: 원래 회사 이름 s.com을 ss.com으로 바꾸었다면 s.com → ss.com → IP 주소 순으로 찾아 돌려준다. |
| **메일 서버 별칭**(mail server aliasing) | 도메인 이름으로 그 도메인의 메일 서버를 찾는다. |
| **부하 분산**(load distribution) | 웹 서버를 복제하면 하나의 이름에 여러 IP 주소가 대응한다. |

### 부하 분산

> 💡 **융합프로젝트 실습:** 자바의 `InetAddress.getAllByName()`으로 한 이름에 등록된 여러 IP를 직접 조회해 볼 수 있다([6-4 InetAddress 클래스](../../convergence-project/week06-socket-overview/6-4-socket-basics.md#5-inetaddress-클래스)).

트래픽을 분산하려고 서버를 증설하면, 즉 같은 서버의 복사본을 여러 대로 늘리면 IP 주소도 여러 개가 된다. DNS는 이름과 IP를 쌍으로 가진 데이터베이스이므로 한 이름에 여러 IP를 등록하면 된다.

- 같은 목적을 NAT로도 이룰 수 있다. 외부에는 공인 IP 하나만 보이고 NAT 장치가 사설 IP 서버들로 나눠 준다([11-1 NAT를 이용한 서버 트래픽 분산](../week11-ip-protocol/11-1-nat.md#5-nat를-이용한-서버-트래픽-분산)). 이것을 발전시킨 장비가 L4 · L7 스위치이다([14-5](../week14-link-layer/14-5-vlan-l4-l7-switch.md#5-layer-4--layer-7-스위치의-개념)).

```text
(s.com, A의 IP)
(s.com, B의 IP)    → s.com으로 들어오는 요청을
(s.com, C의 IP)      여러 서버로 나누어 보낸다.
(s.com, D의 IP)
```

### 왜 DNS를 중앙 집중으로 만들지 않는가

| 이유 | 설명 |
|---|---|
| 단일 실패 지점(single point of failure) | 서버 하나가 고장 나면 전체가 멈춘다. |
| 트래픽 양 | 모든 질의가 한 서버에 몰린다. |
| 먼 거리의 중앙 데이터베이스 | 멀리 있는 사용자는 지연이 크다. |
| 유지 보수 | 거대한 데이터베이스 하나를 계속 갱신해야 한다. |

결론: 확장되지 않는다(doesn't scale). 그래서 DNS 서버는 전 세계 여러 곳에 **분산**되어 있다.

---

## 3. 분산·계층 데이터베이스

DNS는 주소 체계(경북 → 구미시 → 옥계동)처럼 **계층적인 구조**이다.

```mermaid
flowchart TB
    root["Root DNS 서버"]
    root --> com["com DNS 서버"]
    root --> org["org DNS 서버"]
    root --> edu["edu DNS 서버"]
    root --> kr["kr DNS 서버"]
    com --> yahoo["yahoo.com<br/>DNS 서버"]
    com --> amazon["amazon.com<br/>DNS 서버"]
    org --> pbs["pbs.org<br/>DNS 서버"]
    edu --> poly["poly.edu<br/>DNS 서버"]
    edu --> umass["umass.edu<br/>DNS 서버"]
    kr --> ac["ac.kr DNS 서버"]
    kr --> co["co.kr DNS 서버"]
    ac --> kumoh["kumoh.ac.kr<br/>DNS 서버"]
    kumoh -.-> www["www<br/>(웹 서버)"]
    kumoh -.-> lms["lms<br/>(웹 서버)"]
    kumoh -.-> onekit["onekit<br/>(웹 서버)"]
```

- `.com`, `.net`, `.edu`, `.gov`, `.kr`, `.jp` 등은 모두 DNS 서버가 관리한다. `.kr` 아래의 `.ac`, `.co`도 각자 DNS 서버가 있다.
- 각 DNS 서버는 **바로 아래 단계만** 관리한다. 예를 들어 `.kr` 서버는 `.ac.kr` 서버의 이름과 IP, `.co.kr` 서버의 이름과 IP를 가지고 있다.
- `.com`, `.kr` 같은 최상위 도메인 서버는 **루트(root)** 서버가 관리한다. 루트 서버는 `.kr` 서버의 이름과 IP, `.com` 서버의 이름과 IP를 가지고 있다.
- `.ac.kr` 아래의 `kumoh.ac.kr`도 DNS 서버이다. 그러나 `kumoh` 앞의 `www`, `lms`, `onekit`은 DNS 서버가 아니라 특정 서비스를 제공하는 일반 서버(웹 서버 등)이다. 이보다 더 아래 단계는 없으며, 최종적으로 이 서버들의 IP 주소를 알아내야 한다.

www.amazon.com의 IP 주소를 찾는 과정(첫 번째 근사)은 다음과 같다.

1. 클라이언트가 루트 서버에 질의하여 com DNS 서버를 찾는다.
2. 클라이언트가 com DNS 서버에 질의하여 amazon.com DNS 서버를 찾는다.
3. 클라이언트가 amazon.com DNS 서버에 질의하여 www.amazon.com의 IP 주소를 얻는다.

마찬가지로 www.kumoh.ac.kr은 `root → kr → ac → kumoh → www` 순서로 물어본다.

### 루트 네임 서버 (Root name servers)

- 이름을 해석하지 못한 로컬 네임 서버가 연락한다.
- 루트 네임 서버의 동작
  - 이름 대응을 모르면 책임 있는(authoritative) 네임 서버에 연락한다.
  - 대응 정보를 얻는다.
  - 대응 정보를 로컬 네임 서버에 돌려준다.
- 전 세계에 **13개의 논리적 루트 네임 "서버"**(a\~m)가 있다. 각 "서버"는 여러 곳에 복제되어 있다. 예: a. Verisign(LA), i. Netnod(스톡홀름), k. RIPE(런던), m. WIDE(도쿄)

### TLD 서버와 책임 있는 서버

| 서버 | 설명 |
|---|---|
| **최상위 도메인(TLD, top-level domain) 서버** | com, org, net, edu, aero, jobs, museums 및 uk, fr, ca, jp 같은 모든 국가 최상위 도메인을 담당한다. 예: Network Solutions는 .com TLD를, Educause는 .edu TLD를 관리한다. |
| **책임 있는(authoritative) DNS 서버** | 기관이 직접 운영하는 DNS 서버이다. 기관이 가진 호스트의 이름과 IP 주소의 대응을 책임지고 제공한다. 기관이 직접 관리하거나 서비스 제공자가 관리할 수 있다. |

---

## 4. 로컬 DNS 네임 서버

- 계층 구조에 엄밀하게 속하지 **않는다**.
- 각 ISP(가정용 ISP, 회사, 대학)가 하나씩 가지고 있다. **기본 네임 서버**(default name server)라고도 한다.
- 호스트가 DNS 질의를 하면 질의는 로컬 DNS 서버로 간다.
  - 최근의 이름-주소 변환 쌍을 로컬 캐시에 가지고 있다. 다만 오래된 정보일 수 있다.
  - 프록시(대행자) 역할을 하며 질의를 계층 구조로 전달한다.

### 로컬 DNS 서버가 필요한 이유

PC A, PC B, PC C가 각자 `root → kr → ac → kumoh → www` 순으로 직접 물어보면 각 장치가 할 일이 너무 많다. 대행자가 있으면 다음과 같이 된다.

```mermaid
flowchart LR
    A["PC A"] --> L["로컬 DNS 서버<br/>(대행자)"]
    B["PC B"] --> L
    C["PC C"] --> L
    L -->|"①"| root["root"]
    L -->|"②"| kr["kr"]
    L -->|"③"| ac["ac.kr"]
    L -->|"④"| kumoh["kumoh.ac.kr"]
```

- 로컬 DNS 네임 서버가 대신 찾아서 결과만 돌려준다. 장치는 시키기만 하면 되므로 직접 물어보는 기능을 뺄 수 있고, 장치가 저렴해진다.
- 앞에서 길 찾기 기능을 빼서 장치가 저렴해진 것과 같은 원리이다.

| 대행자 | 대행하는 일 |
|---|---|
| IP 게이트웨이(기본 게이트웨이) | 길(경로) 찾기 |
| (로컬) DNS 서버 | IP 주소 찾기. 계층 구조에 속한 진짜 DNS 서버라기보다 IP를 찾아 주는 대행자이다. |

- 이 대행자를 찾아가는 것도 통신이다. 그래서 모든 PC와 스마트폰에는 **내 IP 주소, 게이트웨이 주소, DNS 서버 주소**가 설정되어 있어야 한다.

---

## 5. 이름 해석 방식: 반복 질의와 재귀 질의

예: cis.poly.edu의 호스트가 gaia.cs.umass.edu의 IP 주소를 원한다.

### 반복 질의 (iterated query)

연락받은 서버는 "나는 이 이름을 모르지만 이 서버에 물어봐라"라며 다음에 연락할 서버의 이름을 알려준다.

```mermaid
sequenceDiagram
    participant H as 요청 호스트<br/>cis.poly.edu
    participant L as 로컬 DNS<br/>dns.poly.edu
    participant R as Root DNS
    participant T as TLD DNS(.edu)
    participant A as 책임 DNS<br/>dns.cs.umass.edu
    H->>L: 1. gaia.cs.umass.edu?
    L->>R: 2. 질의
    R-->>L: 3. .edu TLD 서버에 물어봐라
    L->>T: 4. 질의
    T-->>L: 5. dns.cs.umass.edu에 물어봐라
    L->>A: 6. 질의
    A-->>L: 7. IP 주소
    L-->>H: 8. IP 주소
```

- 대행자(로컬 DNS)가 반복적으로 질의하는 방식이며, 실제로 사용하는 방식이다.

### 재귀 질의 (recursive query)

연락받은 네임 서버가 이름 해석의 부담을 진다.

```mermaid
sequenceDiagram
    participant H as 요청 호스트
    participant L as 로컬 DNS
    participant R as Root DNS
    participant T as TLD DNS
    participant A as 책임 DNS
    H->>L: 1. 질의
    L->>R: 2. 질의
    R->>T: 3. 질의
    T->>A: 4. 질의
    A-->>T: 5. IP 주소
    T-->>R: 6. IP 주소
    R-->>L: 7. IP 주소
    L-->>H: 8. IP 주소
```

- 계층의 위쪽(루트, TLD) 서버에 부하가 크게 몰린다.
- 대행자도 다른 서버에 질의를 넘기는 이 방식은 표준에 있지만 실제로는 사용하지 않는다.
- 호스트 → 로컬 DNS 구간은 로컬 DNS가 끝까지 찾아서 답을 주므로 재귀적이다. 로컬 DNS → 루트·TLD·책임 서버 구간은 반복 질의를 사용한다.

---

## 6. DNS 캐싱과 레코드 갱신

- 네임 서버는 어떤 이름의 대응 정보를 알게 되면 그 정보를 **캐시**한다. 대행자가 얻어 온 정보를 바로 삭제하지 않고 임시 저장하는 것이다.
  - 캐시 항목은 일정 시간(**TTL**, Time To Live)이 지나면 사라진다.
  - 로컬 네임 서버는 보통 TLD 서버 정보를 캐시하고 있다. 그래서 루트 네임 서버에는 자주 질의하지 않는다.
- 로컬 DNS 서버는 해석 과정의 각 단계에서 받은 응답(kr 서버, ac.kr 서버, kumoh.ac.kr 서버의 정보)을 모두 캐시한다. 그래서 `root → kr → ac → kumoh`를 이용한 뒤 `a.ac.kr`에 접속할 때는 캐시된 ac.kr 서버 정보를 바로 불러와 ac.kr 서버에 질의한다. root와 kr 단계를 건너뛴다.
- 캐시된 항목은 오래된 정보일 수 있다. DNS는 최선형(best effort) 이름-주소 변환이다.
  - 호스트의 IP 주소가 바뀌어도 모든 TTL이 만료될 때까지는 인터넷 전체에 알려지지 않을 수 있다.
- 갱신·통지 방식이 IETF 표준(RFC 2136)으로 제안되어 있다.

---

## 7. DNS 레코드

DNS는 **자원 레코드**(RR, Resource Record)를 저장하는 분산 데이터베이스이다.

> **RR 형식: (name, value, type, ttl)**

| type | name | value | 역할 |
|---|---|---|---|
| **A** | 호스트 이름 | **IP 주소** | 호스트 이름을 IP 주소로 대응시킨다. |
| **NS** | 도메인(예: foo.com) | 그 도메인의 **책임 네임 서버의 호스트 이름** | 해당 도메인의 권한 있는 네임 서버를 지정한다. |
| **CNAME** | 별칭 이름 | **정식(canonical, 진짜) 이름** | 별칭(가짜 이름)을 진짜 이름에 대응시킨다. 예: www.ibm.com의 진짜 이름은 servereast.backup2.ibm.com이다. |
| **MX** | 도메인 이름 | 그 도메인의 **메일 서버 이름** | 해당 도메인의 메일 서버를 지정한다. |

- value가 IP 주소인 것은 **type이 A일 때뿐**이다. 나머지 type의 value는 모두 이름이다.

---

## 8. DNS에 레코드 등록하기

### 예: kit.com

| 서비스 | 이름 | IP 주소 |
|---|---|---|
| DNS 서버 | ns.kit.com | 192.0.2.1 |
| 웹 서버 | www.kit.com, kit.com | 192.0.2.2 |
| 메일 서버 | mail.kit.com | 192.0.2.3 |

- 웹 서버의 호스트 이름은 관례적으로 **www**를 사용한다. 다른 서비스의 이름은 관리자가 정한다.

```mermaid
flowchart TB
    root["[root] DNS"] --> com["[com] DNS"]
    com -->|"① 등록: NS + A"| kit["[kit.com] DNS<br/>ns.kit.com"]
    kit -->|"② 등록"| mail["mail.kit.com<br/>(메일 서버)"]
    kit -->|"② 등록"| www["www.kit.com<br/>(웹 서버)"]
```

### ① 상위 DNS(.com TLD)에 등록하는 정보

새 도메인을 등록 대행 기관(registrar)에 등록하면서 책임 네임 서버의 이름과 IP 주소를 제공한다. 등록 기관은 .com TLD 서버에 RR 두 개를 넣는다.

| Type | Name | Value | 비고 |
|---|---|---|---|
| NS | kit.com | ns.kit.com | kit.com에 대한 권한을 ns.kit.com에 위임한다. |
| A | ns.kit.com | 192.0.2.1 | 상위 DNS에서 네임 서버의 IP를 바로 찾을 수 있도록 등록하는 레코드이다. |

- NS 레코드의 value는 이름이므로, 그 이름의 IP 주소를 알려 주는 A 레코드가 **한 쌍으로** 함께 등록된다.

### ② 자체 DNS(kit.com 책임 서버)에 등록하는 정보

| Type | Name | Value | 비고 |
|---|---|---|---|
| NS | kit.com | ns.kit.com | 이 네임 서버가 kit.com의 권한 있는 네임 서버임을 정의한다. |
| A | ns.kit.com | 192.0.2.1 | 네임 서버 자신의 IP 주소 |
| A | kit.com | 192.0.2.2 | 루트 도메인(kit.com)으로 접속할 때 연결될 웹 서버 IP |
| A | www.kit.com | 192.0.2.2 | www 서브 도메인으로 접속할 때 연결될 웹 서버 IP |
| MX | kit.com | mail.kit.com | @kit.com으로 오는 메일을 mail.kit.com 서버로 전달한다. |
| A | mail.kit.com | 192.0.2.3 | 메일 서버의 IP 주소 |

- 자체 DNS에도 NS 레코드가 있는 이유: "ns.kit.com이 실제로 관리하는 권한 있는 네임 서버가 맞다"는 자격 증명(Authoritative Answer) 역할을 한다. 일종의 문패이다.
- **메일 서비스**는 MX(도메인 → 메일 서버 이름)와 A(메일 서버 이름 → IP) **두 레코드가 한 쌍**으로 등록되어야 동작한다. 메일을 보내는 쪽은 받는 사람 주소의 도메인(kit.com)만 알기 때문에, MX로 메일 서버 이름을 먼저 알아내야 한다.
- **웹 서비스**는 사용자가 주소창에 www.kit.com처럼 서버 이름을 직접 입력한다. 그래서 이름이 무엇인지 따로 알려 줄 필요가 없고 A 레코드 **하나만** 등록하면 된다.

### 자체 DNS에 등록하는 정보 (CNAME 이용)

| Type | Name | Value | 비고 |
|---|---|---|---|
| NS | kit.com | ns.kit.com | 이 네임 서버가 kit.com의 권한 있는 네임 서버임을 정의한다. |
| A | ns.kit.com | 192.0.2.1 | 네임 서버 자신의 IP 주소 |
| A | kit.com | 192.0.2.2 | 루트 도메인으로 접속할 때 연결될 웹 서버 IP |
| **CNAME** | **www.kit.com** | **kit.com** | www로 접속하면 kit.com 웹 서버로 연결한다. |
| MX | kit.com | mail.kit.com | @kit.com으로 오는 메일을 mail.kit.com 서버로 전달한다. |
| A | mail.kit.com | 192.0.2.3 | 메일 서버의 IP 주소 |

- CNAME은 별칭(가짜 이름)을 진짜 이름에 대응시키는 레코드이다. 하나의 진짜 이름에 여러 별칭을 대응시킬 수 있다.

### 이름을 잘못 입력하거나 www를 생략하면

- kit.com을 kita.com으로 잘못 입력하면 DNS는 입력한 그대로 찾는다. 따라서 찾지 못한다.
- www.naver.com 대신 naver.com으로 입력해도 접속된다. DNS는 어떤 서비스를 원하는지 모르는 상태이지만, 일반적으로 도메인 자체(naver.com)의 A 레코드에 **웹 서버의 IP**를 등록해 두기 때문이다(위 표의 `A kit.com 192.0.2.2`).

---

[🏠 3\~4주차 학습 가이드](README.md) · [◀ 3-2. 전자 메일](3-2-electronic-mail.md) · 다음 주차: [5주차 데이터 흐름 ▶](../week05-data-flow/README.md)
