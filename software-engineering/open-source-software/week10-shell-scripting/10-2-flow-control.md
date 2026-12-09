# 10-2. Shell 프로그래밍 흐름 제어 (조건문, 반복문, 패턴 검색)

[🏠 10주차 학습 가이드](README.md) · [◀ 10-1. 기초](10-1-shell-script-basics.md) · 다음: [10-3. 디버깅과 함수 ▶](10-3-debugging-functions.md)

---

## 한눈에 보기

| 구문 | 형식 | 반복 · 실행 조건 |
|---|---|---|
| 단일 조건문 | `if [ 조건식 ]; then 문장들; fi` | 조건이 참이면 실행 |
| 다중 조건문 | `if ...; then ...; elif [ 조건식 ]; then ...; else ...; fi` | 처음으로 참인 분기 실행 |
| `for` | `for 변수 in 값_목록; do 문장들; done` | 값 목록의 **개수만큼** 반복 |
| `while` | `while [ 조건식 ]; do 문장들; done` | 조건이 **참(TRUE)인 동안** 반복 |
| `until` | `until [ 조건식 ]; do 문장들; done` | 조건이 **거짓(FALSE)인 동안** 반복 |
| `case` | `case 변수 in 패턴) 문장들;; *) 문장들;; esac` | 변수와 일치하는 패턴 실행 |
| `select` | `select 변수 in 목록; do 문장들; done` | 번호 메뉴를 출력하고 선택을 반복 |

- ★ 블록을 닫는 키워드는 여는 키워드를 거꾸로 쓴 것이다: `if` ↔ `fi`, `case` ↔ `esac`. 반복문은 `do` ↔ `done`이다.

---

## 1. 조건문: `if`

### 1.1 조건식

```text
[ <피연산자> -<조건연산자> <피연산자> ]
```

- 조건식은 대괄호(`[ ]`) 안에 쓰며, **대괄호와 조건식 사이는 공백 한 칸**을 띄운다.

| 정수 비교 연산자 | 의미 |
|---|---|
| `-gt` | 크다 (`>`, greater than) |
| `-ge` | 크거나 같다 (`>=`, greater or equal) |
| `-eq` | 같다 (`==`, equal) |
| `-lt` | 작다 (`<`, less than) |
| `-le` | 작거나 같다 (`<=`, less or equal) |
| `-ne` | 같지 않다 (`!=`, not equal) |

| 문자열 검사 | 의미 |
|---|---|
| `-z 문자열` | 문자열이 비어 있다(null) |
| `-n 문자열` | 문자열이 비어 있지 않다(not null) |

- ⚠ **주의**: `[ $A >= $B ]`처럼 쓰면 쉘에 따라 `>=`, `<=`를 인식하지 못한다. 대괄호 안의 `>`는 리디렉션으로 해석된다. bash에서 실행하면 `>`가 출력 리디렉션이 되어 `=`라는 이름의 빈 파일이 생기고, 남은 `[ 10 20 ]`은 `unary operator expected` 오류가 난다. 정수 비교는 반드시 `-ge`, `-le` 같은 조건 연산자로 쓴다.
  ```bash
  ~$ A=10
  ~$ B=20
  ~$ if [ $A >= $B ]; then echo "TRUE"; else echo "FALSE"; fi    # 잘못된 비교
  ~$ if [ $A -ge $B ]; then echo "TRUE"; else echo "FALSE"; fi   # FALSE
  ```
- 💡 **참고**: 자주 쓰는 다른 검사로 `-f 파일`(일반 파일이 있으면 참), `-d 디렉터리`(디렉터리가 있으면 참), `문자열1 = 문자열2`(두 문자열이 같으면 참)가 있다.

### 1.2 단일 조건문

```text
if [ 조건식 ]
then
    <문장들>
fi
```

```bash
#!/bin/bash              # 단일 조건문
echo -n "A value: "
read A
echo -n "B value: "
read B
if [ $A -gt $B ]
    then
        echo "$A > $B"
fi
```

```bash
#!/bin/bash              # 위와 같은 코드 (한 줄에 쓰려면 then 앞에 ;)
echo -n "A value: "; read A
echo -n "B value: "; read B
if [ $A -gt $B ]; then echo "$A > $B"; fi
```

### 1.3 다중 조건문

```text
if [ 조건식 ]; then <문장들>
elif [ 조건식 ]; then <문장들>
else <문장들>
fi
```

