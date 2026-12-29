# 10-1. Shell 프로그래밍 기초 (스크립트, 변수, 표준 입력, 연산)

[🏠 10주차 학습 가이드](README.md) · 다음: [10-2. 흐름 제어 ▶](10-2-flow-control.md)

---

## 1. Shell Script와 Shell Program

| 용어 | 정의 |
|---|---|
| **쉘 스크립트**(Shell Script) | 쉘이나 명령 행 인터프리터에서 실행되도록 작성된 **batch 코드**이다. 환경 변수 설정, 프로그램 실행, 문자열 출력, 파일 처리 등을 할 수 있다. 파일 확장자가 없거나 `.sh` 확장자를 가진다. |
| **쉘 프로그램**(Shell Program) | 쉘 스크립트를 이용하여 특정 기능을 구현한 코드이다. 변수, 함수, 조건문, 반복문 등을 사용하여 로직을 구현한다. |

```bash
#!/bin/bash              # 쉘 명령을 순차적으로 실행
clear
ls -al
```

```bash
#!/bin/bash              # 흐름 제어를 활용한 명령 실행
echo -n "Your Age: "
read AGE
if [ $AGE -gt 20 ]; then
    echo "$AGE.. adult"
fi
```

---

## 2. 쉘 스크립트 파일 생성 절차

