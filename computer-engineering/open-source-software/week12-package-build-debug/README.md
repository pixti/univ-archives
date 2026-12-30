# Week 12: LINUX 개발 환경 (3) — 패키지 관리, C 프로그래밍, 디버깅

[🏠 오픈소스소프트웨어](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-package-archive.md) · [12-2](12-2-gcc-make.md) · [12-3](12-3-gdb.md)

[◀ 10-3. Shell 프로그래밍 디버깅과 함수](../week10-shell-scripting/10-3-debugging-functions.md) · 다음: [12-1. LINUX 패키지 관리와 파일 아카이브 · 압축 ▶](12-1-package-archive.md)

오픈소스소프트웨어 12주차 정리이다. 리눅스 패키지 관리 도구, 파일 아카이브와 압축, GNU C 컴파일러(gcc)를 이용한 단일 · 다중 모듈 프로그래밍, make를 이용한 빌드, gdb를 이용한 소스 코드 디버깅을 다룬다.

## 노트

| 절 | 노트 | 주요 내용 |
|---|---|---|
| 12-1 | [패키지 관리와 파일 아카이브 · 압축](12-1-package-archive.md) | 패키지 배포 형태, `.deb` · `.rpm`, `dpkg` · `apt` · `rpm` · `yum` · `dnf`, `tar`, `gzip` · `bzip2` |
| 12-2 | [GNU C 프로그래밍과 make](12-2-gcc-make.md) | `gcc -c` · `-o`, 단일 · 다중 모듈, 헤더 중복 포함과 `#pragma once` · `#ifndef`, makefile 형식과 변수 |
| 12-3 | [소스 코드 디버깅 (gdb)](12-3-gdb.md) | `gcc -g`, `l` · `b` · `r` · `n` · `s` · `c` · `p` · `display` · `info locals`, 세그멘테이션 오류 실습 |

## 핵심 정리

- **패키지 관리**
  - 패키지 관리는 소프트웨어의 설치, 업데이트, 삭제이며, 핵심은 의존성 문제를 해결하는 것이다.

| 배포판 계열 | 패키지 형식 | 저수준 도구 | 고수준 도구 |
|---|---|---|---|
| Debian 계열 (Ubuntu) | `.deb` | `dpkg` (Debian Package) | `apt` (Advanced Package Tool), `apt-get`, `apt-cache` |
| RedHat 계열 (Fedora, CentOS) | `.rpm` | `rpm` (Red Hat Package Manager) | `yum`, `dnf` (Dandified Yum) |
| Slackware 계열 (openSUSE) | `.rpm` | `rpm` | `zypper` |

- **아카이브와 압축**
  - `tar`는 여러 파일을 하나로 묶으며, `c`(생성) · `t`(목록) · `x`(추출) · `r`(추가) · `u`(업데이트) 기능과 `f` · `v` · `p` · `z` · `j` 옵션을 조합한다.
  - `gzip` · `bzip2`는 파일을 압축하고 `gunzip` · `bunzip2`로 풀며, `zcat` · `bzcat`으로 내용을 본다.
- **gcc**
  - `gcc -c`는 컴파일만 하여 `.o`를 만들고, `gcc -o 이름`은 출력 파일 이름을 지정한다. 이름을 생략하면 `a.out`이다.
  - 다중 모듈 프로그램에서 헤더가 서로를 포함하면 오류가 나므로 `#pragma once`나 `#ifndef` · `#define` · `#endif`로 막는다.
- **make**
  - make는 파일 사이의 의존 관계를 파악하여 필요한 부분만 다시 빌드한다.
  - makefile은 `대상: 의존파일` 아래 줄에 **반드시 탭(Tab)** 으로 시작하는 명령을 쓰고(공백 사용 시 `missing separator` 오류), `make clean`으로 산출물을 지운다.
- **gdb**
  - `gcc -g`로 컴파일해야 디버깅 정보가 포함된다.
  - `b`로 중단점을 걸고 `r`로 실행한 뒤, `n`(함수 건너뜀) · `s`(함수 진입) · `c`(다음 중단점까지)로 진행하며 `p` · `display` · `info locals`로 변수를 확인한다.

