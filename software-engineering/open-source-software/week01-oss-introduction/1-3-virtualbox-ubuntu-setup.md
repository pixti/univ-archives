# 1-3. LINUX 실습 환경 구축 (VirtualBox, Ubuntu)

[🏠 1주차 학습 가이드](README.md) · [◀ 1-2. 솔루션 맵, 기업, 커뮤니티](1-2-solution-map-companies-community.md) · 다음 주차: [3주차 LINUX 개요 ▶](../week03-linux-introduction/README.md)

---

## 1. 가상 머신 관리자 설치: VirtualBox

### 1.1 VirtualBox 내려받기

- 내려받기 주소: https://www.virtualbox.org/wiki/Downloads
- platform package에서 `Windows hosts`를 선택한다. 내려받는 파일은 `VirtualBox-7.2.14-174565-Win.exe`(7.2.14, 2026/08/11)이다.
- extension pack은 내려받지 않는다.

### 1.2 Hyper-V 끄기

- **Hyper-V**는 MS-Windows에 내장된 가상 머신 기능이다(Windows 10 Pro / Enterprise / Education 64bit에만 있음).
- VirtualBox와 충돌할 수 있으므로 끈다.
  1. [찾기] → [Windows 기능 켜기/끄기]를 실행한다.
  2. 목록에서 Hyper-V의 체크를 해제하고 [확인]을 누른다.

### 1.3 BIOS에서 CPU 가상화 기능 확인

- 가상 머신에서 멀티코어 CPU 기능을 사용하려면 BIOS에서 **"가상화 지원"을 활성화**해야 한다.
- 부팅할 때 BIOS 진입 키(F2, DEL, ESC, F1, F10, F11, F12 등)를 누른다.
- **Intel VT-x** 또는 **AMD-V** 항목을 `Enable`로 바꾼다.

### 1.4 VirtualBox 용어

| 용어 | 의미 |
|---|---|
| **호스트 컴퓨터**(Host Computer) | VirtualBox가 설치되는 물리적인 하드웨어 |
| **호스트 운영체제**(Host OS) | VirtualBox가 설치된 컴퓨터에서 사용 중인 운영체제 |
| **가상 머신**(Virtual Machine) | VirtualBox가 게스트 운영체제를 위해 생성한 가상의 컴퓨터 |
| **게스트 운영체제**(Guest OS) | VirtualBox로 생성한 가상 머신 안에서 동작하는 운영체제 |

네 용어의 관계를 층으로 쌓아 보면 아래와 같다. 오른쪽은 각 층에서 해 둘 설정이다.

![가상화 구조: 호스트 컴퓨터 위에 호스트 OS, 그 위에 VirtualBox, VirtualBox 위에 가상 머신과 게스트 OS](images/vm-stack.svg)

### 1.5 VirtualBox 설치

- 내려받은 `VirtualBox-7.2.14-174565-Win.exe`를 실행한다.
- 모든 설치 단계에서 [Next]를 누른다.
- 관련 장치 드라이버의 설치 여부를 물으면 모두 [설치]를 누른다.

---

## 2. VirtualBox 환경 설정

- **가상 머신 기본 폴더 설정**: [파일] → [환경설정] → [Expert] → [일반]에서 `기본 머신 폴더`를 지정한다.
  - 시스템 드라이브에는 두지 않는 것이 바람직하다.
  - HDD보다 SSD에 저장해야 더 빠르게 동작한다.
- **호스트 키 조합 설정**: [파일] → [환경설정] → [Expert] → [입력]의 `가상머신(M)` 탭에서 `호스트 키 조합`을 `Shift + Ctrl`로 설정한다.

---

## 3. 가상 머신 생성

### 3.1 리눅스 운영체제 내려받기

