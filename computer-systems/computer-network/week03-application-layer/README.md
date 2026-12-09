# Week 03\~04: 응용 계층 (Chapter 2)

[🏠 컴퓨터네트워크](../README.md) · **3주차 학습 가이드** · 📑 [3-1](3-1-application-architectures.md) · [3-2](3-2-electronic-mail.md) · [3-3](3-3-dns.md)

[◀ 2-4. 네트워크 분류와 프로토콜](../week02-network-models/2-4-network-classification-and-protocols.md) · 다음: [3-1. 네트워크 응용의 원리 ▶](3-1-application-architectures.md)

컴퓨터네트워크(GA1010) 3\~4주차 정리이다. 교재 Chapter 2(Application Layer)의 2.1, 2.3, 2.4를 다룬다. 2.2(웹과 HTTP)는 수업에서 다루지 않았다.

| 표시 | 의미 |
|---|---|
| ⚠ **시험** / ⚠ **주의** | 시험 관련 안내, 헷갈리기 쉬운 부분 |
| 💡 **참고** | 이해를 돕는 보충 설명 |
| 📝 | 수업 중 질문과 설명 |

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 2.1 | [네트워크 응용의 원리](3-1-application-architectures.md) | 클라이언트-서버와 P2P, IP 주소와 포트 번호, 통신에 필요한 네 가지 값, 게이트웨이·DNS 설정, 전송 서비스 요구 사항, TCP와 UDP |
| 2.3 | [전자 메일](3-2-electronic-mail.md) | 메일 구성 요소, SMTP·POP3·IMAP의 방향, SMTP 명령과 예, 헤더·빈 줄·본문, MIME, multipart와 boundary, Base64 |
| 2.4 | [DNS](3-3-dns.md) | DNS 서비스, 계층 구조(root·TLD·책임 서버), 로컬 DNS(대행자), 반복·재귀 질의, 캐싱과 TTL, RR(A·NS·CNAME·MX), 레코드 등록 예(kit.com) |

## 핵심 정리

- 클라이언트-서버 구조에서 통신은 항상 클라이언트가 시작한다. 서버는 항상 켜져 있고 고정 IP를 가진다.
- 프로세스는 **IP 주소(3계층) + 포트 번호(4계층)** 로 식별한다. 통신에는 내 IP, 내 포트, 상대 IP, 상대 포트 네 가지가 필요하다. 서버 포트는 표준(HTTP 80, SMTP 25)이고 클라이언트 포트는 운영체제가 임의로 할당한다.
- **TCP**는 신뢰성(재전송), 흐름 제어, 혼잡 제어, 연결 지향을 제공한다. **UDP**는 이를 제공하지 않지만 빠르다.
- 메일은 SMTP로 밀어 보내고(push), POP3·IMAP으로 가져온다(pull). SMTP는 TCP 25번 포트, 7비트 ASCII, `CRLF.CRLF`로 끝을 표시한다.
- **MIME**은 헤더에 Content-Type과 인코딩 정보를 넣어 첨부 파일을 보낼 수 있게 한다. **Base64**는 3바이트를 6비트 4개로 나누어 문자로 바꾸고, 부족하면 0과 `=`로 채운다.
- **DNS**는 계층적 분산 데이터베이스이자 응용 계층 프로토콜이다. 로컬 DNS 서버가 대행자로서 반복 질의를 수행하고 결과를 TTL 동안 캐시한다.
- RR 형식은 (name, value, type, ttl)이다. value가 IP 주소인 것은 A 레코드뿐이고, NS는 네임 서버 이름, MX는 메일 서버 이름, CNAME은 진짜 이름이다.

---

[🏠 컴퓨터네트워크](../README.md) · **3주차 학습 가이드** · 📑 [3-1](3-1-application-architectures.md) · [3-2](3-2-electronic-mail.md) · [3-3](3-3-dns.md)

[◀ 2-4. 네트워크 분류와 프로토콜](../week02-network-models/2-4-network-classification-and-protocols.md) · 다음: [3-1. 네트워크 응용의 원리 ▶](3-1-application-architectures.md)
