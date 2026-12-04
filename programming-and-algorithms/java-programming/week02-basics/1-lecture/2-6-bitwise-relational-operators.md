# 2-6. 수식 2: 비트 연산자 · 관계 연산자

[🏠 2주차 학습 가이드](../README.md) · [◀ 2-5. 수식 1: 수식 · 산술 연산자](2-5-expressions-arithmetic-operators.md) · 다음: [2-7. 수식 3: 논리 연산자 · 축약 대입 연산자 · 조건 연산자 ▶](2-7-logical-compound-assignment-conditional-operators.md)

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

- 💡 비트 AND는 네트워크에서 IP 주소와 서브넷 마스크로 네트워크 주소를 구할 때 쓴다(컴퓨터네트워크 [10-1 서브넷 마스크](../../../../computer-systems/computer-network/week10-ip-addressing/10-1-ip-address-basics.md#4-서브넷-마스크-subnet-mask)). 예: `192.168.10.77 & 255.255.255.0` = `192.168.10.0`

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

```
x >>  2 : 10000001 -> 11100000 (0xe0)   ← 부호 비트 1 로 채움
y >>  2 : 00001000 -> 00000010 (0x02)
x >>> 2 : 10000001 -> 00100000 (0x20)   ← 0 으로 채움
y >>> 2 : 00001000 -> 00000010 (0x02)
x <<  2 : 10000001 -> 00000100 (0x04)   ← 넘친 비트는 버려짐
y <<  2 : 00001000 -> 00100000 (0x20)
```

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
