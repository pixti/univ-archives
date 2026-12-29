# 1-2. 오픈 소스 소프트웨어 솔루션 맵, 기업, 커뮤니티

[🏠 1주차 학습 가이드](README.md) · [◀ 1-1. 오픈 소스 소프트웨어 개념](1-1-oss-concepts.md) · 다음: [1-3. LINUX 실습 환경 구축 ▶](1-3-virtualbox-ubuntu-setup.md)

---

## 1. 오픈 소스 소프트웨어 솔루션 맵

솔루션 맵 체계도는 **4개 SW 그룹, 23개 솔루션 종류**로 구성된다.

| SW 그룹 | 솔루션 종류 |
|---|---|
| **시스템 SW (7)** | 운영체제, 스토리지, 가상화, 보안, SW 공학 도구, 데이터 관리, 자원 관리 |
| **미들웨어 (4)** | 분산 시스템 SW, Web 서버, WAS 서버, 클라우드 서비스 |
| **응용 SW (6)** | 영상 처리, 콘텐츠 배포, 자연어 처리, 협업 관리, BI/OLAP, ERP |
| **기타 (6)** | GIS, AI, LMS, 수치 제어, 공학 CFD, 라이선스 및 보안 취약점 검증 시스템 |

| 약어 | 의미 |
|---|---|
| BI / OLAP | Business Intelligence / On-Line Analytical Processing |
| GIS | Geographic Information System (지리 정보 시스템) |
| LMS | Learning Management System (학습 관리 시스템) |
| CFD | Computational Fluid Dynamics (전산 유체 역학) |

---

## 2. 오픈 소스 소프트웨어 기업들 (부문별 기술 지원 기업)

### 시스템 SW

| 부문 | 제품 수 | 주요 제품과 기술 지원 기업 |
|---|--:|---|
| 운영체제 | 12 | **Ubuntu Linux** (ubuntu.com): 그로윈, 네오클로바, 두타아이티, 락플레이스, 사이버테크, 세림티에스지, 아이티브레인, 에스유소프트, 오뉴이노베이션, 오에스에스랩 등 12곳<br>**Red Hat Enterprise Linux(RHEL)**: 그로윈, 네오클로바, 대보정보통신, 대신정보통신, 레드햇, 리눅스데이터시스템, 범일정보, 사이버테크 등 40곳<br>**Fedora** (fedoraproject.org): 세림티에스지, 케이엘정보통신 2곳<br>**Oracle Linux**: 래빗소프트, 리원에이스, 범일정보, 오픈소스컨설팅, 제티바이트 등 6곳 |
| 데이터 관리 | 21 | **CUBRID** (cubrid.com): 맨텍, 범일정보, 시스원, 큐브리드 등 7곳<br>**MariaDB** (mariadb.org): 리눅스데이터시스템, 범일정보 등 22곳<br>**MySQL** (dev.mysql.com): 리눅스데이터시스템, 대보정보통신 등 27곳<br>**Hadoop** (hadoop.apache.org): 세림티에스지, 케이엘정보통신 2곳 |
| 스토리지 | 4 | 그로윈, 레드햇, 리눅스데이터시스템, 영우디지탈, 퓨전데이터 등 17곳 |
| 가상화 | 3 | 레드햇, 리눅스데이터시스템, 범일정보, 한국오픈솔루션 등 23곳 |
| 보안 | 3 | 피로스인포, 서진디에스에이 등 2곳 |
| 자원 관리 | 14 | 레드햇, 리눅스데이터시스템, 영우디지탈, 뉴런시스템 등 18곳 |
| SW 공학 도구 | 10 | 대보정보통신, 대신정보통신, 덕풍정보기술, 케이엘정보통신 등 14곳 |

### 미들웨어

| 부문 | 제품 수 | 기술 지원 기업 |
|---|--:|---|
| 분산 시스템 SW | 9 | 핀스정보기술, 이노솔루텍, 뉴런시스템, 대보정보통신 등 7곳 |
| WEB 서버 | 5 | 대보정보통신, 대신정보통신, 케이엘정보통신, 레드햇 등 27곳 |
| WAS 서버 | 4 | 레드햇, 리눅스데이터시스템, 영우디지탈, 우리정보기술 등 35곳 |
| 클라우드 서비스 | 11 | 지앤클라우드, 대보정보통신, 유엔진솔루션즈, 레드햇 등 21곳 |

