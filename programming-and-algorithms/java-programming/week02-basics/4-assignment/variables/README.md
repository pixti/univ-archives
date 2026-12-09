# 2주차 과제 · variables

[🏠 2주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/2-1-program-structure-console-io-import.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · **[📮 과제](../README.md)**

[◀ 2주차 과제 · expressions](../expressions/README.md) · 다음: [3주차 학습 가이드: 조건문 ▶](../../../week03-conditionals/README.md)

| 파일 | 내용 |
|---|---|
| [Test1.java](#1-오류-7개-찾아-고치기) | 1. 오류 7개 찾아 고치기 |
| [StudentInfo.java](#2-학생-정보-입력-및-출력) | 2. 학생 정보 입력 및 출력 |

---

## 1. 오류 7개 찾아 고치기

`2강 과제` · 📄 [`Test1.java`](Test1.java)

**문제:** 다음 프로그램의 오류를 수정하시오.

```java
public class Test1 {
    public static void main(String[] args) {
        String s = 'abc';
        System.out.print(s);

        double d = 12.3
        int f = d; // double 형을 int 형으로 저장
        System.out.print(f);

        Scanner sc = new Scanner(System.in);
        double db = sc.next();
        System.out.print(db);
        sc.close();
        String s = sc.next();
        System.out.print(s);
    }
}
```

| 번호 | 위치 | 오류 | 수정 |
|:-:|---|---|---|
| ① | `String s = 'abc';` | 작은따옴표는 문자(char) 하나만 감쌀 수 있다. | 문자열은 큰따옴표로 감싼다: `"abc"` |
| ② | `double d = 12.3` | 세미콜론(`;`)이 빠졌다. | `double d = 12.3;` |
| ③ | `int f = d;` | double(8byte) → int(4byte)는 정보 손실 가능성 때문에 자동 형변환되지 않는다. | `int f = (int) d;` (f에는 12가 저장되고 소수점 이하는 버려진다) |
| ④ | `double db = sc.next();` | `sc.next()`의 반환형은 String이다. | 실수는 `sc.nextDouble()`로 읽는다. |
| ⑤ | `sc.close();` 다음의 `sc.next()` | 닫힌 Scanner를 쓰면 실행 중 `IllegalStateException`이 발생한다. | `close()`는 입력을 모두 받은 뒤 마지막에 호출한다. |
| ⑥ | Scanner 사용 | Scanner를 import하지 않았다. | `import java.util.Scanner;`를 추가한다. |
| ⑦ | `String s = sc.next();` | 같은 메소드 안에서 변수 s를 다시 선언했다(중복 선언 에러). | 다른 이름(`s2`)을 쓰거나 `s = sc.next();`로 다시 대입한다. |

**수정한 코드**

<!-- code: Test1.java -->
```java
import java.util.Scanner; // ⑥ Scanner 를 쓰려면 import 필요

public class Test1 {
    public static void main(String[] args) {
        String s = "abc";              // ① ' ' → " "
        System.out.print(s);

        double d = 12.3;               // ② 세미콜론 추가
        int f = (int) d;               // ③ 강제 형변환 (double 형을 int 형으로 저장)
        System.out.print(f);

        Scanner sc = new Scanner(System.in);
        double db = sc.nextDouble();   // ④ next() → nextDouble()
        System.out.print(db);

        String s2 = sc.next();         // ⑦ 변수 중복 선언 해결
        System.out.print(s2);
        sc.close();                    // ⑤ 다 쓴 후 마지막에 close
    }
}
```
<!-- /code -->

**실행 예 (입력: 3.14 hello)**

```text
abc123.14hello
```

## 2. 학생 정보 입력 및 출력

`2강 과제` · 📄 [`StudentInfo.java`](StudentInfo.java)

**문제:** 학생 정보(이름, 생년월일, 학년, 토익 성적, 평균 학점)를 입력받아 출력하는 프로그램을 작성하시오.

<!-- code: StudentInfo.java -->
```java
import java.util.Scanner;

public class StudentInfo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print(">이름: ");
        String name = sc.next();
        System.out.print(">생년월일: ");
        String birth = sc.next();
        System.out.print(">학년: ");
        int grade = sc.nextInt();
        System.out.print(">토익 성적: ");
        int toeic = sc.nextInt();
        System.out.print(">평균 학점: ");
        double gpa = sc.nextDouble();
        sc.close();

        System.out.println(name + ", " + birth + ", " + grade + ", " + toeic + ", " + gpa);
    }
}
```
<!-- /code -->

**실행 예**

```text
>이름: 홍길동
>생년월일: 000101
>학년: 4
>토익 성적: 200
>평균 학점: 4.5
홍길동, 000101, 4, 200, 4.5
```

### 자료형 선택 이유

| 항목 | 자료형 | 이유 |
|---|---|---|
| 이름 | `String` | 문자열이다. |
| 생년월일 | `String` | 계산에 쓰지 않는 "번호" 성격이다. int로 받으면 2000년대생 "010824"의 앞자리 0이 사라진다. |
| 학년 | `int` | 정수이다. |
| 토익 성적 | `int` | 정수이다. |
| 평균 학점 | `double` | 소수점이 필요하다. |

---

[🏠 2주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/2-1-program-structure-console-io-import.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · [🧪 실습](../../3-practice/README.md) · **[📮 과제](../README.md)**

[◀ 2주차 과제 · expressions](../expressions/README.md) · 다음: [3주차 학습 가이드: 조건문 ▶](../../../week03-conditionals/README.md)