- 설치할 리눅스 배포판 ISO 이미지: **Ubuntu 26.04 LTS** (https://ubuntu.com/download/desktop)
- 파일 이름: `ubuntu-26.04-desktop-amd64.iso`
- LTS(Long Term Support) 정보: https://wiki.ubuntu.com/Releases

### 3.2 리눅스 가상 머신 생성

[머신] → [새로 만들기(N)] 메뉴 또는 "새로 만들기" 도구 버튼을 누른다.

| 항목 | 설정값 |
|---|---|
| 운영체제 이름 | Ubuntu 26.04 |
| 종류 / 버전 | Linux / Ubuntu (64-bit) |
| 메모리 크기 | 6144 MB (6 GB) |
| 하드 디스크 파일 종류 | **VDI**(VirtualBox 디스크 이미지) |
| 물리적 하드 드라이브에 저장 | **동적 할당** |
| 파일 크기 | 25 GB 이상 |

- 하드 디스크 파일 형식
  - **VDI**: VirtualBox의 가상 하드 디스크 기본 형식
  - **VHD**: 마이크로소프트의 가상 하드 디스크 기본 형식
  - **VMDK**: VMware의 가상 하드 디스크 기본 형식
- 디스크 저장 방식
  - **고정 크기**: 속도를 우선할 때 사용한다.
  - **동적 할당**: 디스크 크기가 나중에 바뀔 수 있을 때 사용한다.
- 설치할 때 사용자 이름은 반드시 **본인의 닉네임**으로 정한다.

### 3.3 가상 머신 설정

| 항목 | 탭 | 설정 |
|---|---|---|
| [일반] | [Features] | 스냅샷 폴더 위치 확인, 클립보드 공유: 양방향, 드래그 앤 드롭: 양방향 |
| [시스템] | [프로세서] | 프로세서 개수: 2개, 실행 제한: 100%, 확장된 기능: "PAE/NX 사용하기" 체크 |
| [디스플레이] | [화면] | 비디오 메모리: 128 MB, "3차원 가속 사용하기": 필요하면 체크 |
| [저장소] | - | "광학 드라이브" 선택 → "광학 디스크 선택기"에서 [추가] → 내려받은 ISO 파일 선택(필요하면) |

- 프로세서 개수는 실제 호스트 컴퓨터 코어 개수의 **절반 이하**로 설정한다.
- **PAE/NX(Physical Address Extension)**: 32bit OS에서 4 GB 이상(최대 64 GB)의 메모리를 사용할 수 있게 해 준다. 가상 머신에 설치된 운영체제가 4 GB 이상의 메모리를 사용하려면 체크한다.
- 설정을 마치면 VM 관리자 화면에서 [시작] 도구 버튼을 눌러 게스트 운영체제 설치를 시작한다.

---

## 4. LINUX 설치: Ubuntu

### 4.1 게스트 운영체제 설치

1. 가상 머신을 시작하면 GNU GRUB 화면이 나온다. `Try or Install Ubuntu`를 선택한다.
2. 설치 마법사의 안내에 따라 언어, 키보드, 설치 방식, 사용자 계정을 설정하고 설치를 마친다.
3. 설치가 끝나면 [장치] → [게스트 확장 CD 이미지 삽입]을 누른다.
4. 터미널(`Ctrl+Alt+T`)에서 다음 명령을 입력하여 게스트 확장(Guest Additions)을 설치한다.

```bash
$ sudo apt-get update
$ sudo apt-get install build-essential gcc make perl dkms
$ cd /run/media/<본인 닉네임>/VBox_GAs_7.2.14
$ sudo ./autorun.sh
```

5. "컴퓨터 끄기"를 선택한 뒤 [다시 시작]을 누르면 화면 크기를 조정할 수 있게 된다.

- 💡 **참고**: 게스트 확장은 화면 해상도 자동 조정, 클립보드 공유, 공유 폴더 같은 기능을 제공하는 드라이버 모음이다. `build-essential`, `gcc`, `make`, `perl`, `dkms`는 이 드라이버를 커널에 맞게 컴파일하는 데 필요하다.

### 4.2 한글 패키지 설치

- [Show Apps] → [Setting]에서 지역 및 언어 설정으로 한국어를 추가하여 한글 패키지를 설치한다.

### 4.3 공유 폴더 설정

- 호스트 OS에서 공유한 폴더를 게스트 OS에서 네트워크를 통해 접근할 수 있다.
  1. [장치] → [공유 폴더] → [공유 폴더 설정..]을 누른다.
  2. 오른쪽의 "새 공유 폴더 추가" 버튼을 누른다.
  3. 폴더 경로를 선택하고, 자동 마운트 체크, 마운트 지점 입력, 항상 사용하기 체크를 한다.
  4. 터미널에서 다음 명령을 입력한다. (`oss`는 로그인할 때 쓰는 사용자 이름)
     ```bash
     $ sudo adduser oss vboxsf
     ```
  5. 게스트 OS를 재부팅하면 접근할 수 있다.
- 💡 `vboxsf`는 공유 폴더에 접근할 수 있는 그룹이다. `adduser 사용자 그룹`은 사용자를 그룹에 추가한다([6-2 계정 생성: `adduser`](../week06-user-filesystem-commands/6-2-user-group-commands.md#13-계정-생성-adduser)).

### 4.4 한글 입력 설정

1. 왼쪽 단축 버튼 하단의 "앱 표시"를 누른다.
2. [모두] 탭에서 "설정" 아이콘을 누른다.
3. "키보드"를 선택한다.
4. "한국어(Hangul)" 설정 버튼을 눌러 현재 설정된 한영 전환 키를 확인한다(`Shift+Space`).
5. 터미널에서 한/영 전환을 확인한다.

### 4.5 가상 머신 닫기와 바로가기 만들기

- **가상 머신 닫기**: 가상 머신 화면 오른쪽 위의 'X'를 누르고, 닫는 방법을 선택한 뒤 "확인"을 누른다.
- **바로가기 만들기**: VirtualBox 관리자에서 [머신] → [데스크톱에 바로가기 만들기]를 누르면 바탕 화면에 아이콘이 생긴다. 아이콘을 더블클릭하면 곧바로 가상 머신이 실행된다.

---

## 5. 과제 #1: LINUX 설치 확인

- Ubuntu가 정상적으로 설치되어 표시되는 화면을 이미지 파일(`학번_01.png`)로 제출한다.
- 터미널을 열어 다음 명령을 수행한 결과가 보여야 한다.

| 명령 | 출력 내용 |
|---|---|
| `uname -a` | 커널 이름, 호스트 이름, 커널 버전, 하드웨어 종류 등 시스템 정보 전체 |
| `pwd` | 현재 작업 디렉터리 |
| `date` | 현재 날짜와 시간 |
| `who` | 현재 로그인한 사용자 |

---

## 연습문제

**01.** 호스트 컴퓨터, 호스트 운영체제, 가상 머신, 게스트 운영체제를 각각 설명하시오.

<details><summary>풀이</summary>

- **호스트 컴퓨터**: VirtualBox가 설치되는 물리적인 하드웨어
- **호스트 운영체제**: VirtualBox가 설치된 컴퓨터에서 사용 중인 운영체제(예: Windows)
- **가상 머신**: VirtualBox가 게스트 운영체제를 위해 만든 가상의 컴퓨터
- **게스트 운영체제**: 가상 머신 안에서 동작하는 운영체제(예: Ubuntu)

</details>

**02.** VirtualBox를 설치하기 전에 Windows와 BIOS에서 각각 해야 할 설정을 쓰고, 그 이유를 설명하시오.

<details><summary>풀이</summary>

- **Windows**: [Windows 기능 켜기/끄기]에서 **Hyper-V를 끈다**. Hyper-V는 Windows에 내장된 가상 머신 기능이라 VirtualBox와 충돌할 수 있다.
- **BIOS**: **Intel VT-x 또는 AMD-V**를 `Enable`로 바꾼다. CPU 가상화 지원을 켜야 가상 머신에서 멀티코어 CPU 기능을 쓸 수 있다.

</details>

**03.** VDI, VHD, VMDK는 각각 어느 가상화 제품의 가상 하드 디스크 형식인지 쓰시오.

<details><summary>풀이</summary>

- **VDI**: VirtualBox
- **VHD**: 마이크로소프트
- **VMDK**: VMware

</details>

**04.** 가상 하드 디스크를 만들 때 "고정 크기"와 "동적 할당" 중 어느 것을 고르는 것이 좋은지 다음 상황별로 쓰시오.

1. 디스크 접근 속도가 가장 중요하다.
2. 앞으로 디스크에 얼마나 저장할지 모르고, 호스트의 디스크 공간을 아끼고 싶다.

<details><summary>풀이</summary>

1. **고정 크기**: 속도를 우선할 때 사용한다.
2. **동적 할당**: 디스크 크기가 나중에 바뀔 수 있을 때 사용한다. 실제로 쓴 만큼만 호스트 디스크를 차지한다.

</details>

**05.** 가상 머신 설정의 "PAE/NX 사용하기"는 무엇을 위한 기능인지 쓰시오. 또 프로세서 개수는 어떻게 정하는 것이 좋은지 쓰시오.

<details><summary>풀이</summary>

- **PAE/NX**(Physical Address Extension): 32bit OS에서 4 GB 이상(최대 64 GB)의 메모리를 쓸 수 있게 한다. 게스트 OS가 4 GB 이상의 메모리를 쓰려면 체크한다.
- **프로세서 개수**: 호스트 컴퓨터 코어 개수의 **절반 이하**로 정한다. 호스트 OS가 쓸 코어를 남겨 두기 위해서이다.

</details>

**06.** 게스트 확장(Guest Additions)이 제공하는 기능을 세 가지 쓰고, 설치 전에 `build-essential gcc make perl dkms` 패키지를 설치하는 이유를 쓰시오.

<details><summary>풀이</summary>

- **기능**: 화면 해상도 자동 조정, 클립보드 공유, 공유 폴더 등
- **이유**: 게스트 확장은 드라이버 모음이며, 이 드라이버를 **게스트의 커널에 맞게 컴파일**해야 한다. 이 패키지들은 그 컴파일에 필요한 도구이다.

</details>

**07.** 사용자 `oss`가 호스트와 공유한 폴더에 접근하지 못하고 있다. 이를 해결하는 명령을 쓰고, 명령이 하는 일을 설명하시오.

<details><summary>풀이</summary>

```bash
$ sudo adduser oss vboxsf
```

사용자 `oss`를 공유 폴더에 접근할 수 있는 그룹인 **`vboxsf`에 추가**한다. 관리자 권한이 필요하므로 `sudo`를 붙이며, 게스트 OS를 재부팅하면 접근할 수 있다.

</details>

**08.** 과제 #1에서 다음 정보를 화면에 보이려면 어떤 명령을 입력해야 하는지 쓰시오.

1. 커널 이름, 커널 버전, 하드웨어 종류 등 시스템 정보 전체
2. 현재 작업 디렉터리
3. 현재 날짜와 시간
4. 현재 로그인한 사용자

<details><summary>풀이</summary>

1. `uname -a`
2. `pwd`
3. `date`
4. `who`

</details>

---

[🏠 1주차 학습 가이드](README.md) · [◀ 1-2. 솔루션 맵, 기업, 커뮤니티](1-2-solution-map-companies-community.md) · 다음 주차: [3주차 LINUX 개요 ▶](../week03-linux-introduction/README.md)