```bash
#!/bin/bash              # 다중 조건문
echo -n "A value: "; read A
echo -n "B value: "; read B
if [ $A -gt $B ]; then
    echo "$A > $B"
elif [ $A -lt $B ]; then
    echo "$A < $B"
elif [ $A -eq $B ]; then
    echo "$A = $B"
else
    echo "error"
fi
```

```bash
#!/bin/bash              # 위와 같은 코드
echo -n "A value: "; read A
echo -n "B value: "; read B
if [ $A -gt $B ]; then echo "$A > $B"
elif [ $A -lt $B ]; then echo "$A < $B"
elif [ $A -eq $B ]; then echo "$A = $B"
else echo "error"; fi
```

- 💡 자바의 `if` · `else if` · `else`(자바프로그래밍 [3-1](../../../programming-and-algorithms/java-programming/week03-conditionals/1-lecture/3-1-if-statement.md#3-else-if-문))와 같은 구조이다. 쉘은 조건식을 `[ ]` 안에 쓰고(괄호 안쪽에 공백 필수), `elif`로 이어 가며 `fi`로 닫는다.

---

## 2. 반복문 (1): `for`

```text
for 변수 [in 변수값_목록]
do
    <문장들>
done
```

- **변수값 목록의 개수만큼** 반복하며, 반복할 때마다 목록의 값을 하나씩 변수에 넣는다.

```bash
#!/bin/bash
for n in 1 2 3 4 5           # 1부터 5까지 한 줄씩 출력
do
    echo $n
done
echo

for i in 1 2 3               # 중첩 for: i + j를 9번 출력
do
    for j in 1 2 3
    do
        result=`expr $i + $j`
        echo $result
    done
done

for filename in `ls *.sh`; do    # 명령 결과를 목록으로: .sh 파일마다 상세 정보 출력
    ls -l $filename; done
```

| 목록을 만드는 방법 | 예 | 의미 |
|---|---|---|
| 값 나열 | `for n in 1 2 3 4 5` | 나열한 값 |
| 명령 결과 | ``for f in `ls *.sh` ``, `for c in $(cat list.txt)` | 명령의 출력(공백 · 줄바꿈으로 나눔) |
| 범위 `{시작..끝}` | `for var in {1..5}` | 1, 2, 3, 4, 5 |
| 범위 `{시작..끝..증가}` | `for var in {1..10..2}` | 1, 3, 5, 7, 9 |
| C 언어 형식 | `for ((var=0; var<5; var++))` | 0, 1, 2, 3, 4 |

```bash
for var in {1..5}; do
    echo var value: $var; done

for var in {1..10..2}; do
    echo var value: $var; done

for ((var=0; var<5; var++)); do
    echo var value: $var; done

for catalog in $(cat list.txt); do
    echo current catalog: $catalog
done
```

- 💡 `for 변수 in 값_목록`은 목록의 원소를 하나씩 꺼내 쓰므로 자바의 foreach(자바프로그래밍 [4-4](../../../programming-and-algorithms/java-programming/week04-iteration/1-lecture/4-4-break-continue-nested-for-foreach.md#7-foreach-문))에 가깝다. 자바의 `for (초기식; 조건; 증감식)`과 같은 모양은 bash의 `for ((i=0; i<5; i++))`로 쓸 수 있다.

---

## 3. 반복문 (2): `while`

```text
while [ 조건식 ]
do
    <문장들>
done
```

- 조건식이 **참(TRUE)인 동안** 반복한다.

```bash
#!/bin/bash
while [ 1 ]              # while true와 같음: 무한 반복 (Ctrl+C로 종료)
do
    echo 'while test'
    sleep 1
done
```

```bash
#!/bin/bash              # 입력한 횟수만큼 반복
echo -n "count: "; read maxcnt
cnt=0
while [ $cnt -lt $maxcnt ]; do
    cnt=`expr $cnt + 1`
    echo "iteration.. $cnt"
    sleep 1
done
```

```bash
#!/bin/bash              # 구구단: 한 줄에 5개씩 출력
i=1
while [ $i -le 9 ]
do
    j=1
    while [ $j -le 9 ]
    do
        result=`expr $i \* $j`
        echo -ne "$i x $j = $result\t"
        j=`expr $j + 1`
        if [ $j -eq 6 ]; then echo; fi     # 5개 출력 후 줄바꿈
    done
    echo
    i=`expr $i + 1`
done
```

- `echo -ne`: `-n`은 줄바꿈 없이 출력, `-e`는 `\t`(탭) 같은 이스케이프 문자를 해석한다.

- 💡 조건이 참인 동안 반복하는 것은 자바의 `while`(자바프로그래밍 [4-1](../../../programming-and-algorithms/java-programming/week04-iteration/1-lecture/4-1-while-loop.md#1-while-문))과 같다. 자바에는 `until`이 없고, `while (!조건)`으로 쓴다.

---

## 4. 반복문 (3): `until`

```text
until [ 조건식 ]
do
    <문장들>
done
```

- 조건식이 **거짓(FALSE)인 동안** 반복한다. 즉 조건이 참이 되면 멈춘다. `while`과 조건이 반대이다.

![while과 until의 반복 조건](images/while-until.svg)

```bash
#!/bin/bash
until false              # 조건이 항상 거짓 → 무한 반복
do
    echo 'until test'
    sleep 1
done
```

```bash
#!/bin/bash              # while 예제를 until로: cnt가 maxcnt 이상이 될 때까지
echo -n "count: "; read maxcnt
cnt=0
until [ $cnt -ge $maxcnt ]; do
    cnt=`expr $cnt + 1`
    echo "iteration.. $cnt"
    sleep 1
done
```

```bash
#!/bin/bash              # 구구단을 until로
i=1
until [ $i -gt 9 ]
do
    j=1
    until [ $j -gt 9 ]
    do
        result=`expr $i \* $j`
        echo -ne "$i x $j = $result\t"
        j=`expr $j + 1`
        if [ $j -eq 6 ]; then echo; fi
    done
    echo
    i=`expr $i + 1`
done
```

- ★ 같은 반복을 `while`은 "계속할 조건"(`$cnt -lt $maxcnt`)으로, `until`은 "멈출 조건"(`$cnt -ge $maxcnt`)으로 쓴다.

---

## 5. 패턴 검색 (1): `case`

```text
case 변수 in
    패턴1) <문장들>;;
    패턴2) <문장들>;;
    *) <문장들>;;
esac
```

- 변수의 값과 일치하는 패턴의 문장들을 실행한다. 각 패턴의 끝은 **`;;`** 로 표시한다.
- `*)`는 위의 어떤 패턴과도 일치하지 않을 때 실행된다(기본값).

```bash
#!/bin/bash              # 입력값에 따라 분기
echo -n "Exit the program? "
read answer
case "$answer" in
    y) echo "exit..";;
    n) echo "no..";;
    *) echo "error..";;
esac
```

```bash
#!/bin/bash              # 첫 번째 인자($1)에 따라 분기: ./service.sh start
case $1 in
    start) echo "service start..";;
    stop) echo "service stop..";;
    restart) echo "service restart..";;
    *) echo "invalid argument..";;
esac
```

- 💡 자바의 `switch`(자바프로그래밍 [3-3](../../../programming-and-algorithms/java-programming/week03-conditionals/1-lecture/3-3-if-practice-switch-statement.md#2-switch-문))와 비슷하다. 쉘의 `;;`는 그 패턴의 끝을 뜻해 자바의 `break`처럼 아래 패턴으로 넘어가지 않게 하고, `*)`는 `default`에 해당한다.

---

## 6. 패턴 검색 (2): `select`

```text
select 변수 in 명령_목록
do
    <문장들>
done
```

- 목록을 **번호가 붙은 메뉴**로 출력하고, 사용자가 고른 항목을 변수에 넣어 문장들을 실행한다. 이를 반복한다.
- **메뉴 기반 쉘 스크립트**를 만들 때 사용한다. 보통 `case`와 함께 쓰고, `break`로 빠져나온다.

```bash
#!/bin/bash
echo "Select Command: "
select cmd in ls ps df quit
do
    case $cmd in
        ls) ls -lF;;
        ps) ps -aef | tail -3;;
        df) df -h | head -5;;
        quit) break;;
        *) echo "invalid..";;
    esac
done
```

```text
oss@Ubuntu:~$ ./select.sh
Select Command:
1) ls
2) ps
3) df
4) quit
#?                       ← 번호를 입력하는 프롬프트 (PS3)
```

---

## 연습문제

**01.** 다음 조건식을 쉘의 조건식으로 쓰시오.

1. `$A`가 `$B`보다 크거나 같다.
2. `$n`이 0이 아니다.
3. 문자열 `$str`이 비어 있다.
4. `data.txt`가 존재하는 일반 파일이다.
5. `backup`이 존재하는 디렉터리이다.

<details><summary>풀이</summary>

1. `[ $A -ge $B ]`
2. `[ $n -ne 0 ]`
3. `[ -z "$str" ]`
4. `[ -f data.txt ]`
5. `[ -d backup ]`

</details>

**02.** `if [$A -gt $B]; then echo big; fi`를 실행하면 오류가 난다. 이유를 쓰고 고치시오.

<details><summary>풀이</summary>

`[`도 명령이므로 대괄호와 조건식 사이에 **공백**이 있어야 한다. `[$A`를 한 단어로 읽어 명령을 찾지 못한다.

```bash
if [ $A -gt $B ]; then echo big; fi
```

</details>

**03.** 다음 스크립트의 출력을 쓰시오.

```bash
#!/bin/bash
for n in {1..10..3}
do
    echo -n "$n "
done
echo
for ((i=5; i>0; i-=2)); do echo -n "$i "; done
echo
```

<details><summary>풀이</summary>

```text
1 4 7 10 
5 3 1 
```

</details>

**04.** 다음 스크립트의 출력을 쓰시오.

```bash
#!/bin/bash
cnt=0
sum=0
while [ $cnt -lt 5 ]
do
    cnt=`expr $cnt + 1`
    sum=`expr $sum + $cnt`
done
echo "cnt=$cnt sum=$sum"
```

<details><summary>풀이</summary>

```text
cnt=5 sum=15
```

cnt가 1, 2, 3, 4, 5가 되면서 sum에 더해지고, cnt가 5가 되면 조건이 거짓이 되어 끝난다.

</details>

**05.** 4번 스크립트의 `while`을 `until`로 바꾸어 같은 결과를 내도록 조건식을 쓰시오.

<details><summary>풀이</summary>

```bash
until [ $cnt -ge 5 ]
```

`while`은 계속할 조건(`-lt 5`)을, `until`은 멈출 조건(`-ge 5`)을 쓴다.

</details>

**06.** 다음 스크립트를 `./svc.sh stop`, `./svc.sh reload`로 실행했을 때 각각의 출력을 쓰시오.

```bash
#!/bin/bash
case $1 in
    start) echo "service start..";;
    stop) echo "service stop..";;
    restart) echo "service restart..";;
    *) echo "invalid argument..";;
esac
```

<details><summary>풀이</summary>

- `./svc.sh stop` → `service stop..`
- `./svc.sh reload` → `invalid argument..` (어느 패턴과도 일치하지 않아 `*)`가 실행된다)

</details>

**07.** 정수 하나를 입력받아 양수이면 `positive`, 음수이면 `negative`, 0이면 `zero`를 출력하는 스크립트를 작성하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
echo -n "number: "; read n
if [ $n -gt 0 ]; then
    echo "positive"
elif [ $n -lt 0 ]; then
    echo "negative"
else
    echo "zero"
fi
```

</details>

**08.** 1부터 입력한 수 N까지의 합을 구해 출력하는 스크립트를 `while`을 사용하여 작성하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
echo -n "N: "; read N
i=1
sum=0
while [ $i -le $N ]
do
    sum=`expr $sum + $i`
    i=`expr $i + 1`
done
echo "1부터 $N까지의 합: $sum"
```

</details>

**09.** 현재 디렉터리의 `.sh` 파일마다 실행 권한을 주고 `파일명: done`을 출력하는 스크립트를 `for`를 사용하여 작성하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
for f in `ls *.sh`
do
    chmod 755 $f
    echo "$f: done"
done
```

`for f in *.sh`처럼 메타 문자로 목록을 만들어도 된다.

</details>

**10.** 2단부터 9단까지, 각 단의 9개 식을 한 줄에 탭으로 구분하여 출력하는 구구단 스크립트를 중첩 `for`로 작성하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
for i in {2..9}
do
    for j in {1..9}
    do
        echo -ne "$i x $j = `expr $i \* $j`\t"
    done
    echo
done
```

`-n`은 줄바꿈을 하지 않고, `-e`는 `\t`를 탭으로 해석한다.

</details>

**11.** `select`와 `case`를 사용하여 `date`, `who`, `quit` 메뉴를 보여 주고, 고른 명령을 실행하며 `quit`을 고르면 끝나는 스크립트를 작성하시오.

<details><summary>풀이</summary>

```bash
#!/bin/bash
select cmd in date who quit
do
    case $cmd in
        date) date;;
        who) who;;
        quit) break;;
        *) echo "invalid..";;
    esac
done
```

</details>

---

[🏠 10주차 학습 가이드](README.md) · [◀ 10-1. 기초](10-1-shell-script-basics.md) · 다음: [10-3. 디버깅과 함수 ▶](10-3-debugging-functions.md)
