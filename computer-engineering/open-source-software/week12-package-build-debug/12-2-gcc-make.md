# 12-2. GNU C 프로그래밍과 make

[🏠 12주차 학습 가이드](README.md) · [◀ 12-1. 패키지 관리와 아카이브](12-1-package-archive.md) · 다음: [12-3. gdb ▶](12-3-gdb.md)

---

## 1. GNU C 컴파일러 (gcc)

- C 언어로 작성된 프로그램을 컴파일하기 위해 **GNU C 컴파일러(gcc)** 를 설치한다.
- gcc는 C/C++를 모두 컴파일할 수 있다. 상업용으로는 `cc` 컴파일러가 있다.

```text
oss@Ubuntu:~$ gcc -v                   ← gcc 설치 확인 (컴파일러 버전 확인)
oss@Ubuntu:~$ sudo apt install gcc     ← 설치되어 있지 않다면 설치
oss@Ubuntu:~$ man gcc
oss@Ubuntu:~$ sudo apt install g++     ← C++ 전용 컴파일러(GNU C++) 설치
```

### 간단한 C 코드 작성과 실행

```c
/* hello.c */
#include <stdio.h>
int main() {
    printf("Hello, World.\n");
    return 0;
}
```

```text
oss@Ubuntu:~$ gcc hello.c          ← 컴파일 (출력 파일 이름을 지정하지 않으면 a.out)
oss@Ubuntu:~$ ./a.out
Hello, World.
```