### 응용 SW

| 부문 | 제품 수 | 주요 제품과 기술 지원 기업 |
|---|--:|---|
| 영상 처리 | 1 | Hamonia MediaWeaver: 인베슘 1곳 |
| 콘텐츠 배포 | 3 | 넥스트이온, 오베네프, 에스이허브, 비씨티원, 블로그코디 5곳 |
| 자연어 처리 | 1 | FastCatSearch: 지앤클라우드 1곳 |
| 협업 관리 | 4 | 아이오차드, 유엔진솔루션즈, 케이엘정보통신, 리드어스 등 6곳 |
| BI/OLAP | 2 | 케이티디에스, 대신정보통신, 에이블정보기술, 유엔진솔루션즈 4곳 |
| ERP | 1 | Apache OFBiz (ofbiz.apache.org): 노블시스템 1곳 |

### 기타

| 부문 | 제품 수 | 주요 제품과 기술 지원 기업 |
|---|--:|---|
| GIS | 4 | 가이아쓰리디, 망고시스템, 지오로그, 락플레이스, 엔터프라이즈DB 5곳 |
| AI | 1 | TensorFlow: 대보정보통신 1곳 |
| LMS | 3 | 인베슘, 지노테크, 오베네프 3곳 |
| 공학 CFD | 1 | OpenFOAM (openfoam.org): 넥스트폼 1곳 |
| 수치 제어 | 1 | 제누이노 CNC: 니온소프트 1곳 |
| 라이선스 및 보안 취약점 검증 서비스 | 3 | 시놉시스, 엘에스웨어, 오에스비씨 3곳 |

---

## 3. 오픈 소스 소프트웨어 커뮤니티

