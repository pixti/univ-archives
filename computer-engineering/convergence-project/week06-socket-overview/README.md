# Week 06: 네트워크 프로그래밍 개요와 소켓 기초

[🏠 융합프로젝트](../README.md) · **6주차 학습 가이드** · 📑 [6-1](6-1-network-programming-overview.md) · [6-2](6-2-protocol-design.md) · [6-3](6-3-java-io-streams.md) · [6-4](6-4-socket-basics.md) · [💻 예제 코드](code/README.md)

[◀ 5-1. SQL 매퍼 MyBatis](../week05-mybatis/5-1-mybatis.md) · 다음: [6-1. 네트워크 프로그래밍 개요 ▶](6-1-network-programming-overview.md)

융합프로젝트(GA1011) 6주차 정리이다. 5주차까지의 DB 프로그래밍에 이어, 자바 소켓 네트워크 프로그래밍을 시작한다. 네트워크 프로그래밍의 분류와 서버 구현 기술, 응용 프로토콜 설계 방법, 소켓 입출력의 바탕이 되는 자바 IO 스트림, 소켓과 인터넷 주소의 기초를 다룬다. 소켓 기초는 7주차 첫 시간에 배웠지만 6주차 슬라이드 묶음에 들어 있어 이 주차에 넣었다.

컴퓨터네트워크 과목의 계층 모델(2주차), DNS(3\~4주차), 주소와 포트(5주차), 전송 계층(6\~7주차) 내용과 이어진다.

| 표시 | 의미 |
|---|---|
| ★ | 시험에 나올 내용, 꼭 기억할 내용 |
| ⚠ **주의** | 자주 틀리는 부분, 슬라이드 오류 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 설명 · 질문 |

## 노트

| 차시 | 노트 | 주요 내용 |
|---|---|---|
| 6-1 | [네트워크 프로그래밍 개요](6-1-network-programming-overview.md) | 응용 · 트랜스포트 · 디바이스 드라이버 계층 프로그래밍, 클라이언트-서버 모델, TCP/UDP 서버(1:1과 1:N, 데이터 경계와 놀이기구 비유, UDP 크기 제한), Stateful/Stateless, Iterative/Concurrent(fork와 thread), 프로젝트 3계층 구조(TCP · Stateless · Concurrent) |
| 6-2 | [프로토콜 설계](6-2-protocol-design.md) | 구문 · 의미 · 타이밍, 채팅 예와 수신 결과, 설계 원칙, 텍스트 · 바이너리 · 혼합 형태(HTTP, UDP 헤더), 헤더 · 바디 · 트레일러, TLV, 로그인 프로토콜(TYPE · CODE · LENGTH, 재전송 횟수), 그룹 채팅 프로토콜(Version · CMD · USER ID), 바이트열 예 |
| 6-3 | [자바 IO 스트림](6-3-java-io-streams.md) | 스트림 개념과 분류, 기반 · 보조 스트림 체인, 표준 입출력, InputStream · OutputStream 메소드, -1의 의미(파일 끝 / 상대방 종료), flush, Buffered · Data 스트림, Reader · Writer, 인코딩(JDK 18+ UTF-8), BufferedReader.readLine, 스트림 연결 패턴 |
| 6-4 | [소켓 기초](6-4-socket-basics.md) | 소켓의 정의와 생성(소켓 객체 · 포트 번호), 송수신 과정, IP 주소와 포트 번호, 포트 구분(0\~1023 / 1024\~49151 / 49152\~65535), DNS와 InetAddress, 바이트 순서(빅 · 리틀 엔디안, 네트워크 바이트 순서), 객체 직렬화, 자료형 길이 |

## 핵심 정리

- **네트워크 프로그래밍의 분류**
  - 응용 계층(RPC · HTTP) / **트랜스포트 계층(소켓)** / 디바이스 드라이버 계층으로 나뉜다.
  - 이 과목은 소켓으로 TCP · UDP를 직접 쓰고, 응용 프로토콜도 직접 설계한다.
- **서버 구현 기술**
  - TCP(신뢰성, 클라이언트마다 소켓 1:1) / UDP(빠름, 소켓 하나로 1:N)
  - Stateful / **Stateless**(인터넷에서 일반적, HTTP)
  - Iterative / **Concurrent**(거의 모든 서버)
  - 팀 프로젝트는 **TCP · Stateless · Concurrent** 응용 서버 + JDBC DB 서버의 3계층 구조이다.