- 💡 디스크에 만들어진 실행 파일이 운영체제의 **프로그램**이고, `./a.out`으로 실행해 메모리에 올라간 것이 **프로세스**이다(운영체제 [4-1](../../../computer-engineering/operating-systems/week04-process-thread/4-1-process.md#1-프로그램-program)). 자바는 `javac`로 기계어 대신 바이트코드(`.class`)를 만들고 `java` 명령(JVM)이 실행한다(자바프로그래밍 [7-6](../../../computer-engineering/java-programming/week07-classes/1-lecture/7-6-packages.md#3-콘솔창에서-직접-컴파일-및-실행)).

---

## 2. 단일 모듈 프로그램

입력한 줄 중에서 가장 긴 줄을 출력하는 프로그램 `long.c`이다.

```c
#include <stdio.h>
#include <string.h>
#define MAXLINE 100
void copy(char from[], char to[]);
char line[MAXLINE];       /* 입력 줄 */
char longest[MAXLINE];    /* 가장 긴 줄 */

int main()
{
    int len, index = 1, max = 0;
    printf("[%d] ", index++);
    fgets(line, MAXLINE, stdin);
    while (strlen(line) > 1) {         /* 빈 줄(개행만 있음)이 들어오면 종료 */
        len = strlen(line);
        if (len > max) {
            max = len;
            copy(line, longest);
        }
        printf("[%d] ", index++);
        fgets(line, MAXLINE, stdin);
    }
    if (max > 0)
        printf("longest: %s", longest);
    return 0;
}

void copy(char from[], char to[])
{
    int i = 0;
    while ((to[i] = from[i]) != '\0')
        i++;
}
```

- **단점**: 코드 재사용이 어렵고, 여러 사람이 함께 프로그래밍하기 어렵다. 예를 들어 `copy` 함수를 다른 프로그램에서 쓰려면 코드를 복사해서 가져가야 한다.
- **해결**: 기능별로 파일을 나누는 **다중 모듈 프로그램**

### 컴파일과 링크

```text
[기본 컴파일]  .c ──컴파일──▶ .o ──링크──▶ a.out
```

| 하는 일 | 명령 | 결과 |
|---|---|---|
| **컴파일만** 진행 | `gcc -c long.c` | 목적 파일 `long.o` 생성 |
| **링크만** 진행 | `gcc -o long long.o` | 실행 파일 `long` 생성 |
| 컴파일과 링크를 동시에 진행(**빌드**) | `gcc -o long long.c` | 실행 파일 `long` 생성 |

| 옵션 | 의미 |
|---|---|
| `-c` | 컴파일만 하고 목적 파일(`.o`)을 만든다. 링크는 하지 않는다. |
| `-o 이름` | 출력 파일의 이름을 지정한다. 생략하면 `a.out`이다. |

---

## 3. 다중 모듈 프로그램

`long.c`를 `main.c`, `main.h`, `copy.c`, `copy.h`로 나눈다.

```c
/* main.h */
#include <stdio.h>
#include <string.h>
#include "copy.h"
#define MAXLINE 100
char line[MAXLINE];
char longest[MAXLINE];
```

```c
/* main.c */
#include "main.h"
int main()
{
    int len, index = 1, max = 0;
    printf("[%d] ", index++);
    fgets(line, MAXLINE, stdin);
    while (strlen(line) > 1) {
        len = strlen(line);
        if (len > max) {
            max = len;
            copy(line, longest);
        }
        printf("[%d] ", index++);
        fgets(line, MAXLINE, stdin);
    }
    if (max > 0)
        printf("longest: %s", longest);
    return 0;
}
```

```c
/* copy.h */
void copy(char from[], char to[]);
```

```c
/* copy.c */
#include "copy.h"
void copy(char from[], char to[])
{
    int i = 0;
    while ((to[i] = from[i]) != '\0')
        i++;
}
```

### 다중 모듈 컴파일과 링크

| 하는 일 | 명령 | 결과 |
|---|---|---|
| 컴파일만 진행 | `gcc -c main.c copy.c` | `main.o`, `copy.o` 생성 |
| 링크만 진행 | `gcc -o main main.o copy.o` | 실행 파일 `main` 생성 |
| 컴파일과 링크를 동시에 진행 | `gcc -o main *.c` | 실행 파일 `main` 생성 |

![다중 모듈의 컴파일과 링크](images/gcc-build.svg)

### 다중 모듈 프로그램 작성 시 오류: 헤더 파일 중복 포함

`main.h`가 `copy.h`를 포함하고, `copy.h`가 다시 `main.h`를 포함하면 서로를 끝없이 포함하게 된다.

```c
/* main.h */            /* copy.h */
#include "copy.h"       #include "main.h"
...                     ...
```

```text
oss@Ubuntu:~/long2$ gcc -o main *.c
In file included from main.h:4,
                 from copy.h:2,
                 from main.h:4,
                 ...
copy.h:2:18: error: #include nested depth 200 exceeds maximum of 200
main.h:2:19: error: #include nested depth 200 exceeds maximum of 200
```

### 헤더 파일 중복 호출 문제 해결

| 방법 | 내용 |
|---|---|
| [방법 1] 전처리기에 중복 방지 요청 | 헤더 파일 맨 위에 **`#pragma once`** 를 쓴다. |
| [방법 2] 조건부 컴파일 방식 활용 | **`#ifndef` · `#define` · `#endif`** 로 감싼다(include guard). |
| [방법 3] 두 가지 방법 모두 사용 | 아래 예 |

```c
/* main.h */
#ifndef __MAIN_H__
#define __MAIN_H__
#pragma once
#include "copy.h"
...
#endif  // __MAIN_H__
```

```c
/* copy.h */
#ifndef __COPY_H__
#define __COPY_H__
#pragma once
#include "main.h"
...
#endif  // __COPY_H__
```

- **`#pragma once`**: 어떤 코드나 헤더 파일이 다른 코드나 헤더에서 include될 때 중복되어 복사되는 것을 막는 기능이다. 단, gcc와 VC 이외의 다른 컴파일러에서는 동작하지 않을 수 있다.
- **조건부 컴파일**: 처음 포함될 때 `__MAIN_H__`가 정의되므로, 두 번째부터는 `#ifndef` 조건이 거짓이 되어 내용이 건너뛰어진다. 표준 C 문법이라 모든 컴파일러에서 동작한다.

---

## 4. make 시스템

### 4.1 대규모 프로그램의 컴파일 문제

- 헤더 파일, 소스 파일, 목적 파일, 실행 파일 등의 **모든 관계를 기억**해야 한다.
- 모든 파일들의 **경로를 알고 있어야** 컴파일할 수 있다.
- → 현실적으로 불가능하다.
- 💡 자바 프로젝트에서 같은 일을 하는 빌드 도구가 **Gradle**이다. 융합프로젝트 [1-1 빌드 도구 Gradle](../../../computer-engineering/convergence-project/week01-db-overview/1-1-db-programming-basics.md#빌드-도구-gradle)에서 컴파일 · 패키징을 맡기고, 필요한 라이브러리(jar)도 자동으로 내려받게 했다. make가 makefile에 규칙을 적듯 Gradle은 빌드 설정 파일에 적는다.

```c
/* dir1/main.c */            /* dir2/first.c */              /* dir3/second.c */
extern void first();         #include <stdio.h>              #include <stdio.h>
extern void second();        void first() {                  void second() {
void main() {                  printf("first.c ---\n");        printf("second.c ---\n");
    first();                 }                               }
    second();
}
```

```text
oss@Ubuntu:~$ gcc -o ./main ./dir1/main.c ./dir2/first.c ./dir3/second.c ......
```

### 4.2 make

- **make**는 실행 파일을 만드는 데 필요한 파일의 **상호 의존 관계를 파악**하여 실행 파일을 쉽게 만들 수 있도록 도와주는 시스템이다.
- 컴파일러를 지정하고, 빌드 과정에서 생성된 불필요한 파일들을 제거할 수 있다.

```text
make [-f 메이크파일]
```

| 명령 | 의미 |
|---|---|
| `make` | 옵션이 없으면 `Makefile` 또는 `makefile`을 찾아서 빌드를 진행한다. |
| `make -f makefile`, `make -f Makefile` | 메이크 파일을 지정한다. |
| `make -f mybuild.mak` | 이름이 다른 메이크 파일을 지정한다. |

### 4.3 makefile 형식

```make
대상리스트: 의존리스트
	명령리스트
```

- **대상(target)** 을 만들려면 **의존 파일**이 필요하고, 그 대상을 만드는 **명령**을 아래 줄에 쓴다.
- ⚠ **주의**: 명령 줄은 반드시 **탭(Tab)** 으로 시작해야 한다. 공백으로 들여쓰면 `missing separator` 오류가 난다.

```make
main: main.o copy.o
	gcc -o main main.o copy.o
main.o: main.c main.h
	gcc -c main.c
copy.o: copy.c copy.h
	gcc -c copy.c
```

![makefile의 의존 관계와 부분 재빌드](images/make-deps.svg)

- make는 대상 파일보다 의존 파일이 **더 최근에 수정되었을 때만** 그 명령을 다시 실행한다. 그래서 `copy.c`만 고치면 `copy.o`와 `main`만 다시 만든다.

### 4.4 변수를 사용한 makefile

```make
TARGET=main
OBJECTS=main.o first.o second.o

${TARGET} : ${OBJECTS}
	gcc -o ${TARGET} ${OBJECTS}
main.o : main.c
	gcc -c main.c
first.o : first.c
	gcc -c first.c
second.o : second.c
	gcc -c second.c
```

```text
~$ make           ← 컴파일
~$ ./main         ← 실행
```

### 4.5 일반적인 makefile 형태

```make
CC=<컴파일러>
CFLAGS=<컴파일 옵션>
LDFLAGS=<링크 옵션>
LDLIBS=<링크 라이브러리 목록>
OBJS=<Object 파일 목록>
TARGET=<빌드 대상 이름>

all: $(TARGET)

clean:
	rm -f *.o
	rm -f $(TARGET)

$(TARGET): $(OBJS)
	$(CC) -o $@ $(OBJS)
```

| 요소 | 의미 |
|---|---|
| `all` | `make`만 입력했을 때 만드는 대상. 첫 번째 대상이 기본 대상이다. |
| `clean` | `make clean`으로 실행하며, 빌드 산출물(`.o`, 실행 파일)을 지운다. |
| `$@` | 현재 대상의 이름(여기서는 `$(TARGET)`) |

---

## 연습문제

**01.** 다음 일을 하는 `gcc` 명령을 쓰시오.

1. `hello.c`를 컴파일하고 링크하여 기본 이름의 실행 파일을 만든다.
2. `long.c`를 컴파일만 하여 목적 파일을 만든다.
3. 목적 파일 `long.o`를 링크하여 실행 파일 `long`을 만든다.
4. `main.c`, `copy.c`를 한 번에 빌드하여 실행 파일 `main`을 만든다.

<details><summary>풀이</summary>

1. `gcc hello.c` (실행 파일 `a.out`, 실행은 `./a.out`)
2. `gcc -c long.c` (`long.o` 생성)
3. `gcc -o long long.o`
4. `gcc -o main main.c copy.c` (또는 `gcc -o main *.c`)

</details>

**02.** 단일 모듈 프로그램의 단점과, 이를 다중 모듈 프로그램으로 나누었을 때의 장점을 쓰시오.

<details><summary>풀이</summary>

- 단점: 코드 재사용이 어렵고(함수를 쓰려면 코드를 복사해야 한다), 여러 사람이 함께 개발하기 어렵다.
- 장점: 기능별로 파일을 나누어 다른 프로그램에서 재사용할 수 있고, 여러 사람이 파일을 나누어 개발할 수 있다. 바뀐 파일만 다시 컴파일하면 된다.

</details>

**03.** `main.h`가 `copy.h`를 포함하고 `copy.h`가 `main.h`를 포함하여 `#include nested depth 200 exceeds maximum` 오류가 났다. 해결 방법 두 가지를 쓰고, `copy.h`에 적용한 코드를 쓰시오.

<details><summary>풀이</summary>

1. 헤더 파일 맨 위에 `#pragma once`를 쓴다.
2. `#ifndef` · `#define` · `#endif`로 감싼다(조건부 컴파일, include guard).

```c
/* copy.h */
#ifndef __COPY_H__
#define __COPY_H__
#include "main.h"
void copy(char from[], char to[]);
#endif
```

처음 포함될 때 `__COPY_H__`가 정의되므로 두 번째부터는 `#ifndef`가 거짓이 되어 내용이 건너뛰어진다.

</details>

**04.** make가 필요한 이유를 쓰고, makefile의 기본 형식을 쓰시오. 또 명령 줄을 공백으로 들여쓰면 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

- 대규모 프로그램은 헤더 · 소스 · 목적 · 실행 파일의 모든 관계와 경로를 기억해야 해서 직접 컴파일하기 어렵다. make는 파일의 **상호 의존 관계를 파악**하여 실행 파일을 쉽게 만들어 준다.
- 형식:

```make
대상리스트: 의존리스트
	명령리스트
```

- 명령 줄은 반드시 **탭**으로 시작해야 하며, 공백으로 들여쓰면 `missing separator` 오류가 난다.

</details>

**05.** 다음 makefile로 `make`를 실행한 뒤 `copy.c`만 수정하고 다시 `make`를 실행했다. 두 번째 `make`에서 실행되는 명령을 순서대로 쓰시오.

```make
main: main.o copy.o
	gcc -o main main.o copy.o
main.o: main.c main.h
	gcc -c main.c
copy.o: copy.c copy.h
	gcc -c copy.c
```

<details><summary>풀이</summary>

```text
gcc -c copy.c
gcc -o main main.o copy.o
```

make는 의존 파일이 대상보다 최근에 수정된 경우에만 다시 만든다. `main.o`는 의존 파일이 바뀌지 않았으므로 다시 컴파일하지 않는다.

</details>

**06.** `main.c`, `first.c`, `second.c`로 이루어진 프로그램을 빌드하는 makefile을 다음 조건으로 작성하시오.

- 변수 `CC`(gcc), `OBJS`(목적 파일 목록), `TARGET`(main)을 쓴다.
- `make`만 입력하면 `main`을 만든다.
- `make clean`으로 목적 파일과 실행 파일을 지운다.

<details><summary>풀이</summary>

```make
CC=gcc
OBJS=main.o first.o second.o
TARGET=main

all: $(TARGET)

$(TARGET): $(OBJS)
	$(CC) -o $@ $(OBJS)

main.o: main.c
	$(CC) -c main.c
first.o: first.c
	$(CC) -c first.c
second.o: second.c
	$(CC) -c second.c

clean:
	rm -f *.o
	rm -f $(TARGET)
```

`$@`는 현재 대상의 이름(`main`)이다. 명령 줄은 탭으로 시작한다.

</details>

**07.** makefile 이름이 `mybuild.mak`일 때 빌드하는 명령을 쓰시오.

<details><summary>풀이</summary>

`make -f mybuild.mak`

</details>

---

[🏠 12주차 학습 가이드](README.md) · [◀ 12-1. 패키지 관리와 아카이브](12-1-package-archive.md) · 다음: [12-3. gdb ▶](12-3-gdb.md)
