# 4-2. 반복문 2: do-while 문

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4-1. 반복문 1: while 문](4-1-while-loop.md) · 다음: [4-3. 반복문 3: for 문 ▶](4-3-for-loop.md)

> 관련 코드: [`code/ContinueQuestion.java`](code/ContinueQuestion.java), [`code/MenuCalculatorDoWhile.java`](code/MenuCalculatorDoWhile.java), [`code/NumberGuessingRepeat.java`](code/NumberGuessingRepeat.java), [`3-practice/iteration1/FuelEfficiency.java`](../3-practice/iteration1/FuelEfficiency.java), [`2-quiz/IterationQuiz.java`](../2-quiz/IterationQuiz.java)

---

## 1. do-while 문

> **Python에서는 제공하지 않음**

- while 문의 변형이다.
- while 문은 반복하기 **전에** 조건을 먼저 검사한다. do-while 문은 반복 내용을 **한 번 실행한 후** 조건을 검사한다.
- 그래서 **최소 한 번은 반복 내용이 실행된다.**

```java
do {
    반복 내용들
} while (조건식);     // 세미콜론(;) 필수
```

do-while은 아래 while 코드와 같은 일을 한다. 반복 내용(`aaa`)을 반복문 앞에 한 번 더 써 둔 모양이다.

```java
aaa;
while (조건식) {
    aaa;
}
```

- `while (조건식);` 끝의 **세미콜론**을 빠뜨리면 컴파일 에러가 난다. 반대로 **일반 while** 뒤에 `;`를 붙이면(`while (조건식);`) 빈 문장을 반복하는 무한루프가 될 수 있으니 조심한다.
- 파이썬에서 같은 동작이 필요하면 `while True:` + 마지막에 `if not 조건: break`로 흉내 낸다.

#### while과 do-while의 차이

```mermaid
flowchart LR
    subgraph W["while: 먼저 검사"]
        wc{"조건식"} -->|true| wb["반복 내용"] --> wc
        wc -->|false| we["종료"]
    end
    subgraph D["do-while: 먼저 실행"]
        db["반복 내용"] --> dc{"조건식"}
        dc -->|true| db
        dc -->|false| de["종료"]
    end
```

`x = 10; do { println(x); x--; } while (x < 6);`의 출력은 `10`이다(퀴즈 1-②).

- do-while은 블록을 무조건 한 번 실행하고, 조건을 뒤에서 검사한다. 조건이 true이면 다시 실행하고, false이면 빠져나온다.
- 따라서 `10`을 한 번 출력하고 x가 9가 된 뒤 `9 < 6`이 false라서 끝난다.
- 같은 코드를 while로 쓰면 처음부터 `10 < 6`이 false라서 아무것도 출력되지 않는다.
- 반복 횟수가 일정하지 않으면 for보다 while이 적절하고, 그중 무조건 한 번은 실행해야 하면 do-while이 적절하다. 실습 반복문1-2번(연비 계산)이 이 경우이다.

---

## 2. 사용자에게 반복 여부를 묻는 예제를 do-while로

4-1에서 while로 쓴 "계속 하시겠습니까?" 예제를 do-while로 다시 쓴다.
**반복 조건을 나중에 검사하기 때문에 cont를 `'y'`로 초기화할 필요가 없다.**

```java
char cont;
Scanner sc = new Scanner(System.in);
do {
    // 반복작업 내용
    ...
    System.out.println("계속 하시겠습니까 ? ('y' or 'n') ");
    cont = sc.next().charAt(0);
} while (cont == 'y');
```

| | while (4-1) | do-while (4-2) |
|---|---|---|
| 선언 | `char cont = 'y';` (초기화 필수) | `char cont;` (초기화 불필요) |
| 조건 검사 시점 | 블록 실행 **전** | 블록 실행 **후** |
| 최소 실행 횟수 | 0번 | 1번 |

do-while에서는 조건 검사 전에 반드시 블록 안의 `cont = sc.next().charAt(0);`이 실행된다. 그래서 컴파일러도 "cont에 값이 들어간 뒤 사용된다"는 것을 알고 에러를 내지 않는다.

---

## 3. [실습] 메뉴 반복 처리하기

4-1에서 while로 작성한 "메뉴 방식의 사칙연산"을 do-while로 바꾼다.

```java
boolean cont = true;
do {
    System.out.println("a : 덧셈, s : 뺄셈, m : 곱셈, d : 나눗셈, q : 종료 ");
    char c = sc.next().charAt(0);

    if (c == 'q') {
        System.out.println("프로그램을 종료하였습니다.");
        cont = false;
    }
    else if (!(c == 'a' || c == 's' || c == 'm' || c == 'd'))
        System.out.println("유효하지 않는 메뉴입니다.");
    else {
        ....
    }
} while (cont);
```

- 메뉴는 적어도 한 번은 보여 줘야 한다. 그래서 do-while이 자연스럽다.
- `char c`를 블록 **안에서** 선언했다. c는 반복마다 새로 읽는 값이고 블록 밖에서 쓸 일이 없으므로 이렇게 범위를 좁히는 편이 낫다.
- 4-1처럼 `boolean cont = true;`로 초기화했다. 하지만 do-while은 조건을 나중에 검사하므로 여기서는 초기값이 없어도 된다. 단, 모든 경로에서 cont에 값을 넣어 줘야 하므로 `else` 쪽에서도 대입이 필요해진다. 그래서 그냥 true로 초기화해 두는 편이 간단하다.