## 상황별 명령

### 패키지 · 아카이브 · gcc · make

| 하고 싶은 일 | 명령 |
|---|---|
| 패키지 목록 갱신 / 설치 / 삭제 / 업그레이드 / 검색 (Ubuntu) | `sudo apt update` / `install` / `remove` / `upgrade` / `apt search 키워드` |
| `.deb` 파일 직접 설치 | `sudo dpkg -i 파일.deb` |
| 여러 파일을 tar로 묶기 / 내용 확인 / 풀기 | `tar cvf a.tar 파일들` / `tar tvf a.tar` / `tar xvf a.tar` |
| tar에 파일 추가 / 수정된 파일 갱신 | `tar rvf a.tar 파일` / `tar uvf a.tar 파일` |
| 묶으면서 gzip / bzip2 압축 | `tar cvzf a.tar.gz 디렉터리` / `tar cvjf a.tar.bz2 디렉터리` |
| gzip / bzip2로 압축된 tar 풀기 | `tar xvzf a.tar.gz` / `tar xvjf a.tar.bz2` |
| 파일 압축 / 해제 / 풀지 않고 내용 보기 (gzip · bzip2) | `gzip` · `gunzip` · `zcat` / `bzip2` · `bunzip2` · `bzcat` |
| gcc 버전 확인 / 컴파일만(`.o`) / 실행 파일 이름 지정 / 디버깅 정보 포함 | `gcc -v` / `gcc -c a.c` / `gcc -o prog a.c b.c` / `gcc -g -o prog a.c` |
| makefile로 빌드 / 산출물 정리 / 다른 이름의 makefile 사용 | `make` / `make clean` / `make -f mybuild.mak` |

### gdb 디버깅

| gdb에서 하고 싶은 일 | 명령 |
|---|---|
| 소스 보기 / 한 번에 보는 줄 수 바꾸기 (기본 10줄) | `l` (`l main`, `l 줄번호`) / `set listsize n` |
| 중단점 설정 / 목록 / 삭제 | `b 10`, `b main`, `b +n`, `b -n` / `info b` / `clear 10`, `d` |
| 실행 / 한 줄 실행 (함수 건너뜀 · 함수 안으로) / 계속 | `r [인수]` / `n` · `s` / `c` |
| 반복문 빠져나오기 / 함수 끝까지 실행 / 현재 함수 즉시 복귀 | `u` / `finish` / `return` |
| 변수 값 / 자료형 / 지역 변수 전체 / 멈출 때마다 자동 표시 | `p 변수` (`p 파일::변수`) / `whatis 변수` / `info locals` / `display 변수` |
| 프로그램 강제 종료 / gdb 종료 | `k` / `quit` |

## 헷갈리는 명령 비교

| 비교 | 차이 |
|---|---|
| `tar` vs `gzip` | `tar`는 여러 파일을 **묶고**, `gzip`은 파일 하나를 **압축**한다. 디렉터리는 `tar`로 묶은 뒤 압축한다. |
| `dpkg` vs `apt` | `dpkg`는 패키지를 실제로 설치하는 **저수준** 도구, `apt`는 **의존성을 해결**하는 고수준 도구이다. |
| `gcc -c` vs `gcc -o` | `-c`는 컴파일만 하여 `.o`를 만들고, `-o`는 출력 파일 이름을 정한다. |
| gdb `n` vs `s` | `n`은 함수 호출을 한 줄로 실행하고, `s`는 함수 안으로 들어간다. |

## 과제 #7: LINUX C/C++ 프로그래밍 실습

아래 요구에 맞는 C 코드를 작성한다.

- 각 문항별로 독립 디렉터리를 만들어서 코딩하고 실행한다.
- 소스 코드, 실행 모듈, 실행 결과 화면 캡처 이미지를 디렉터리별로 묶어서 하나의 파일(`이름_학번_07.tar`)로 제출한다.

