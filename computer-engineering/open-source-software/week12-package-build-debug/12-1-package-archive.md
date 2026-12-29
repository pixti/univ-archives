# 12-1. LINUX 패키지 관리와 파일 아카이브 · 압축

[🏠 12주차 학습 가이드](README.md) · 다음: [12-2. GNU C 프로그래밍과 make ▶](12-2-gcc-make.md)

---

## 1. 패키지 관리 (Package Management)

- **패키지 관리**는 새로운 소프트웨어를 설치, 업데이트, 삭제하는 일이다.
- 패키지 배포 형태

| 형태 | 설명 |
|---|---|
| **소스 코드** | 하나의 아카이브 파일(tar)로 묶은 뒤 압축하여 배포한다. |
| **바이너리** | 응용 프로그램, 라이브러리 파일, 버전 정보, 의존성 등의 메타 정보 파일을 포함하여 배포한다. |

- 하나의 패키지가 다른 패키지나 공유 라이브러리에 의존하는 **의존성(dependency) 문제를 해결**하는 것이 리눅스 패키지 관리의 핵심 역할이다.

### 리눅스에서 주로 사용하는 패키지

| 계열 | 패키지 파일 |
|---|---|
| Debian 계열 (Debian, Ubuntu 등) | `.deb` |
| RedHat 계열 (RedHat, Fedora, CentOS) | `.rpm` |
| Slackware 계열 | openSUSE용 `.rpm` |

### 우분투 패키지의 특징

- 바이너리 파일로 배포되어 **컴파일이 필요 없다**.
- 패키지의 파일이 관련 디렉터리에 바로 설치된다.
- 패키지를 삭제할 때 관련된 파일을 일괄 삭제할 수 있다.
- 기존에 설치된 패키지를 삭제하지 않고 바로 업그레이드할 수 있다.
- 패키지의 설치 상태를 검증할 수 있다.
- 패키지에 대한 정보를 제공한다.
- 패키지 의존성 정보를 확인할 수 있으므로, 의존성이 있는 패키지를 미리 설치하거나 일괄 설치할 수 있다.

### 패키지 관리 도구

| 구분 | 역할 |
|---|---|
| **저수준 도구**(low-level tools) | 실제 패키지의 설치, 업데이트, 삭제를 수행한다. |
| **고수준 도구**(high-level tools) | 의존성 해결, 패키지 검색 등의 기능을 제공한다. |

| 배포판 | 저수준 도구 | 고수준 도구 |
|---|---|---|
| Debian 계열 (Ubuntu) | `dpkg` | `apt-get` / `apt-cache` / `apt` |
| RedHat 계열 (Fedora, CentOS) | `rpm` | `yum`, `dnf` |
| Slackware 계열 (openSUSE) | `rpm` | `zypper` |

| 약어 | 의미 |
|---|---|
| dpkg | Debian Package |
| apt | Advanced Package Tool |
| rpm | Red Hat Package Manager |
| yum | Yellow dog Updater, Modified |
| dnf | Dandified Yum |

- **Yum**은 RPM 기반 시스템을 위한 자동 업데이터 겸 패키지 설치 · 제거 도구이다.
  - 이전에 있던 Yellowdog Updater(YUP)를 대체했다.
  - 듀크 대학교의 Linux@DUKE 프로젝트의 일부로, 물리학부에서 쓰던 레드햇 리눅스 시스템을 관리하기 위해 개발되었다.
  - 이후 페도라, CentOS 등 많은 RPM 기반 배포판에서 사용되었고, 레드햇의 패키지 관리자 up2date에서도 Yum 저장소에 접근할 수 있다.
  - 페도라 22 이후부터 **DNF**(dandified yum)로 전환되고 있지만, 여전히 전신인 rpm, 후신인 DNF와 함께 쓸 수 있다.

### 💡 참고: 자주 쓰는 apt 명령

| 하는 일 | 명령 |
|---|---|
| 패키지 목록(저장소 정보) 갱신 | `sudo apt update` (또는 `apt-get update`) |
| 패키지 설치 | `sudo apt install 패키지` |
| 패키지 삭제 | `sudo apt remove 패키지` |
| 설치된 패키지 업그레이드 | `sudo apt upgrade` |
| 패키지 검색 | `apt search 키워드` (또는 `apt-cache search`) |
| `.deb` 파일 직접 설치 | `sudo dpkg -i 파일.deb` |

---

## 2. 파일 아카이브 (File Archives)

- **아카이브**는 여러 파일을 묶어서 하나의 파일로 만든 것이다(Archives: 기록 보관소, 공문서 보관소).
  - 원래는 압축하지 않고 여러 파일과 디렉터리를 단순히 묶는 개념이었으나, 최근에는 압축 알고리즘과 연결하여 압축도 진행한다.
- 이동식 저장 장치에 보관하기 위해 사용된 명령이 **`tar`**(tape archive)이다.

```text
tar 기능[옵션] [아카이브 파일] 파일명
```

| 기능 | 의미 |
|---|---|
| `c` | 새로운 tar 파일 생성 (create) |
| `t` | tar 파일의 내용을 출력 (list) |
| `x` | tar 파일에서 원본 파일 추출 (extract) |
| `r` | 새로운 파일 추가 (아카이브의 마지막에 추가) |
| `u` | 수정된 파일 업데이트 |

| 옵션 | 의미 |
|---|---|
| `f` | 아카이브 파일 지정 |
| `v` | 처리 중인 파일의 정보 출력 (verbose) |
| `p` | 복구할 때 원래 접근 권한 유지 |
| `j` | bzip2로 압축하거나 해제 |
| `z` | gzip으로 압축하거나 해제 |

### 자주 사용하는 tar 명령