| 커뮤니티 | 주소 | 설명 | 시작 · 규모 |
|---|---|---|---|
| **생활코딩** | goo.gl/BjjSh | 프로그래머와 일반인이 만나는 커뮤니티. 혼자 실습하며 프로그래밍을 학습할 수 있는 온라인 강의(HTML, CSS, JavaScript, jQuery, PHP, MySQL, Linux)를 제공한다. | 2011년, 회원 2,900여 명, 유튜브 구독자 18.3만 명 |
| **우분투 한국 커뮤니티** | ubuntu-kr.org | 우분투 공식 한국 지역팀으로, 회원들의 자발적 참여로 운영된다. 우분투 관련 매뉴얼을 번역하고, 우분투 환경을 최적화한 코분투를 제작 · 배포한다. | 2005년, 회원 17,000여 명 |
| **큐브리드** | cafe.naver.com/studycubrid.cafe | 오픈 소스 DBMS인 CUBRID의 사용자 커뮤니티. 한국 주도의 글로벌 오픈 소스 DBMS 개발이 목표이며, NHN DBMS 개발 랩과 플랫폼 개발팀이 참여한다. | 2007년, 회원 1,000여 명 |
| **KLDP** (Korean Linux Documentation Project) | kldp.org | 리눅스 문서 한글화 프로젝트를 자원봉사자들의 자발적 활동으로 진행한다('96\~). 최근에는 Open Source, Free Software 등의 문서도 한글화한다. 문서화 결과 검색 사이트는 KLDPWiki(wiki.kldp.org), 오픈 소스 개발자용 프로젝트 호스팅 사이트는 kldp.net이다. | 1996년\~ |
| **파이썬3 그룹** | groups.google.com/d/forum/python3 | Python 3에 대한 자유로운 질문과 답변을 나누는 것이 목적이다. | 2009년, 회원 200여 명 |
| **표준프레임워크 오픈커뮤니티** | open.egovframe.org | 행정안전부 주도의 전자정부 표준프레임워크 활성화 커뮤니티. 표준프레임워크의 자생적 진화 · 발전 생태계 조성이 목적이며, 공공 SI 프로젝트에 참여하는 개발자들이 주요 회원이다. | 2010년, 회원 5,300여 명 |
| **한국스프링사용자모임** | www.ksug.org | 스프링 프레임워크에 대한 한국 사용자들의 온 · 오프라인 모임. 공개 소프트웨어 관련 정책과 시장 활성화를 논하는 개발자 커뮤니티이다. | 2007년, 회원 1,000여 명 |
| **EVA (Evangelism)** | www.devpia.com/net2/evacast/ | 디자인 패턴과 소프트웨어 공학 지식을 외부에 알리는 것이 목적이다. 소프트웨어 공학, 아키텍처, facebook, Android 등 다양한 도메인의 회원이 90여 개 이상의 무료 webcast를 공유하고, 잡지 기고, 패턴 만들기 등의 활동을 한다. | 2003년 |
| **JBoss User Group** | cafe.naver.com/jbossug | 오픈 소스 WAS인 JBoss에 대한 국내 개발자 커뮤니티. JBoss 정보 제공, 기술적 이슈 질의응답, 스터디, 교육 등을 진행한다. | 2002년, 회원 4,500여 명 |
| **JCO** | www.javacommunity.org | Java 관련 16개 커뮤니티의 연합체 성격의 커뮤니티. 소속 커뮤니티는 사실상 유명무실하다. | - |

JCO 소속 커뮤니티: OKJSP(www.okjsp.pe.kr), 자바스터디(www.javastudy.co.kr), 자바서비스넷(www.javaservice.net), 자바카페(javacafe.or.kr), 자바모델링(javamodeling.com), 자바캔(javacan.madvirus.net), 오브젝트월드(objectworld.org), 파란자바(club.paran.com/java), 아첸자바(www.artszen.org), JBoss User Group

---

## 4. 실습 준비: 가상 머신 관리자와 리눅스 설치 파일

1주차 끝에서 다음 실습을 위해 설치 파일을 준비한다. 자세한 설치 과정은 [1-3. LINUX 실습 환경 구축](1-3-virtualbox-ubuntu-setup.md)에서 다룬다.

- **VirtualBox 다운로드**: https://www.virtualbox.org/wiki/Downloads 에서 platform package의 `Windows hosts`를 선택한다(`VirtualBox-7.2.14-174565-Win.exe`). extension pack은 내려받지 않는다.
- **리눅스 배포판 ISO 이미지 다운로드**: Ubuntu 26.04 LTS(https://ubuntu.com/download/desktop, `ubuntu-26.04-desktop-amd64.iso`). LTS(Long Term Support) 정보는 https://wiki.ubuntu.com/Releases 에서 확인한다.

---

## 연습문제

**01.** 오픈 소스 소프트웨어 솔루션 맵의 4개 SW 그룹을 쓰고, 그룹마다 솔루션 종류를 두 가지씩 쓰시오.

<details><summary>풀이</summary>

| SW 그룹 | 솔루션 종류 (예) |
|---|---|
| 시스템 SW (7) | 운영체제, 스토리지, 가상화, 보안, SW 공학 도구, 데이터 관리, 자원 관리 |
| 미들웨어 (4) | 분산 시스템 SW, Web 서버, WAS 서버, 클라우드 서비스 |
| 응용 SW (6) | 영상 처리, 콘텐츠 배포, 자연어 처리, 협업 관리, BI/OLAP, ERP |
| 기타 (6) | GIS, AI, LMS, 수치 제어, 공학 CFD, 라이선스 및 보안 취약점 검증 시스템 |

</details>

**02.** 다음 제품이 솔루션 맵에서 어느 SW 그룹, 어느 솔루션 종류에 속하는지 쓰시오.

> Ubuntu Linux, MariaDB, TensorFlow, Apache OFBiz

<details><summary>풀이</summary>

- Ubuntu Linux: 시스템 SW, 운영체제
- MariaDB: 시스템 SW, 데이터 관리
- TensorFlow: 기타, AI
- Apache OFBiz: 응용 SW, ERP

</details>

**03.** KLDP가 하는 일과, KLDP가 운영하는 두 사이트(KLDPWiki, kldp.net)의 용도를 쓰시오.

<details><summary>풀이</summary>

- **KLDP**(Korean Linux Documentation Project): 자원봉사자들이 리눅스 문서를 한글화하는 프로젝트이다. 최근에는 Open Source, Free Software 문서도 한글화한다.
- **KLDPWiki**: 문서화 결과를 검색하는 사이트
- **kldp.net**: 오픈 소스 개발자를 위한 프로젝트 호스팅 사이트

</details>

---

[🏠 1주차 학습 가이드](README.md) · [◀ 1-1. 오픈 소스 소프트웨어 개념](1-1-oss-concepts.md) · 다음: [1-3. LINUX 실습 환경 구축 ▶](1-3-virtualbox-ubuntu-setup.md)