1. `long.c`는 입력된 문자열에서 가장 긴 줄만 출력한다. 이를 수정하여 가장 짧은 줄도 출력하고, 가장 긴 줄의 길이와 가장 짧은 줄의 길이도 함께 출력한다.
2. gdb 실습 예제인 `test.c`를 gdb로 디버깅하고, 정상 동작하도록 코드를 수정한다. 디버깅 과정도 캡처한다.

### (1) 가장 긴 줄과 가장 짧은 줄 출력

💡 **참고 답안**

```c
#include <stdio.h>
#include <string.h>
#define MAXLINE 100
void copy(char from[], char to[]);
char line[MAXLINE];
char longest[MAXLINE];
char shortest[MAXLINE];

int main()
{
    int len, index = 1, max = 0, min = MAXLINE;
    printf("[%d] ", index++);
    fgets(line, MAXLINE, stdin);
    while (strlen(line) > 1) {
        len = strlen(line);
        if (len > max) {                 /* 지금까지보다 길면 가장 긴 줄 갱신 */
            max = len;
            copy(line, longest);
        }
        if (len < min) {                 /* 지금까지보다 짧으면 가장 짧은 줄 갱신 */
            min = len;
            copy(line, shortest);
        }
        printf("[%d] ", index++);
        fgets(line, MAXLINE, stdin);
    }
    if (max > 0) {
        printf("longest: %s", longest);
        printf("longest length: %d\n", max - 1);     /* 줄바꿈 문자 제외 */
        printf("shortest: %s", shortest);
        printf("shortest length: %d\n", min - 1);
    }
    return 0;
}

void copy(char from[], char to[])
{
    int i = 0;
    while ((to[i] = from[i]) != '\0')
        i++;
}
```

```text
oss@Ubuntu:~/hw7-1$ gcc -o long long.c
oss@Ubuntu:~/hw7-1$ ./long
[1] open source
[2] linux
[3] gnu c compiler
[4]
longest: gnu c compiler
longest length: 14
shortest: linux
shortest length: 5
```

- `min`은 어떤 줄 길이보다도 큰 값(`MAXLINE`)으로 시작해야 첫 줄이 가장 짧은 줄로 저장된다.
- `fgets`는 줄바꿈 문자(`\n`)까지 읽으므로 `strlen` 값에는 줄바꿈 1글자가 포함된다. 실제 글자 수는 1을 뺀 값이다.

### (2) `test.c` 디버깅과 수정

디버깅 과정은 [12-3의 실습](12-3-gdb.md#4-실습-gdb-활용)과 같다. `b 10`으로 중단점을 걸고 `r`, `n`으로 진행하면서 `info locals`로 `bug = 0x0`(NULL)임을 확인하고, `strcpy(bug, "hi")`에서 `SIGSEGV`가 발생하는 것을 찾는다.

💡 **참고 답안**

```c
#include <stdio.h>
#include <string.h>
#include <stdlib.h>                      /* malloc, free */

int main()
{
    int i;
    double j;
    char *bug = malloc(sizeof(char) * 10);   /* 쓸 수 있는 힙 메모리 확보 */
    for (i = 0; i < 5; i++) {
        j = i/2 + i;
        printf(" j is %lf \n", j);
    }
    strcpy(bug, "hi");
    printf("bug is %s \n", bug);
    free(bug);
    return 0;
}
```

```text
oss@Ubuntu:~/hw7-2$ gcc -g -o test test.c
oss@Ubuntu:~/hw7-2$ ./test
 j is 0.000000
 j is 1.000000
 j is 3.000000
 j is 4.000000
 j is 6.000000
bug is hi
```

---

[🏠 오픈소스소프트웨어](../README.md) · **12주차 학습 가이드** · 📑 [12-1](12-1-package-archive.md) · [12-2](12-2-gcc-make.md) · [12-3](12-3-gdb.md)

[◀ 10-3. Shell 프로그래밍 디버깅과 함수](../week10-shell-scripting/10-3-debugging-functions.md) · 다음: [12-1. LINUX 패키지 관리와 파일 아카이브 · 압축 ▶](12-1-package-archive.md)