- ★ **데이터 경계**
  - TCP는 **데이터 경계가 없는 바이트 스트림**이라 보낸 단위와 받는 단위가 다를 수 있다.
  - 그래서 응용 프로토콜 헤더에 **길이(LENGTH) 필드**를 두어 메시지를 구분한다.
  - UDP는 데이터그램 단위로 경계가 유지되지만, 너무 크면 잘리거나 버려진다.
- ★ **프로토콜 설계**
  - 3요소: **구문**(무엇 - 포맷), **의미**(어떻게 - 해석과 동작), **타이밍**(언제 - 이벤트)
  - 기본 구조는 TLV(Type · Length · Value)이다.
  - 요청에는 성공/실패를 알리는 응답이 있어야 한다.
- **자바 IO 스트림**
  - 스트림은 바이트 단위 · 단방향 · FIFO이다.
  - 보조 스트림(Buffered, Data, InputStreamReader 등)은 기반 스트림에 연결해서 쓴다.
  - `read()`가 **-1**이면 파일에서는 끝, 소켓에서는 **상대방이 연결을 끊은 것**이다.
  - 버퍼 출력은 `flush()` / `close()`해야 나간다.
- **소켓과 포트**
  - 소켓은 응용 계층과 전송 계층 사이의 인터페이스이다.
  - 응용은 소켓 객체로, 전송 계층은 **포트 번호**(16비트)로 소켓을 구분한다.
  - ★ 포트: 잘 알려진 0\~1023, 등록된 1024\~49151, 동적 49152\~65535
- ★ **바이트 순서와 직렬화**
  - 네트워크 바이트 순서는 **빅 엔디안**이다.
  - 자바의 입출력(`DataOutputStream`)은 빅 엔디안이라 변환이 필요 없고, C/C++는 `htons` · `ntohl` 등으로 바꿔야 한다.
  - 자바 객체 직렬화는 자바끼리만 통한다.
  - 자바 String은 문자 수와 바이트 수가 다를 수 있다.

## 예제 코드

자세한 해설과 실행 결과는 [code/README.md](code/README.md)에 있다.

| 노트 | 파일 | 내용 |
|---|---|---|
| 6-3 | [IO_Example.java](code/README.md#io_examplejava---scanner로-표준-입력-읽기) | `Scanner`로 이름 · 나이 입력 |
| 6-3 | [ElapsedTime.java](code/README.md#elapsedtimejava---1바이트씩-파일-복사) | 1바이트씩 파일 복사: 5.4MB에 약 32초 |
| 6-3 | [ElapsedTimeBuffered.java](code/README.md#elapsedtimebufferedjava---버퍼-스트림으로-파일-복사) | 버퍼 스트림으로 파일 복사: 같은 파일에 약 16 ms |
| 6-4 | [InetAddress_Example.java](code/README.md#inetaddress_examplejava---호스트-이름으로-ip-주소-찾기) | 호스트 이름 → IP 주소 조회(localhost로 확인) |

## 실행 방법

```bash
cd computer-engineering/convergence-project/week06-socket-overview/code
java -Dstdout.encoding=UTF-8 ElapsedTime.java            # test.txt → copy.txt (30초 이상 걸린다)
java -Dstdout.encoding=UTF-8 ElapsedTimeBuffered.java
printf 'Kim 23\n' | java -Dstdout.encoding=UTF-8 IO_Example.java
printf 'localhost\n' | java -Dstdout.encoding=UTF-8 InetAddress_Example.java
```

- 복사 예제는 **`code/` 폴더에서** 실행해야 입력 파일 `test.txt`(같은 폴더, 5.4MB, MS949)를 찾는다. 실행하면 `copy.txt`가 생기며 지워도 된다.
- 키보드로 직접 입력하려면 `printf … |` 없이 실행한다. `InetAddress_Example`에 실제 도메인을 넣으면 인터넷 연결이 필요하고 결과는 네트워크마다 다르다.

---

[🏠 융합프로젝트](../README.md) · **6주차 학습 가이드** · 📑 [6-1](6-1-network-programming-overview.md) · [6-2](6-2-protocol-design.md) · [6-3](6-3-java-io-streams.md) · [6-4](6-4-socket-basics.md) · [💻 예제 코드](code/README.md)

[◀ 5-1. SQL 매퍼 MyBatis](../week05-mybatis/5-1-mybatis.md) · 다음: [6-1. 네트워크 프로그래밍 개요 ▶](6-1-network-programming-overview.md)
