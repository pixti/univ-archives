# 9주차 실습 · datetime-enum

[🏠 9주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/9-1-date-and-time.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 9주차 실습 · constructors](../constructors/README.md) · 다음: [9주차 과제 ▶](../../4-assignment/README.md)

| 파일 | 내용 |
|---|---|
| [DaysOfWeekTest.java](#1-요일-열거형) | 1. 요일 열거형 |
| [ShapeTest.java](#2-도형-열거형) | 2. 도형 열거형 (⚠ 출력 형식을 문제에 맞게 수정) |
| [MonthsTest.java](#3-월-열거형-참고-답안-valueof로-실제-이번-달) | 3. 월 열거형 (참고 답안, `valueOf`로 실제 이번 달) |
| [NowInfo.java](#4-현재-연--월--일--시--분-getmonthvalue) | 4. 현재 연 · 월 · 일 · 시 · 분 (`getMonthValue`) |
| [NewYorkTime.java](#5-뉴욕의-현재-시각) | 5. 뉴욕의 현재 시각 (`%02d`로 두 자리) |
| [LastDayOfMonth.java](#6-이번-달의-마지막-날) | 6. 이번 달의 마지막 날 ("2026년 November 30"으로 문제 변경. ⚠ `getDisplayName`) |
| [HundredDaysLater.java](#7-추가-문제-100일-뒤의-날짜-plusdays) | 7. 추가 문제: 100일 뒤의 날짜 (`plusDays`) |

원래 이클립스에서 Main(또는 Problem) 클래스로 작성한 코드는 문제에 맞는 이름으로 바꾸었다. 실행 결과에서 💡가 붙은 줄은 문제에 없는 확인용 출력을 덧붙인 것이다.

---

## 1. 요일 열거형

`9강 실습` · 📄 [`DaysOfWeekTest.java`](DaysOfWeekTest.java)

**문제:** 일요일부터 토요일까지를 나타내는 열거형 DaysOfWeek를 정의하고, 오늘(today)을 MONDAY로 지정해 출력하시오.

<!-- code: DaysOfWeekTest.java -->
```java
public class DaysOfWeekTest {
    enum DaysOfWeek {
        SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY
    }

    public static void main(String[] args) {
        DaysOfWeek today = DaysOfWeek.MONDAY;
        System.out.println("Today is " + today);
        System.out.println("💡 MONDAY.ordinal() = " + today.ordinal());
    }
}
```
<!-- /code -->

**실행 결과**

```text
Today is MONDAY
💡 MONDAY.ordinal() = 1
```

- enum은 가능한 값을 쉼표로 나열하여 선언한다(9-2).
- 열거 값은 "열거형이름.상수"로 쓰고, 출력하면 숫자가 아니라 이름이 그대로 나온다.
- 자바에는 이미 java.time.DayOfWeek 열거형(MONDAY \~ SUNDAY)이 있다. 이름이 겹치지 않게 DaysOfWeek로 지었다.
- `ordinal()`은 선언 순서(0부터)이다. SUNDAY를 먼저 선언했으므로 MONDAY는 1이다.

## 2. 도형 열거형

`9강 실습` · 📄 [`ShapeTest.java`](ShapeTest.java)

**문제:** CIRCLE, SQUARE, TRIANGLE, RECTANGLE을 값으로 가지는 열거형 Shape를 정의하고, 두 도형 변수(firstShape, secondShape)에 값을 넣어 출력하시오.

<!-- code: ShapeTest.java -->
```java
public class ShapeTest {
    enum Shape {
        CIRCLE, SQUARE, TRIANGLE, RECTANGLE
    }

    public static void main(String[] args) {
        Shape firstShape = Shape.CIRCLE;
        Shape secondShape = Shape.SQUARE;

        System.out.println("First shape: " + firstShape);
        System.out.println("Second shape: " + secondShape);

        // 💡 원래 작성했던 비교 코드
        if (firstShape == secondShape) {
            System.out.println("💡 같은 도형인가? Yes");
        } else {
            System.out.println("💡 같은 도형인가? No");
        }
    }
}
```
<!-- /code -->

**실행 결과**

```text
First shape: CIRCLE
Second shape: SQUARE
💡 같은 도형인가? No
```

- 열거형 변수를 선언하고 대입하며, `==`로 비교할 수 있다(9-2 "열거형 값 비교 가능").
- enum 상수는 프로그램 안에 딱 하나의 객체만 존재하므로 `equals()` 대신 `==`로 비교해도 안전하다.

> ⚠ **주의:** 처음 답은 `firstShape == secondShape`를 비교해 "No"만 출력해서 문제의 실행 결과(First shape: CIRCLE / Second shape: SQUARE)와 달랐다. 두 도형을 출력하는 줄을 추가하고, 비교는 확인용 출력으로 남겼다.
> ```java
> // ❌ 틀린 코드
> if (firstShape == secondShape) System.out.println("Yes");
> else System.out.println("No");
> // ✅ 고친 코드
> System.out.println("First shape: " + firstShape);
> System.out.println("Second shape: " + secondShape);
> ```

## 3. 월 열거형 (참고 답안, `valueOf`로 실제 이번 달)

`9강 실습` · 📄 [`MonthsTest.java`](MonthsTest.java)

**문제:** 1월부터 12월까지(JANUARY \~ DECEMBER)를 나타내는 열거형 Months를 정의하고, 이번 달을 SEPTEMBER로 지정해 출력하시오.

직접 풀지 않은 문제라 참고 답안으로 채웠다.

<!-- code: MonthsTest.java -->
```java
import java.time.LocalDate;

public class MonthsTest {
    enum Months {
        JANUARY, FEBRUARY, MARCH, APRIL, MAY, JUNE,
        JULY, AUGUST, SEPTEMBER, OCTOBER, NOVEMBER, DECEMBER
    }

    public static void main(String[] args) {
        Months thisMonth = Months.SEPTEMBER;
        System.out.println("이번 달 : " + thisMonth);
        System.out.println("💡 " + thisMonth + " 는 " + (thisMonth.ordinal() + 1) + "월");

        Months now = Months.valueOf(LocalDate.now().getMonth().name());
        System.out.println("💡 실제 이번 달 : " + now + " (" + (now.ordinal() + 1) + "월)");
    }
}
```
<!-- /code -->

**실행 결과** (마지막 두 줄은 실행 날짜에 따라 다르다)

```text
이번 달 : SEPTEMBER
💡 SEPTEMBER 는 9월
💡 실제 이번 달 : NOVEMBER (11월)
```

- 덤으로 "실제 이번 달"을 구해 보았다. `LocalDate.now().getMonth()`는 java.time.Month 열거형을 돌려주고, `.name()`으로 이름 문자열을 꺼낸 뒤 `Months.valueOf(...)`로 우리 열거형 값으로 바꾸었다. 두 열거형의 상수 이름이 같아서 가능하다.
- `values()`로 모든 상수를 꺼내 반복할 수 있다. `ordinal() + 1`이 몇 월인지가 된다.

## 4. 현재 연 · 월 · 일 · 시 · 분 (`getMonthValue`)

`9강 실습` · 📄 [`NowInfo.java`](NowInfo.java)

**문제:** LocalDateTime을 이용해 현재의 연, 월, 일, 시, 분을 각각 출력하시오.

<!-- code: NowInfo.java -->
```java
import java.time.LocalDateTime;

public class NowInfo {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        System.out.println("Year: " + now.getYear());
        System.out.println("Month: " + now.getMonthValue());
        System.out.println("Day: " + now.getDayOfMonth());
        System.out.println("Hour: " + now.getHour());
        System.out.println("Minute: " + now.getMinute());
    }
}
```
<!-- /code -->

**실행 결과** (실행 시각에 따라 다르다)

```text
Year: 2026
Month: 11
Day: 5
Hour: 15
Minute: 10
```

- `LocalDateTime.now()`는 팩토리 메소드로 현재 날짜 · 시각 객체를 얻는다.
- getter로 `getYear()`, `getMonthValue()`, `getDayOfMonth()`, `getHour()`, `getMinute()`를 쓴다.
- `getMonth()`는 Month 열거형(NOVEMBER)을, `getMonthValue()`는 숫자(11)를 돌려준다. "Month: 11"처럼 숫자가 필요하므로 `getMonthValue()`를 썼다.
- `getDay()`가 아니라 `getDayOfMonth()`이다. `getDayOfYear()`는 1월 1일부터 며칠째인지, `getDayOfWeek()`는 요일이다.

## 5. 뉴욕의 현재 시각

`9강 실습` · 📄 [`NewYorkTime.java`](NewYorkTime.java)

**문제:** ZonedDateTime을 이용해 뉴욕(America/New\_York)의 현재 시각을 "시:분:초"로 출력하시오.

<!-- code: NewYorkTime.java -->
```java
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class NewYorkTime {
    public static void main(String[] args) {
        ZonedDateTime nyTime = ZonedDateTime.now(ZoneId.of("America/New_York"));
        System.out.println("Time in New York: "
                + nyTime.getHour() + ":" + nyTime.getMinute() + ":" + nyTime.getSecond());

        // 💡 두 자리로 맞추기
        System.out.println(String.format("💡 Time in New York: %02d:%02d:%02d",
                nyTime.getHour(), nyTime.getMinute(), nyTime.getSecond()));
    }
}
```
<!-- /code -->

**실행 결과** (실행 시각에 따라 다르다)

```text
Time in New York: 1:12:44
💡 Time in New York: 01:12:44
```

- `ZonedDateTime.now(ZoneId.of("America/New_York"))`는 지정한 시간대의 현재 날짜 · 시각이다.
- `getHour()`, `getMinute()`, `getSecond()`로 항목을 꺼낸다.
- 문제의 실행 결과(5:10:1)처럼 숫자를 그대로 이어 붙이면 한 자리 수 앞에 0이 붙지 않는다. 05:10:01처럼 두 자리로 맞추려면 `String.format("%02d:%02d:%02d", ...)`를 쓴다(두 번째 줄).
- 뉴욕은 11월 첫째 일요일부터 EST(UTC-5), 3월 둘째 일요일부터 EDT(UTC-4, 서머타임)이다. ZonedDateTime이 자동으로 처리하므로 직접 계산할 필요가 없다.

## 6. 이번 달의 마지막 날

`9강 실습` · 📄 [`LastDayOfMonth.java`](LastDayOfMonth.java)

**문제:** 이번 달의 마지막 날짜를 구해 "AUGUST : 31"처럼 출력하시오. 수업에서는 "2026년 November 30"으로 출력되도록 문제를 바꾸었다.

<!-- code: LastDayOfMonth.java -->
```java
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

public class LastDayOfMonth {
    public static void main(String[] args) {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        Month month = today.getMonth();
        int lastDay = today.lengthOfMonth();

        System.out.println(year + "년 " + month + " " + lastDay);       // ❌ 대문자로 나온다

        String monthName = month.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        System.out.println(year + "년 " + monthName + " " + lastDay);   // ✅ November 로 나온다

        System.out.println("💡 원래 문제 형식 : " + month + " : " + lastDay);
        System.out.println("💡 마지막 날 : " + today.withDayOfMonth(today.lengthOfMonth()));
        System.out.println("💡 2028년 2월의 마지막 날 : " + LocalDate.of(2028, 2, 1).lengthOfMonth());
    }
}
```
<!-- /code -->

**실행 결과** (실행 날짜에 따라 다르다. 2026년 11월에 실행)

```text
2026년 NOVEMBER 30
2026년 November 30
💡 원래 문제 형식 : NOVEMBER : 30
💡 마지막 날 : 2026-11-30
💡 2028년 2월의 마지막 날 : 29
```

- `LocalDate.now()`로 오늘 날짜를, `getMonth()`로 Month 열거형을, `lengthOfMonth()`로 그 달의 일 수(= 마지막 날)를 얻는다.
- `TextStyle.SHORT`는 "Nov", `Locale.KOREAN`이면 "11월"이 된다.
- 다른 방법으로 `today.withDayOfMonth(today.lengthOfMonth())`는 마지막 날의 LocalDate를 만든다(9-1 with\~). 윤년도 자동으로 처리된다(2028년 2월 → 29).

> ⚠ **주의:** `getMonth()`를 그대로 출력하면 열거형 이름(대문자) NOVEMBER가 나온다. "November"로 쓰려면 `month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)`를 쓴다.
> ```java
> System.out.println(year + "년 " + month + " " + lastDay);        // ❌ 2026년 NOVEMBER 30
> System.out.println(year + "년 " + monthName + " " + lastDay);    // ✅ 2026년 November 30
> ```

## 7. 추가 문제: 100일 뒤의 날짜 (`plusDays`)

`9강 실습` · 📄 [`HundredDaysLater.java`](HundredDaysLater.java)

**문제:** 문제 본문은 자료에 없고 풀이 코드(Problem.java)만 남아 있다. 코드로 보아 "오늘로부터 100일 뒤의 연, 월, 일을 출력하라"는 문제이다.

<!-- code: HundredDaysLater.java -->
```java
import java.time.LocalDateTime;

public class HundredDaysLater {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tmpDay = now.plusDays(100);
        System.out.println(tmpDay.getYear() + " " + tmpDay.getMonth() + " " + tmpDay.getDayOfMonth());
    }
}
```
<!-- /code -->

**실행 결과** (실행 날짜에 따라 다르다. 2026-11-05에 실행)

```text
2027 FEBRUARY 13
```

- `plusDays(100)`은 100일 뒤의 "새" LocalDateTime 객체를 돌려준다. now 자체는 바뀌지 않는다(불변).
- 월 · 연이 바뀌는 계산(11월 → 다음 해 2월)도 plusDays가 알아서 해 준다.
- `getMonth()`는 Month 열거형이라 FEBRUARY처럼 대문자 이름이 나온다. 숫자가 필요하면 `getMonthValue()`를 쓴다.

---

[🏠 9주차 학습 가이드](../../README.md) · [📖 강의 노트](../../1-lecture/9-1-date-and-time.md) · [💻 예제 코드](../../1-lecture/code/README.md) · [📝 퀴즈](../../2-quiz/README.md) · **[🧪 실습](../README.md)** · [📮 과제](../../4-assignment/README.md)

[◀ 9주차 실습 · constructors](../constructors/README.md) · 다음: [9주차 과제 ▶](../../4-assignment/README.md)