| 하는 일 | 명령 |
|---|---|
| 아카이브 생성 | `tar cvf text.tar *.txt` |
| 아카이브 내용 확인 | `tar tvf text.tar` |
| 아카이브 풀기 (현재 디렉터리 위치에 주의) | `tar xvf text.tar` |
| 아카이브 업데이트 | `tar uvf text.tar *.txt` |
| 아카이브에 파일 추가 | `tar rvf text.tar *.dat` |

- 💡 **참고**: `z`나 `j`를 함께 쓰면 묶으면서 압축한다. `tar cvzf a.tar.gz dir`은 gzip으로 압축한 아카이브를 만들고, `tar xvzf a.tar.gz`로 푼다. bzip2는 `cvjf` / `xvjf`이다.

---

## 3. 파일 압축 (File Compression)

- 압축 알고리즘을 이용하여 대상 파일을 압축한다.
- 파일을 압축하면 **원본 파일의 이름이 바뀐다**(뒤에 확장자가 붙고 원본은 사라진다).
- **디렉터리를 압축하려면** `tar`로 아카이브를 만든 뒤 압축한다.

![tar로 묶기와 gzip으로 압축하기](images/tar-gzip.svg)

| 하는 일 | gzip | bzip2 |
|---|---|---|
| 압축 (확장자) | `gzip *.txt` (`.gz`) | `bzip2 *.txt` (`.bz2`) |
| 압축 파일 내용 확인 | `zcat list.txt.gz` | `bzcat list.txt.bz2` |
| 압축 해제 | `gunzip *.gz` | `bunzip2 *.bz2` |

- ★ `tar`는 여러 파일을 **묶기만** 하고, `gzip` · `bzip2`는 **파일 하나를 압축**한다. 그래서 디렉터리는 `tar`로 묶은 뒤 압축한다.

---

## 연습문제

**01.** 리눅스 패키지 관리의 핵심 역할을 쓰고, 패키지 관리 도구를 저수준 도구와 고수준 도구로 나누어 설명하시오.

<details><summary>풀이</summary>

- 핵심 역할: 하나의 패키지가 다른 패키지나 공유 라이브러리에 의존하는 **의존성 문제를 해결**하는 것
- **저수준 도구**: 실제 패키지의 설치, 업데이트, 삭제를 수행한다(`dpkg`, `rpm`).
- **고수준 도구**: 의존성 해결, 패키지 검색 등을 제공한다(`apt`, `apt-get`, `yum`, `dnf`, `zypper`).

</details>

**02.** 다음 빈칸을 채우시오.

| 배포판 | 패키지 파일 | 저수준 도구 | 고수준 도구 |
|---|---|---|---|
| Debian 계열 (Ubuntu) | (1) | (2) | (3) |
| RedHat 계열 (Fedora, CentOS) | (4) | (5) | (6) |

<details><summary>풀이</summary>

(1) `.deb` (2) `dpkg` (3) `apt-get` / `apt-cache` / `apt` (4) `.rpm` (5) `rpm` (6) `yum`, `dnf`

</details>

**03.** 우분투에서 다음 일을 하는 명령을 쓰시오.

1. 저장소의 패키지 목록을 갱신한다.
2. `gcc` 패키지를 설치한다.
3. 내려받은 `app.deb` 파일을 직접 설치한다.
4. 설치된 패키지를 모두 업그레이드한다.

<details><summary>풀이</summary>

1. `sudo apt update`
2. `sudo apt install gcc`
3. `sudo dpkg -i app.deb`
4. `sudo apt upgrade`

</details>

**04.** 다음 일을 하는 `tar` 명령을 쓰시오.

1. 현재 디렉터리의 `.txt` 파일들을 `text.tar`로 묶는다(처리 과정 출력).
2. `text.tar`에 들어 있는 파일 목록을 본다.
3. `text.tar`에 `.dat` 파일들을 추가한다.
4. `text.tar`를 현재 디렉터리에 푼다.
5. `project` 디렉터리를 gzip으로 압축한 `project.tar.gz`로 만든다.
6. `project.tar.gz`를 푼다.

<details><summary>풀이</summary>

1. `tar cvf text.tar *.txt`
2. `tar tvf text.tar`
3. `tar rvf text.tar *.dat`
4. `tar xvf text.tar`
5. `tar cvzf project.tar.gz project`
6. `tar xvzf project.tar.gz`

</details>

**05.** `gzip report` 디렉터리 압축이 되지 않는 이유를 쓰고, 디렉터리를 압축하는 방법을 쓰시오.

<details><summary>풀이</summary>

`gzip`은 **파일 하나씩** 압축하는 명령이라 디렉터리를 하나로 압축할 수 없다. `tar`로 디렉터리를 하나의 아카이브 파일로 묶은 뒤 압축한다.

```bash
$ tar cvf report.tar report
$ gzip report.tar          # report.tar.gz
```

또는 `tar cvzf report.tar.gz report`로 한 번에 한다.

</details>

**06.** 현재 디렉터리에 `a.txt`, `b.txt`가 있다. `gzip a.txt`, `bzip2 b.txt`를 실행한 뒤 `ls`의 결과를 쓰고, 압축을 풀지 않고 `a.txt`의 내용을 보는 명령과 두 파일의 압축을 푸는 명령을 쓰시오.

<details><summary>풀이</summary>

- `ls` 결과: `a.txt.gz  b.txt.bz2` (압축하면 원본 이름 뒤에 확장자가 붙고 원본은 사라진다)
- 내용 보기: `zcat a.txt.gz`
- 압축 풀기: `gunzip a.txt.gz`, `bunzip2 b.txt.bz2`

</details>

---

[🏠 12주차 학습 가이드](README.md) · 다음: [12-2. GNU C 프로그래밍과 make ▶](12-2-gcc-make.md)
