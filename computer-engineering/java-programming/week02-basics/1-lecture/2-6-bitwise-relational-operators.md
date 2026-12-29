# 2-6. 수식 2: 비트 연산자 · 관계 연산자

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-5. 수식 1: 수식 · 산술 연산자](2-5-expressions-arithmetic-operators.md) · 다음: [2-7. 수식 3: 논리 연산자 · 축약 대입 연산자 · 조건 연산자 ▶](2-7-logical-compound-assignment-conditional-operators.md)

> 관련 코드: [`code/BitOperation.java`](code/BitOperation.java), [`code/ShiftOperation.java`](code/ShiftOperation.java), [`code/RelationOperation.java`](code/RelationOperation.java)

---

## 1. 비트 논리 연산자

| 연산자 | 이름 | 규칙 |
|---|---|---|
| `&` | 비트 AND | 두 비트가 모두 1일 때만 1 |
| `\|` | 비트 OR | 두 비트 중 하나라도 1이면 1 |
| `^` | 비트 XOR | 두 비트가 같으면 0, 다르면 1 |
| `~` | 비트 NOT | 0 → 1, 1 → 0 (비트를 반대로) |

| a | b | a & b | a \| b | a ^ b | \~a |
|:-:|:-:|:-:|:-:|:-:|:-:|
| 0 | 0 | 0 | 0 | 0 | 1 |
| 0 | 1 | 0 | 1 | 1 | 1 |
| 1 | 0 | 0 | 1 | 1 | 0 |
| 1 | 1 | 1 | 1 | 0 | 0 |

### [실습] 비트 연산자

```java
public class BitOperation {
    public static void main(String[] args) {
        byte x = (byte) 0x00, y = (byte) 0xFF;
        byte z;
        z = (byte) (x & y);
        System.out.println("& : " + z);
        z = (byte) (x | y);
        // 부호 있는 정수 -1 로 해석되어 출력되기 때문에 toUnsignedInt 사용
        System.out.println("| : " + Byte.toUnsignedInt(z));
        z = (byte) (x ^ y);
        System.out.println("^ : " + Byte.toUnsignedInt(z));
        z = (byte) ~y;
        System.out.println("~ : " + z);
    }
}
```

```
& : 0
| : 255
^ : 255
~ : 0
```

- **`(byte)` 캐스팅이 필요한 이유:** 자바는 byte/short끼리 연산해도 결과를 **int로 승격**한다. 그래서 byte 변수에 다시 넣으려면 강제 형변환을 해야 한다.
- **`0xFF`를 그냥 출력하면 `-1`이 나오는 이유:** byte는 부호가 있는 자료형이라 `11111111`을 2의 보수로 해석하면 -1이 된다. `Byte.toUnsignedInt()`를 쓰면 부호 없는 값 255로 볼 수 있다.

