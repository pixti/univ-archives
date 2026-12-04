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
- ⚠ **주의**: `return`으로는 **0\~255 범위의 정수만** 전달할 수 있다. 종료 상태는 원래 성공(0) · 실패(0이 아닌 값)를 나타내는 용도이기 때문이다. `add 200 56`처럼 결과가 256이면 0이 된다. 그래서 계산 결과를 돌려줄 때는 `return`보다 `echo` + 명령 치환을 쓰는 것이 안전하다.
- 💡 **참고**: 함수 안에서 만든 변수는 기본적으로 **전역 변수**라서 함수 밖에서도 보인다. 함수 안에서만 쓰려면 `local a=$1`처럼 선언한다.
