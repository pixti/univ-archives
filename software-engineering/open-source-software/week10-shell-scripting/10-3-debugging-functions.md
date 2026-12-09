# 10-3. Shell 프로그래밍 디버깅과 함수

[🏠 10주차 학습 가이드](README.md) · [◀ 10-2. 흐름 제어](10-2-flow-control.md) · 다음 주차: [12주차 LINUX 개발 환경 (3) — 패키지 관리, C 프로그래밍, 디버깅 ▶](../week12-package-build-debug/README.md)

---

## 1. bash 디버깅

| 방법 | 범위 |
|---|---|
| `bash -x 스크립트` | 스크립트 전체를 디버깅 모드로 실행한다. |
| 첫 줄을 `#!/bin/bash -x`로 작성 | 스크립트 전체를 디버깅 모드로 실행한다. |
| `set -x` ... `set +x` | 스크립트 안에서 **일부 구간만**(in line) 디버깅한다. `set -x`로 시작, `set +x`로 종료 |

- `-x` 모드에서는 실행되는 명령이 변수 값이 채워진 상태로 앞에 `+`가 붙어 출력된다. 어느 줄이 어떤 값으로 실행됐는지 추적할 수 있다.

```bash
#!/bin/bash -x                       # 전체 디버깅
echo -n "Filename: "
read filename
if [ -f $filename ]; then
    echo "$filename file exists."
else
    echo "$filename does not exists."
fi
```

```bash
#!/bin/bash                          # 일부 구간 디버깅
echo -n "Filename: "
read filename
if [ -f $filename ]; then
    set -x                           # 디버깅 시작
    echo "$filename file exists."
    set +x                           # 디버깅 종료
else
    echo "$filename does not exists."
fi
```

```text
oss@Ubuntu:~$ bash -x ./isfile.sh
```

- `[ -f $filename ]`은 `$filename`이 **존재하는 일반 파일이면 참**이다.

---

## 2. 함수

```text
[function] 함수명() {      ← 함수 작성 (function 키워드는 생략 가능)
    명령들
}
함수명 [매개변수들]         ← 함수 사용
```

- 함수는 **호출하기 전에** 정의되어 있어야 한다.
- 함수 안에서 매개변수는 **`$1`, `$2`, ...** 로 받는다.

### 2.1 함수 정의와 호출

```bash
#!/bin/bash
function add() {
    a=100; b=200;
    echo `expr $a + $b`
}
add                                   # 300
```

### 2.2 매개변수 전달

```bash
#!/bin/bash
function add() {
    a=$1; b=$2;                       # 첫 번째, 두 번째 인자
    echo `expr $a + $b`
}
add 100 200                           # 300
```

### 2.3 결과를 변수로 받기: 명령 치환

```bash
#!/bin/bash
function add() {
    a=$1; b=$2;
    echo `expr $a + $b`
}
result=`add 100 200`; echo $result    # 함수가 echo로 출력한 값을 변수에 저장 → 300
```

### 2.4 `return`과 `$?`

```bash
#!/bin/bash
function add() {
    a=$1; b=$2;
    return `expr $a + $b`
}
add 200 55; echo $?                   # 255
```

- 함수의 `return` 값은 **종료 상태(EXIT_STATUS)** 로 전달되며, **`$?`** 로 확인한다.

![함수 결과를 돌려주는 두 방법](images/function-return.svg)

- ⚠ **주의**: `return`으로는 **0\~255 범위의 정수만** 전달할 수 있다. 종료 상태는 원래 성공(0) · 실패(0이 아닌 값)를 나타내는 용도이기 때문이다. `add 200 56`처럼 결과가 256이면 0이 된다. 그래서 계산 결과를 돌려줄 때는 `return`보다 `echo` + 명령 치환을 쓰는 것이 안전하다.
- 💡 **참고**: 함수 안에서 만든 변수는 기본적으로 **전역 변수**라서 함수 밖에서도 보인다. 함수 안에서만 쓰려면 `local a=$1`처럼 선언한다.