- 💡 비트 AND는 네트워크에서 IP 주소와 서브넷 마스크로 네트워크 주소를 구할 때 쓴다(컴퓨터네트워크 [10-1 서브넷 마스크](../../../../computer-engineering/computer-network/week10-ip-addressing/10-1-ip-address-basics.md#4-서브넷-마스크-subnet-mask)). 예: `192.168.10.77 & 255.255.255.0` = `192.168.10.0`

---

## 2. 시프트(Shift) 연산자

| 연산자 | 동작 |
|---|---|
| `a >> b` | a의 각 비트를 오른쪽으로 b비트 이동한다. 맨 앞(최상위)의 빈자리는 **시프트 전의 최상위 비트(부호 비트)** 로 채운다 → 부호 유지 (산술 시프트) |
| `a >>> b` | a의 각 비트를 오른쪽으로 b비트 이동한다. 맨 앞의 빈자리는 **0**으로 채운다 (논리 시프트) |
| `a << b` | a의 각 비트를 왼쪽으로 b비트 이동한다. 맨 뒤(최하위)의 빈자리는 **0**으로 채운다 |

- `a << n`은 a × 2ⁿ, `a >> n`은 a ÷ 2ⁿ과 같다(양수 기준, 버림).

### 8비트로 본 시프트 예

`x = 10000001`, `y = 00001000`일 때:

![8비트로 본 시프트 연산](images/shift-bits.svg)

> ⚠ **주의:** 이 예는 원리를 보여주는 8비트 그림이다. 실제 자바에서는 byte도 int(32비트)로 승격된 뒤 시프트되므로 결과가 다를 수 있다. 아래 실습은 `int`로 직접 확인하며, 값도 위 그림과 다르다.

### [실습] 시프트 연산자

`Integer.toBinaryString()` 메소드로 숫자를 2진 문자열로 바꿔 출력한다.

```java
public class ShiftOperation {
    public static void main(String[] args) {
        int x = 128, y = -128;
        System.out.println("x >> 2 : "  + Integer.toBinaryString(x) + " -> " + Integer.toBinaryString(x >> 2));
        System.out.println("y >> 2 : "  + Integer.toBinaryString(y) + " -> " + Integer.toBinaryString(y >> 2));
        System.out.println("x >>> 2 : " + Integer.toBinaryString(x) + " -> " + Integer.toBinaryString(x >>> 2));
        System.out.println("y >>> 2 : " + Integer.toBinaryString(y) + " -> " + Integer.toBinaryString(y >>> 2));
        System.out.println("x << 2 : "  + Integer.toBinaryString(x) + " -> " + Integer.toBinaryString(x << 2));
        System.out.println("y << 2 : "  + Integer.toBinaryString(y) + " -> " + Integer.toBinaryString(y << 2));
    }
}
```

```
x >> 2 : 10000000 -> 100000
y >> 2 : 11111111111111111111111110000000 -> 11111111111111111111111111100000
x >>> 2 : 10000000 -> 100000
y >>> 2 : 11111111111111111111111110000000 -> 111111111111111111111111100000
x << 2 : 10000000 -> 1000000000
y << 2 : 11111111111111111111111110000000 -> 11111111111111111111111000000000
```

- 양수 `x`는 `>>`와 `>>>`의 결과가 같다(128 → 32).
- 음수 `y`는 `>>`면 앞이 1로 채워져 -32가 된다. `>>>`면 앞이 0으로 채워져 아주 큰 양수 1073741792가 된다.
- `toBinaryString`은 앞쪽의 0을 생략하므로 출력 길이가 줄어 보인다.

---

## 3. 관계 연산자

- 두 피연산자가 주어진 관계를 만족하는지 검사하는 연산자이다.
- 만족하면 결과가 `true`, 만족하지 않으면 `false`이다.
- 조건식을 쓸 때 많이 사용한다.

| 연산자 | 의미 | 예 |
|---|---|---|
| `a < b` | a가 b보다 작으면 true | `3 < 5` : true / `5 < 3` : false |
| `a > b` | a가 b보다 크면 true | `5 > 3` : true / `3 > 5` : false |
| `a <= b` | a가 b보다 작거나 같으면 true | `3 <= 5` : true / `5 <= 3` : false |
| `a >= b` | a가 b보다 크거나 같으면 true | `5 >= 3` : true / `3 >= 5` : false |
| `a == b` | a가 b와 같으면 true | `5 == 5` : true / `5 == 3` : false |
| `a != b` | a가 b와 다르면 true | `5 != 3` : true / `5 != 5` : false |

> ⚠ **주의**
> - `=`(대입)와 `==`(비교)를 헷갈리지 않도록 한다.
> - String 내용을 비교할 때는 `==`가 아니라 `equals()`를 쓴다. `==`는 참조(주소)를 비교한다.
> - "x가 0 이상이고 100 이하이다"를 `0 <= x <= 100`으로 쓸 수 없다. `(0 <= x)`가 boolean이 된 다음 `boolean <= int`를 비교하게 되므로 컴파일 에러가 난다. `x >= 0 && x <= 100`처럼 논리 연산자로 나눠 쓴다. → [`2-quiz/ExpressionQuiz.java`](../2-quiz/ExpressionQuiz.java) 4번

### [실습] 관계 연산자

```java
public class RelationOperation {
    public static void main(String[] args) {
        int x = 3, y = 5;
        System.out.println(x < y);    // true
        System.out.println(x > y);    // false
        System.out.println(x <= y);   // true
        System.out.println(x >= y);   // false
        System.out.println(x == y);   // false
        System.out.println(x != y);   // true
    }
}
```

---

## 더 알아보기: 2의 보수와 비트 연산의 활용

### 음수는 2의 보수로 저장된다

양수 x의 비트를 모두 뒤집고(`~x`) 1을 더하면 -x가 된다. 그래서 **`~x == -x - 1`** 이 항상 성립한다.

| 값 | 8비트 표현 | 설명 |
|---|---|---|
| 5 | `0000 0101` | |
| ~5 | `1111 1010` | 비트 반전 = -6 |
| -5 | `1111 1011` | ~5 + 1 |
| -1 | `1111 1111` | 모든 비트가 1 |
| -128 | `1000 0000` | 8비트의 최솟값 |

- 맨 왼쪽 비트가 **부호 비트**이다(0이면 양수, 1이면 음수).
- `>>`는 부호 비트를 복사해 채우므로 음수가 음수로 남고, `>>>`는 0을 채우므로 음수가 큰 양수가 된다.

### 비트 연산을 쓰는 곳

| 하고 싶은 일 | 식 | 예 |
|---|---|---|
| 짝수 · 홀수 판별 | `(n & 1) == 0`이면 짝수 | `13 & 1` → 1 (홀수) |
| 특정 비트가 1인지 검사 | `(n & mask) != 0` | 4번째 비트: `(n & 8) != 0` |
| 특정 비트를 1로 | `n \| mask` | `5 \| 8` → 13 |
| 특정 비트를 0으로 | `n & ~mask` | |
| 특정 비트 뒤집기 | `n ^ mask` | |
| 2ⁿ 곱하기 · 나누기 | `x << n`, `x >> n` | `1 << 10` → 1024 |

- 권한 표시(읽기 4, 쓰기 2, 실행 1)처럼 여러 on/off 값을 정수 하나에 담을 때 쓴다. 리눅스의 `chmod 755`가 이 원리이다(오픈소스소프트웨어 [4-3](../../../../computer-engineering/open-source-software/week04-file-process-commands/4-3-file-attribute-commands.md)).

---

## 연습문제

**01.** 다음 식의 값을 쓰시오.

`6 & 3`, `6 | 3`, `6 ^ 3`, `~6`

<details><summary>풀이</summary>

`2`, `7`, `5`, `-7`

6 = `110`, 3 = `011` → AND `010`(2), OR `111`(7), XOR `101`(5). `~x`는 `-x - 1`이다.

</details>

**02.** 다음 식의 값을 쓰시오.

`1 << 4`, `64 >> 3`, `-16 >> 2`, `-16 >>> 28`

<details><summary>풀이</summary>

`16`, `8`, `-4`, `15`

`>>`는 부호 비트를 채워 부호를 유지하고, `>>>`는 0을 채운다. -16은 `1111...0000`이므로 28비트 밀면 앞의 1 네 개가 남아 `1111`(15)이 된다.

</details>

**03.** 정수 `n`의 오른쪽에서 네 번째 비트(값 8)가 1인지 검사하는 조건식을 쓰시오.

<details><summary>풀이</summary>

`(n & 8) != 0` 또는 `((n >> 3) & 1) == 1`

</details>

**04.** 다음 식의 값을 쓰시오.

`'a' < 'b'`, `5 == 5.0`, `10 / 3 == 3`, `0.1 + 0.2 == 0.3`

<details><summary>풀이</summary>

`true`, `true`, `true`, `false`

실수는 2진수로 정확히 나타낼 수 없는 값이 있어서 `0.1 + 0.2`는 `0.30000000000000004`이다. 실수는 `==`로 비교하지 않는다.

</details>

**05.** 다음 식의 값을 쓰시오.

`13 & 1`, `12 & 1`, `5 | 8`, `-1 >>> 28`, `~0`

<details><summary>풀이</summary>

`1`, `0`, `13`, `15`, `-1`

</details>

**06.** 다음 코드를 실행한 뒤 `m`의 값을 쓰시오.

```java
int m = 7;
m <<= 2;
m ^= 5;
```

<details><summary>풀이</summary>

`25` — 7 << 2 = 28 (`11100`), 28 ^ 5 = `11100` ^ `00101` = `11001` = 25

</details>

**07.** `~x == -x - 1`이 성립하는 이유를 2의 보수로 설명하시오.

<details><summary>풀이</summary>

2의 보수에서 `-x = ~x + 1`이다. 양변에서 1을 빼면 `~x = -x - 1`이 된다.

</details>

**08.** 정수 `flags`에서 세 번째 비트(값 4)를 켜고, 첫 번째 비트(값 1)를 끄는 식을 쓰시오.

<details><summary>풀이</summary>

`flags = (flags | 4) & ~1;`

</details>

**09.** 다음 관계식의 값을 쓰시오.

`'A' < 'a'`, `10 == 10.0`, `'a' == 97`, `true != false`

<details><summary>풀이</summary>

`true`, `true`, `true`, `true` — 문자는 유니코드 번호로 비교되고(65 < 97), 정수와 실수를 비교하면 정수가 실수로 바뀐다.

</details>

---

[🏠 2주차 학습 가이드](../README.md) · **[📖 강의 노트](2-1-program-structure-console-io-import.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 2-5. 수식 1: 수식 · 산술 연산자](2-5-expressions-arithmetic-operators.md) · 다음: [2-7. 수식 3: 논리 연산자 · 축약 대입 연산자 · 조건 연산자 ▶](2-7-logical-compound-assignment-conditional-operators.md)