---

## 4. [실습] 숫자 맞히기 게임 반복하기

4-1의 숫자 맞히기 게임에 "게임을 더 진행할지" 물어보는 기능을 추가한다.

```java
...
do {    // 바깥 반복문 추가, 제어하기 위해 programCont 변수 선언하여 사용
    cont = true;
    System.out.println("게임을 시작합니다.");
    while (cont) {
        System.out.println("예측값 ? ");
        guess = sc.nextInt();
        if (guess > answer) System.out.println("정답보다 큽니다.");
        else if (guess < answer) System.out.println("정답보다 작습니다.");
        else {
            System.out.println("정답입니다!!!");
            cont = false;
        }
    }
    System.out.println("계속 하시겠습니까 ? ('y' or 'n') ");
    programCont = sc.next().charAt(0);
} while (programCont == 'y');
System.out.println("게임을 종료합니다.");
sc.close();
```

```
...
예측값 ?
7
정답보다 작습니다.
예측값 ?
9
정답입니다!!!
계속 하시겠습니까 ? ('y' or 'n')
y
게임을 시작합니다.
예측값 ?
```

#### 반복문 안의 반복문

- 바깥 do-while은 "게임 한 판"을 반복하고, 안쪽 while은 "한 판 안에서 예측"을 반복한다.
- 새 판을 시작할 때마다 `cont = true;`로 **다시 초기화**해야 한다. 그렇지 않으면 직전 판에서 false가 된 cont 때문에 안쪽 while에 들어가지 못한다. (퀴즈 3번 Σ·Π에서 안쪽 누적 변수를 매번 초기화하는 것과 같은 이야기)

> ⚠ **주의:** 4-1 코드처럼 answer를 **바깥 do 앞에서 한 번만** 만들면 두 번째 판부터 정답이 계속 같다. 새 판마다 다른 숫자가 나오게 하려면 `answer = rnd.nextInt(100) + 1;`을 do 블록 안(`cont = true;` 근처)에 둬야 한다. → [`code/NumberGuessingRepeat.java`](code/NumberGuessingRepeat.java)

---

## 더 알아보기: while과 do-while의 비교

| 구분 | `while` | `do-while` |
|---|---|---|
| 조건 검사 시점 | 본문 **앞** (사전 검사) | 본문 **뒤** (사후 검사) |
| 최소 실행 횟수 | 0번 | **1번** |
| 문법 끝 | `}` | `} while (조건);` ← 세미콜론 |
| 알맞은 상황 | 조건이 처음부터 거짓일 수 있을 때 | 먼저 한 번 해 봐야 조건을 알 수 있을 때 |

- **입력 검증**: 값을 먼저 입력받아야 올바른지 검사할 수 있으므로 `do-while`이 자연스럽다.
- **메뉴 반복**: 메뉴를 먼저 보여 주고, 사용자가 "종료"를 고를 때까지 반복한다.
- `do-while`로 쓴 것은 항상 `while`로 바꿀 수 있다. 첫 번째 실행을 반복문 앞에 한 번 더 쓰거나, 조건 변수를 처음에 참으로 만들어 두면 된다.

```java
// do-while                         // 같은 일을 while 로
do {                                boolean again = true;
    메뉴 출력, 입력, 처리;            while (again) {
} while (menu != 0);                    메뉴 출력, 입력, 처리;
                                        again = (menu != 0);
                                    }
```

---

## 연습문제

**01.** 다음 코드의 실행 결과를 쓰시오.

```java
int m = 10;
do {
    m++;
} while (m < 5);
System.out.println(m);
```

<details><summary>풀이</summary>

`11` — `do-while`은 조건을 나중에 검사하므로 조건이 처음부터 거짓이어도 **한 번은** 실행된다.

</details>

**02.** `while`과 `do-while`의 차이를 쓰고, `do-while`이 알맞은 상황의 예를 쓰시오.

<details><summary>풀이</summary>

`while`은 먼저 조건을 검사해 0번 실행될 수 있고, `do-while`은 먼저 실행한 뒤 검사해 최소 1번 실행된다. 메뉴를 먼저 보여 주고 사용자가 끝내기를 고를 때까지 반복하거나, 입력을 먼저 받고 올바른 값인지 검사할 때 알맞다.

</details>

**03.** `do-while` 문법에서 빠뜨리기 쉬운 것을 쓰시오.

<details><summary>풀이</summary>

`while (조건);` 끝의 **세미콜론**. `do { ... } while (조건);`

</details>

**04.** 1\~100 사이의 정수가 입력될 때까지 다시 입력받는 코드를 `do-while`로 쓰시오.

<details><summary>풀이</summary>

```java
int n;
do {
    System.out.print("1~100 입력 : ");
    n = sc.nextInt();
} while (n < 1 || n > 100);
```

</details>

---

[🏠 4주차 학습 가이드](../README.md) · **[📖 강의 노트](4-1-while-loop.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 4-1. 반복문 1: while 문](4-1-while-loop.md) · 다음: [4-3. 반복문 3: for 문 ▶](4-3-for-loop.md)