1. 텍스트 편집기(예: [8-3 vi](../week08-shell-vi-editor/8-3-vi-editor.md))를 이용해 쉘 스크립트를 작성한다.
2. 확장자를 `.sh`로 지정하여 저장한다.
3. 파일의 접근 권한을 **실행 가능하도록**(711, 755) 설정한다([4-3 숫자 모드](../week04-file-process-commands/4-3-file-attribute-commands.md#기호-모드와-숫자-모드)).
   - `-rw-rw-r--` → `-rwx--x--x`(711) 또는 `-rwxr-xr-x`(755)
4. 쉘 스크립트를 실행하고 수정한다.

![쉘 스크립트 작성과 실행 절차](images/script-workflow.svg)

```text
oss@Ubuntu:~$ vi name.sh
oss@Ubuntu:~$ ls -l name.sh
-rw-rw-r-- 1 oss oss 70 9월 17 12:38 name.sh       ← 실행 권한 없음
oss@Ubuntu:~$ chmod 711 name.sh
oss@Ubuntu:~$ ls -l name.sh
-rwx--x--x 1 oss oss 70 9월 17 12:38 name.sh       ← 실행 권한 부여
oss@Ubuntu:~$ ./name.sh                             ← 방법 1: 직접 실행 (실행 권한 필요)
oss@Ubuntu:~$ bash name.sh                          ← 방법 2: 쉘에 파일을 넘겨 실행
```

- ★ `./name.sh`처럼 파일을 직접 실행하려면 **실행 권한**이 있어야 한다. 현재 디렉터리는 보통 `PATH`(명령을 찾을 검색 경로, [8-2](../week08-shell-vi-editor/8-2-shell-environment.md#주요-환경-변수))에 없으므로 `./`를 붙인다.
- `bash name.sh`처럼 쉘에 파일 이름을 인자로 넘기면 실행 권한이 없어도 실행된다.

---

## 3. 쉘 스크립트의 구조

```bash
#!인터프리터          # 첫 줄: 스크립트를 처리할 인터프리터 정의
#
# 주석문
#
함수명() {            # 함수 정의
    명령들..
}
명령들..              # 명령
흐름 제어             # 조건문(if), 반복문(for) 등
함수 호출
```

- 첫 줄의 `#!`(셔뱅, shebang)은 이 스크립트를 실행할 **인터프리터의 경로**를 지정한다.

| 첫 줄 | 인터프리터 |
|---|---|
| `#!/bin/sh` | 본 쉘 (bourne shell) |
| `#!/bin/csh` | C 쉘 |
| `#!/bin/ksh` | 콘 쉘 |
| `#!/bin/bash` | 배시 쉘 |
| `#!/usr/bin/perl` | Perl 인터프리터 |
| `#!/usr/bin/python` | Python 인터프리터 |

- 첫 줄이 아닌 곳의 `#`은 **주석**이다.

---

## 4. 변수 사용: `$`

- 변수는 **선언 없이** 변수명에 값을 곧바로 저장할 수 있다.
- 변수를 사용할 때는 **`$` 뒤에 변수명**을 쓴다.
- 변수에 값을 대입할 때는 **`=` 양쪽에 공백 없이** 쓴다.
- 변수 값은 `echo` 명령으로 확인한다.

```bash
#!/bin/bash              # 변수 활용
a="hello, world"
echo $a                  # hello, world
b=10
echo $b                  # 10
echo "$a ... $b"         # hello, world ... 10
b=$a
echo "$a ... $b"         # hello, world ... hello, world
```

- 여러 명령을 `;`로 이어 한 줄에 쓸 수도 있다.

```bash
#!/bin/bash              # 위와 같은 코드
a="hello, world"; echo $a
b=10; echo $b; echo "$a ... $b"
b=$a; echo "$a ... $b"
```

- ⚠ **주의**: `a = 10`처럼 `=` 양쪽에 공백을 두면 쉘은 `a`를 **명령**으로, `=`과 `10`을 그 인자로 해석하여 `a: command not found` 오류가 난다.
- 💡 **참고**: 큰따옴표(`"..."`) 안에서는 `$변수`가 값으로 바뀌지만, 작은따옴표(`'...'`) 안에서는 바뀌지 않고 글자 그대로 출력된다.

### 💡 참고: 위치 매개변수와 특수 변수

| 변수 | 의미 |
|---|---|
| `$0` | 실행한 스크립트(명령)의 이름 |
| `$1`, `$2`, ... | 스크립트나 함수에 전달된 첫 번째, 두 번째 ... 인자 |
| `$#` | 전달된 인자의 개수 |
| `$@`, `$*` | 전달된 인자 전체 |
| `$?` | 직전 명령의 종료 상태(exit status). 성공이면 0 |
| `$$` | 현재 쉘의 PID |

---

## 5. 표준 입력: `read`

- 키보드로 값을 입력받으려면 **`read`** 명령을 사용한다.
- 입력받은 값은 `read` 명령의 매개변수(변수)에 저장된다.
- `echo`는 출력할 때 문자열 끝에 개행 문자를 붙인다. **`-n` 옵션**을 지정하면 개행 문자 없이 출력한다.

```bash
#!/bin/bash                    # 표준 입력 처리
echo "First Value: "           # 출력 후 줄바꿈 → 다음 줄에서 입력
read value1
echo $value1
echo -n "Second Value: "       # 줄바꿈 없이 출력 → 같은 줄에서 입력
read value2
echo -n $value2
```

### 예제: 사용자 계정 생성용 쉘 스크립트 (`myadduser.sh`)

입력한 이름으로 사용자 계정을 생성하고, 해당 계정이 어떻게 생성되었는지 확인한다.

```bash
#!/bin/bash
echo "==< 사용자가 입력한 계정 생성 예제 >=="
echo -n "생성할 계정: "
read username
useradd $username
echo "==< 생성된 계정 확인 >=="
cat /etc/passwd | grep ^$username
```

- `grep ^$username`은 `/etc/passwd`에서 **입력한 이름으로 시작하는** 행만 출력한다.
- `useradd`는 관리자 권한이 필요하므로 `sudo ./myadduser.sh`로 실행한다.

---

## 6. 정수 연산: `expr`

```text
expr <정수값1> 연산자 <정수값2>
```

- 사용 가능한 연산자: `+`, `-`, `\*`, `/`, `%`
- 연산식은 반드시 **역따옴표(`` ` ``)** 로 묶어야 한다(연산 결과를 변수에 넣기 위한 명령 치환).
- 연산자, 숫자, 변수, 기호 사이에는 **공백**이 있어야 한다.
- 괄호를 포함해야 하는 복잡한 연산식은 처리할 수 없다.

```bash
#!/bin/bash              # 연산 활용
a=10
b=20
c=`expr $a + $b`
echo "$a + $b = $c"      # 10 + 20 = 30
d=`expr $a - $b`
echo "$a - $b = $d"      # 10 - 20 = -10
e=`expr $a \* $b`
echo "$a * $b = $e"      # 10 * 20 = 200
f=`expr $a / $b`
echo "$a / $b = $f"      # 10 / 20 = 0   (정수 나눗셈)
g=`expr $a % $b`
echo "$a % $b = $g"      # 10 % 20 = 10
```

- ⚠ **주의**: 곱셈은 **`\*`** 로 쓴다. `*`만 쓰면 쉘이 메타 문자(모든 파일 이름)로 해석한다.
- ⚠ **주의**: `expr $a+$b`처럼 공백을 빼면 `10+20`이라는 문자열 하나로 보고 계산하지 않는다.
- 💡 **참고**: bash에서는 `c=$((a + b))`처럼 **산술 확장** `$(( ))`으로도 정수 연산을 할 수 있다. 이 경우 공백 규칙과 `\*` 이스케이프가 필요 없고 괄호도 쓸 수 있다.

---

## 7. 실수 연산: `bc`

- 독립 계산기로 실행하거나, **필터(`|`)** 를 활용하여 계산한다.
- 복잡한 연산이 가능하다: `^`(거듭제곱), `&&`(and), `||`(or), `!`(not), 괄호 연산
- **`bc -l`** 로 실행하면 수학 함수 라이브러리를 쓸 수 있다.

| 함수 | 의미 |
|---|---|
| `s(x)` | sine. x는 라디안 |
| `c(x)` | cosine. x는 라디안 |
| `a(x)` | arctangent. 결과는 라디안 |
| `l(x)` | 자연로그 |
| `e(x)` | e의 x제곱(지수 함수) |

```text
oss@Ubuntu:~$ bc
2*(3.141592*2)-8
4.566368
4^4
256
sqrt(256)
16
1/6
0                              ← 기본 scale이 0이라 소수점 이하 버림
a(1)
Runtime error ...              ← -l 없이 수학 함수를 쓸 수 없음
oss@Ubuntu:~$ bc -l
a(1)
.78539816339744830961          ← 20자리
1/6
.16666666666666666666
scale=5; c(1)
.54030                         ← 5자리
scale=10; 4*a(1)
3.1415926532
```

- **`scale`** 은 소수점 이하 자릿수이다. `bc`의 기본값은 0이고, `bc -l`의 기본값은 20이다.
- 스크립트에서는 파이프로 식을 넘겨 계산한다.
  ```bash
  pi=$(echo "scale=10; 4*a(1)" | bc -l)    # 파이 값 얻기
  ```

---

## 연습문제

**01.** `hello.sh`를 작성했더니 권한이 `-rw-rw-r--`이다. 이 스크립트를 실행하는 방법 두 가지를 명령으로 쓰고, 차이를 설명하시오.

<details><summary>풀이</summary>

1. `chmod 755 hello.sh` 다음 `./hello.sh` (실행 권한이 필요하다. 현재 디렉터리는 `PATH`에 없으므로 `./`를 붙인다)
2. `bash hello.sh` (쉘에 파일을 인자로 넘기므로 실행 권한이 없어도 된다)

</details>

**02.** 스크립트 첫 줄의 `#!/bin/bash`가 하는 일을 쓰고, 첫 줄이 아닌 곳의 `#`은 무엇인지 쓰시오.

<details><summary>풀이</summary>

- `#!`(셔뱅) 뒤에 이 스크립트를 실행할 **인터프리터의 경로**를 지정한다. `#!/bin/bash`는 배시 쉘로 실행한다.
- 첫 줄이 아닌 곳의 `#`은 **주석**이다.

</details>

**03.** 다음 스크립트의 출력을 쓰시오.

```bash
#!/bin/bash
a="hello"
b=10
echo "$a ... $b"
echo '$a ... $b'
b=$a
echo "$a ... $b"
```

<details><summary>풀이</summary>

```text
hello ... 10
$a ... $b
hello ... hello
```

작은따옴표 안의 `$a`는 값으로 바뀌지 않는다.

</details>

**04.** 다음 스크립트를 `./args.sh one two three`로 실행했을 때의 출력을 쓰시오.

```bash
#!/bin/bash
echo $0
echo $1 $3
echo $#
echo $@
```

<details><summary>풀이</summary>

```text
./args.sh
one three
3
one two three
```

</details>

**05.** 다음 스크립트의 출력을 쓰시오.

```bash
#!/bin/bash
a=17
b=5
echo `expr $a + $b`
echo `expr $a \* $b`
echo `expr $a / $b`
echo `expr $a % $b`
echo `expr $a+$b`
```

<details><summary>풀이</summary>

```text
22
85
3
2
17+5
```

`expr`의 나눗셈은 정수 나눗셈이다. 마지막 줄은 공백이 없어 `17+5`를 문자열 하나로 보고 그대로 출력한다.

</details>

**06.** 다음 코드의 잘못된 곳을 모두 찾아 고치시오.

```bash
#!/bin/bash
a = 10
b=20
c=`expr $a*$b`
echo $c
```

<details><summary>풀이</summary>

```bash
#!/bin/bash
a=10
b=20
c=`expr $a \* $b`
echo $c
```

- `=` 양쪽에 공백을 두면 `a`를 명령으로 해석한다.
- `expr`에서는 연산자 양쪽에 공백이 있어야 하고, 곱셈은 `\*`로 쓴다(`*`는 메타 문자).

</details>

**07.** 이름과 나이를 입력받아 `oss님은 내년에 21살입니다.`처럼 출력하는 스크립트를 작성하시오. 입력 안내 문구 뒤에서 줄을 바꾸지 않는다.

<details><summary>풀이</summary>

```bash
#!/bin/bash
echo -n "이름: "
read name
echo -n "나이: "
read age
next=`expr $age + 1`
echo "${name}님은 내년에 ${next}살입니다."
```

변수 이름 바로 뒤에 글자가 붙을 때는 `${name}`처럼 중괄호로 변수 이름의 끝을 표시한다.

</details>

**08.** 다음을 `bc`로 계산하는 명령을 쓰시오.

1. 1/3을 소수점 이하 4자리까지
2. 원주율(`4*a(1)`)을 소수점 이하 10자리까지 구해 변수 `pi`에 저장

<details><summary>풀이</summary>

1. `echo "scale=4; 1/3" | bc` → `.3333`
2. `pi=$(echo "scale=10; 4*a(1)" | bc -l)` (`a()`는 수학 라이브러리 함수라 `-l`이 필요하다)

</details>

---

[🏠 10주차 학습 가이드](README.md) · 다음: [10-2. 흐름 제어 ▶](10-2-flow-control.md)