---

## 연습문제

**01.** 다음 상황에서 bash 디버깅을 켜는 방법을 쓰시오.

1. 스크립트 `isfile.sh`를 수정하지 않고 전체를 디버깅한다.
2. 스크립트 파일 안에서 전체를 디버깅하도록 설정한다.
3. 스크립트의 일부 구간만 디버깅한다.

<details><summary>풀이</summary>

1. `bash -x isfile.sh`
2. 첫 줄을 `#!/bin/bash -x`로 쓴다.
3. 구간 앞에 `set -x`, 뒤에 `set +x`를 쓴다.

</details>

**02.** 다음 스크립트를 `bash -x`로 실행했다. `a`와 `b`의 값이 각각 3, 4일 때 디버깅 출력에서 `c=...` 줄이 어떻게 보이는지 쓰시오.

```bash
#!/bin/bash
a=3
b=4
c=`expr $a + $b`
```

<details><summary>풀이</summary>

```text
+ a=3
+ b=4
++ expr 3 + 4
+ c=7
```

실행되는 명령이 변수 값이 채워진 상태로 `+`가 붙어 출력된다. 명령 치환 안에서 실행된 명령은 한 단계 깊어 `++`로 표시된다.

</details>

**03.** 다음 스크립트의 출력을 쓰시오.

```bash
#!/bin/bash
function mul() {
    echo `expr $1 \* $2`
}
function add() {
    return `expr $1 + $2`
}
r=`mul 6 7`
echo $r
add 100 50
echo $?
add 200 100
echo $?
```

<details><summary>풀이</summary>

```text
42
150
44
```

`return`은 0\~255만 전달하므로 300은 256으로 나눈 나머지인 44가 된다.

</details>

**04.** 다음 스크립트의 출력을 쓰고, 함수 안에서만 쓰는 변수로 만드는 방법을 쓰시오.

```bash
#!/bin/bash
x=1
function f() {
    x=2
}
f
echo $x
```

<details><summary>풀이</summary>

- 출력: `2` (함수 안에서 만든 변수는 기본적으로 전역 변수이다)
- 함수 안에서 `local x=2`로 선언하면 함수 밖의 `x`는 1로 남는다.

</details>

**05.** 다음 스크립트를 실행하면 오류가 난다. 이유를 쓰시오.

```bash
#!/bin/bash
hello
function hello() {
    echo "hello"
}
```

<details><summary>풀이</summary>

함수는 **호출하기 전에 정의**되어 있어야 한다. `hello`를 호출하는 시점에 아직 정의되지 않았으므로 `hello: command not found` 오류가 난다.

</details>

**06.** 파일 이름을 인자로 받아 일반 파일이면 `파일명 file exists.`, 디렉터리이면 `파일명 is a directory.`, 둘 다 아니면 `파일명 does not exist.`를 출력하는 함수 `check`를 작성하고, 스크립트에 전달된 첫 번째 인자로 호출하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
function check() {
    if [ -f $1 ]; then
        echo "$1 file exists."
    elif [ -d $1 ]; then
        echo "$1 is a directory."
    else
        echo "$1 does not exist."
    fi
}
check $1
```

</details>

**07.** 두 정수를 인자로 받아 큰 수를 출력하는 함수 `max`를 작성하고, 그 결과를 변수 `m`에 받아 `max = 값`으로 출력하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
function max() {
    if [ $1 -gt $2 ]; then
        echo $1
    else
        echo $2
    fi
}
m=`max 300 25`
echo "max = $m"
```

결과가 255를 넘을 수 있으므로 `return` 대신 `echo` + 명령 치환으로 받는다.

</details>

---

[🏠 10주차 학습 가이드](README.md) · [◀ 10-2. 흐름 제어](10-2-flow-control.md) · 다음 주차: [12주차 LINUX 개발 환경 (3) — 패키지 관리, C 프로그래밍, 디버깅 ▶](../week12-package-build-debug/README.md)
