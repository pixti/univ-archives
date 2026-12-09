# 9-1. 날짜와 시간 다루기 (DateTime)

[🏠 9주차 학습 가이드](../README.md) · **[📖 강의 노트](9-1-date-and-time.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 9주차 학습 가이드: DateTime · 열거형 · 생성자와 소멸자](../README.md) · 다음: [9-2. 열거형 (Enumerations) ▶](9-2-enumeration.md)

> 관련 코드: [`code/OldDateProblem.java`](code/OldDateProblem.java), [`code/InstantTest.java`](code/InstantTest.java), [`code/LocalDateTimeTest.java`](code/LocalDateTimeTest.java), [`code/ZonedDateTimeTest.java`](code/ZonedDateTimeTest.java), [`code/ElapsedTimeTest.java`](code/ElapsedTimeTest.java), [`3-practice/datetime-enum/`](../3-practice/datetime-enum/) (4\~7번)

---

## 1. 기존 Date 클래스의 문제점

- 자바 8 이전의 `java.util.Date` 클래스는 **thread safe하지 않았다**.
- 클래스 이름이 명확하지 않다. 이름은 `Date`(날짜)인데 시간까지 다룬다.
- 월이 0부터 시작하는 등 불편한 점이 많다.

```java
Date date = new Date();
System.out.println(date); // Thu May 30 09:54:50 KST 2024
long time = date.getTime();
System.out.println(time); // 1717030490129

Calendar birthDay = Calendar.getInstance();
birthDay.set(Calendar.YEAR, 1964);
birthDay.set(Calendar.MONTH, 8);
birthDay.set(Calendar.DATE, 24);
birthDay.getTime();
System.out.println(birthDay.getTime()); // Thu Sep 24 10:00:45 KST 1964
```

- `Calendar.MONTH`에 `8`을 넣었는데 출력은 `Sep`(9월)이다. `Calendar`는 월을 **0부터** 센다(0 = 1월). 그래서 9월을 원하면 `8` 또는 `Calendar.SEPTEMBER`를 넣어야 한다. 수업에서 말한 "월이 0부터 시작하는 불편함"이 바로 이것이다.
- `date.getTime()`은 1970-01-01 00:00:00 UTC(epoch)부터 지난 시간을 **밀리초**(long)로 돌려준다.
- 시각(`10:00:45`)은 `set`으로 바꾸지 않았으므로 `getInstance()`를 호출한 현재 시각이 그대로 남는다.
- "thread safe하지 않다"는 것은 여러 스레드가 같은 `Date`/`Calendar` 객체를 동시에 바꾸면 값이 꼬일 수 있다는 뜻이다. `java.time`의 클래스들은 **불변(immutable)** 객체라 이런 문제가 없다. (값을 바꾸는 메소드가 새 객체를 돌려준다. 4절 참고)

---

## 2. 기계용 시간 vs 인류용 시간

- 시간은 크게 **기계용 시간(machine time)** 과 **인류용 시간(human time)** 으로 나눈다.
- 기계용 시간: epoch(1970년 1월 1일 0시 0분 0초)부터 현재까지의 타임스탬프로 표현한다.
  - 기계가 다루는 시간으로, `Instant` 클래스를 제공한다.
- 인류용 시간: 우리가 흔히 쓰는 연, 월, 일, 시, 분, 초 등으로 표현한다.
  - `LocalDate`, `LocalDateTime`, `ZonedDateTime`, `LocalTime`, `MonthDay`, `Year`, `YearMonth`, `Month`, `OffsetDateTime`, `OffsetTime`, `Duration`, `Period` 등 다양한 클래스를 제공한다.

| 구분 | 표현 방식 | 대표 클래스 |
|---|---|---|
| 기계용 시간 | epoch부터의 초 + 나노초 | `Instant` |
| 인류용 시간 (시간대 X) | 연·월·일·시·분·초 | `LocalDate`, `LocalTime`, `LocalDateTime` |
| 인류용 시간 (시간대 O) | 연·월·일·시·분·초 + 시간대 | `ZonedDateTime`, `OffsetDateTime` |
| 기간 | 두 시점 사이의 길이 | `Duration`(시·분·초), `Period`(연·월·일) |

```mermaid
flowchart TD
    T["java.time"] --> MT["기계용 시간"]
    T --> HT["인류용 시간"]
    T --> DU["기간"]
    MT --> I["Instant<br/>epoch부터 초 + 나노초"]
    HT --> L["시간대 X (Local)"]
    HT --> Z["시간대 O"]
    L --> LD["LocalDate"]
    L --> LT["LocalTime"]
    L --> LDT["LocalDateTime"]
    Z --> ZDT["ZonedDateTime"]
    Z --> ODT["OffsetDateTime"]
    DU --> D["Duration (시·분·초)"]
    DU --> PE["Period (연·월·일)"]
    I -.->|"atZone(zoneId)"| ZDT
```

![기계용 시간과 인류용 시간](images/instant-vs-local.svg)

---

## 3. 기계 시간 - Instant

- EPOCH(1970년 1월 1일 0시 0분 0초)부터 현재까지의 타임스탬프를 제공한다.
- epoch-seconds를 나타내는 **long** 값과 나노초를 나타내는 **int** 값을 저장한다.

```java
Instant instant = Instant.now();
System.out.println(instant); // 2024-05-30T01:42:13.804485700Z
System.out.println(instant.getEpochSecond()); // 1717033693
System.out.println(instant.getNano()); // 98150300

ZoneId zone = ZoneId.systemDefault();
ZonedDateTime zonedDateTime = instant.atZone(zone);
System.out.println(zonedDateTime); // 2024-05-30T10:42:13.804485700+09:00[Asia/Seoul]

zone = ZoneId.of("America/Los_Angeles");
zonedDateTime = instant.atZone(zone);
System.out.println(zonedDateTime); // 2024-05-29T18:42:13.804485700-07:00[America/Los_Angeles]
```

- `Instant`를 그냥 출력하면 끝에 `Z`가 붙는다. `Z`는 UTC(협정 세계시, +00:00)라는 뜻이다. 그래서 한국 시각 10:42가 `01:42Z`로 찍힌다(한국은 UTC+9).
- `atZone(zone)`으로 **같은 순간**을 원하는 시간대의 날짜·시각으로 바꿔 볼 수 있다. 서울 10:42와 LA 전날 18:42는 같은 순간이다.
- 강의 예시의 `getNano()` 값(98150300)은 위 `instant`(…804485700)와 다른 실행에서 나온 값이라 숫자가 맞지 않는다. 같은 실행이라면 `804485700`이 나온다.
- 7강 과제 클래스1 4번 Stopwatch에서 `Instant`와 `Duration`을 이미 사용했다.

---

## 4. 휴먼 시간

- **특정 시간대를 고려한 표현**과 **시간대를 고려하지 않는 표현**으로 나눌 수 있다.
- 시간대 고려 표현: 타임존에 따라 표시 시간이 변하는 `ZonedDateTime`, `OffsetDateTime` 객체로 표현한다.
- 시간대를 고려하지 않는 표현: `Local`이라는 접두사로 구분한다. (예: `LocalDateTime`)

| 클래스 | 예 | 설명 |
|---|---|---|
| `LocalDateTime` | "오후 3시에 만나요." | 약속 시간만 정했다. (서울의 3시와 뉴욕의 3시는 다르다.) |
| `ZonedDateTime` | "서울 시간으로 오후 3시에 만나요." | 약속 시간과 장소(시간대)를 모두 정했다. 누가 어디에 있든 이 시간은 고유하다. |

---

## 5. 휴먼 시간 - LocalDateTime

- 자바 8 이후부터는 특정 날짜, 시간, 일시를 `java.time` 패키지의 `LocalDate`, `LocalTime`, `LocalDateTime` 객체로 다룬다.

```java
public final class LocalDate implements ... {
    private final int year;
    private final short month;
    private final short day;
    // ...
}

public final class LocalTime implements ... {
    private final byte hour;
    private final byte minute;
    private final byte second;
    private final int nano;
    // ...
}

public final class LocalDateTime implements ... {
    private final LocalDate date;
    private final LocalTime time;
    // ...
}
```

- 모든 필드가 `private final`이다. 한 번 만들어진 객체의 값은 **바꿀 수 없다(불변)**. 9-3에서 배우는 상수 필드(`final`)가 여기서 쓰인다.
- 클래스도 `final`이라 상속할 수 없다. (상속과 `final`의 세 가지 쓰임은 [10-1](../../week10-inheritance/1-lecture/10-1-inheritance-access-control-overriding.md#3-final-메소드-상속))
- `LocalDateTime`은 `LocalDate`와 `LocalTime`을 **필드로 가진다**(포함 관계). 7강의 `MyRectangle`이 `MyPoint`를 필드로 가진 것과 같은 구조다.

### 5-1. 객체 생성: 팩토리 메소드

- `LocalDateTime`을 생성하는 팩토리 메소드는 아래와 같이 정의되어 있다. `LocalDate`, `LocalTime`도 비슷하다.

```java
public static LocalDateTime now()
public static LocalDateTime now(ZoneId zone)
public static LocalDateTime of(int year, Month month, int dayOfMonth, int hour, int minute [, /* ... */])
public static LocalDateTime of(LocalDate date, LocalTime time)
public static LocalDateTime ofInstant(Instant instant, ZoneId zone)
…
```

- **팩토리 메소드**: `new LocalDateTime(...)` 대신 객체를 만들어 돌려주는 **static 메소드**다. `LocalDateTime`의 생성자는 `private`이라서 밖에서 `new`를 쓸 수 없다. 9-3의 "생성자가 `private`이면 같은 클래스 안에서만 생성 가능"이 실제로 쓰이는 예다.
- `of(...)`가 여러 개인 것은 **메소드 오버로딩**이다. (7-3, 퀴즈 참고)

### 5-2. 주요 메소드

```java
// isX(..)
public boolean isBefore(ChronoLocalDateTime<?> other)
public boolean isAfter(ChronoLocalDateTime<?> other)

// format(..)
public String format(DateTimeFormatter formatter)

// 타입 변환
public LocalTime toLocalTime()
public ZonedDateTime atZone(ZoneId zone)
public OffsetDateTime atOffset(ZoneOffset offset)
```

```java
// plus(..)
public LocalDateTime plusYears(long years)
public LocalDateTime plusMonths(long months)
public LocalDateTime plusWeeks(long weeks)
public LocalDateTime plusDays(long days)
public LocalDateTime plusHours(long hours)
public LocalDateTime plusMinutes(long minutes)
public LocalDateTime plusSeconds(long seconds)
public LocalDateTime plusNanos(long nanos)

// minus(..)
public LocalDateTime minusYears(long years)
public LocalDateTime minusMonths(long months)
public LocalDateTime minusWeeks(long weeks)
public LocalDateTime minusDays(long days)
public LocalDateTime minusHours(long hours)
public LocalDateTime minusMinutes(long minutes)
public LocalDateTime minusSeconds(long seconds)
public LocalDateTime minusNanos(long nanos)

// with(..)
public LocalDateTime withYear(int year)
public LocalDateTime withMonth(int month)
public LocalDateTime withDayOfMonth(int dayOfMonth)
public LocalDateTime withDayOfYear(int dayOfYear)
public LocalDateTime withHour(int hour)
public LocalDateTime withMinute(int minute)
public LocalDateTime withSecond(int second)
public LocalDateTime withNano(int nanoOfSecond)
```

- `plus~`, `minus~`, `with~`는 원래 객체를 바꾸지 않고 **새 객체를 돌려준다**(불변). 그래서 반드시 결과를 받아야 한다.
  ```java
  LocalDateTime d = LocalDateTime.now();
  d.plusDays(1);          // ❌ 결과를 버림 → d 는 그대로
  d = d.plusDays(1);      // ✅
  ```
- `with~`는 특정 항목만 **지정한 값으로 바꾼** 새 객체를 만든다. (예: `withDayOfMonth(1)` → 그 달의 1일)
- 값을 꺼내는 getter도 많이 쓴다: `getYear()`, `getMonth()`(→ `Month` 열거형), `getMonthValue()`(→ 1\~12), `getDayOfMonth()`, `getDayOfWeek()`, `getHour()`, `getMinute()`, `getSecond()`. 실습 DateTime 4번에서 사용했다.

### 5-3. 예제

```java
// factory
LocalDateTime now = LocalDateTime.now();
LocalDateTime datetime1 = LocalDateTime.of(2017, 1, 14, 10, 34);
LocalDateTime dateTime2 = LocalDateTime.of(2019, Month.MARCH, 28, 14, 33, 48, 000000);

// format
DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
String formatDateTime = now.format(format);

// plus & minus
LocalDateTime datetime3 = datetime1.plusDays(120);
LocalDateTime datetime4 = datetime1.minusDays(100);
```

```
datetime1 = 2017-01-14T10:34
dateTime2 = 2019-03-28T14:33:48
datetime3 = 2017-05-14T10:34      (120일 후)
datetime4 = 2016-10-06T10:34      (100일 전)
```

- `java.util.Calendar`와 달리 `LocalDateTime.of(2017, 1, ...)`의 `1`은 **1월**이다. 월을 숫자 대신 `Month.MARCH`처럼 열거형(9-2)으로 넘길 수도 있다.
- 마지막 인수 `000000`은 나노초다. 0으로 시작하는 정수 리터럴은 8진수로 해석되지만 값이 0이라 문제는 없다. (`010`을 쓰면 10이 아니라 8이 되니 주의)
- `DateTimeFormatter` 패턴 문자:

  | 문자 | 의미 | 예 |
  |---|---|---|
  | `yyyy` | 연도 | 2026 |
  | `MM` / `MMM` | 월(숫자) / 월(약어) | 11 / Nov (한국어 로케일이면 11월) |
  | `dd` | 일 | 05 |
  | `HH` / `hh` | 시(0\~23) / 시(1\~12) | 15 / 03 |
  | `mm` | **분** (대문자 `MM`은 월!) | 07 |
  | `ss` | 초 | 09 |
  | `a` | 오전/오후 | PM (한국어 로케일이면 오후) |
  | `z` | 시간대 이름 | KST |
- 실행해 볼 수 있도록 [`code/LocalDateTimeTest.java`](code/LocalDateTimeTest.java)에 `isBefore`, `with~`까지 넣었다.

---

## 6. 휴먼 시간 - ZonedDateTime

- 시간대를 고려한 시간을 표현한다.
- 특정 날짜를 한 시간대에서 다른 시간대로 변환하는 내장된(Built-in) 방법을 제공한다.
- Daylight Saving Time(일광 절약 시간, 서머타임)을 내부에서 완전히 처리한다.

```java
ZoneId zone = ZoneId.of("Asia/Seoul");  // 한국 내에서 ZoneId.systemDefault() 와 동일
ZonedDateTime zonedDateTime = ZonedDateTime.now(zone);

DateTimeFormatter globalFormat = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a z");
ZoneId istZoneId = ZoneId.of("Asia/Calcutta");
ZoneId estZoneId = ZoneId.of("America/New_York");

Instant instant = Instant.now();
ZonedDateTime currentISTime = instant.atZone(istZoneId);
System.out.println("Calcutta time : " + globalFormat.format(currentISTime));
ZonedDateTime zdt2 = instant.atZone(estZoneId);
System.out.println("New_York time : " + globalFormat.format(zdt2));
```

```
(실행 예: 2026-11-05 15:12 KST에 영어 로케일로 실행)
Calcutta time : 05-Nov-2026 11:42 AM IST
New_York time : 05-Nov-2026 01:12 AM EST
```

- `IST`는 인도 표준시(UTC+5:30), `EST`는 미국 동부 표준시(UTC-5)다. 서머타임 기간(3월\~11월 초)에는 뉴욕이 `EDT`(UTC-4)가 된다. `ZonedDateTime`이 이것을 자동으로 처리한다.
- `Asia/Calcutta`는 옛 이름이고 지금 정식 이름은 `Asia/Kolkata`다. 둘 다 동작한다.
- `MMM`, `a`, `z`는 **로케일**에 따라 글자가 달라진다. 한국어 Windows에서 실행하면 `05-11월-2026 11:42 오전 IST`처럼 나온다. 영어로 고정하려면 `DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mm a z", Locale.ENGLISH)`처럼 로케일을 넘긴다.
- 실습 DateTime 5번(뉴욕의 현재 시간)은 `ZonedDateTime.now(ZoneId.of("America/New_York"))`로 풀었다.

---

## 7. 프로그램 실행 시간 측정하기

### 7-1. `currentTimeMillis()` / `nanoTime()` 이용

```java
long start = System.currentTimeMillis();
// ...
long finish = System.currentTimeMillis();
long timeElapsed = finish - start;
```

- 밀리초 단위 (1000ms = 1s)

```java
long start = System.nanoTime();
// ...
long finish = System.nanoTime();
long timeElapsed = finish - start;
```

- 나노초 단위 (1,000,000,000ns = 1s)

### 7-2. Instant 클래스 이용

```java
Instant start = Instant.now();
// CODE HERE
Instant finish = Instant.now();
long timeElapsed = Duration.between(start, finish).toMillis();
```

- `System. nanoTime()`처럼 점 뒤에 공백이 있어도 된다. 자바는 `.` 앞뒤의 공백을 허용하므로 컴파일은 되지만 보통 붙여 쓴다.
- `currentTimeMillis()`는 "지금이 몇 시인지"(벽시계)를 알려 준다. 그래서 컴퓨터 시계가 바뀌면 측정값이 틀어질 수 있다. `nanoTime()`은 **경과 시간 측정 전용**이라 이런 영향이 없어 더 정확하다. 단, `nanoTime()` 값 자체는 날짜와 관계없는 숫자라 차이(`finish - start`)만 의미가 있다.
- `Duration.between(start, finish)`는 `toMillis()` 외에도 `toNanos()`, `toSeconds()`, `toMinutes()` 등으로 원하는 단위를 꺼낼 수 있다.
- 세 방법을 한 번에 비교하는 코드는 [`code/ElapsedTimeTest.java`](code/ElapsedTimeTest.java)에 있다.

---

## 더 알아보기: java.time의 클래스 고르기

| 클래스 | 나타내는 것 | 예 |
|---|---|---|
| `LocalDate` | 날짜 (연 · 월 · 일) | `2026-12-10` |
| `LocalTime` | 시각 (시 · 분 · 초) | `09:05:30` |
| `LocalDateTime` | 날짜 + 시각 (시간대 없음) | `2026-12-10T09:05:30` |
| `ZonedDateTime` | 날짜 + 시각 + **시간대** | `…T09:05:30+09:00[Asia/Seoul]` |
| `Instant` | 1970-01-01T00:00Z부터의 순간 (기계용) | 로그, 실행 시간 측정 |
| `Duration` | 시간의 길이 (초 · 나노초) | 2시간 15분 |
| `Period` | 날짜의 길이 (년 · 월 · 일) | 26년 7개월 |

### 핵심 성질

1. **불변 객체**: `plusDays()`, `withHour()` 같은 메소드는 원본을 바꾸지 않고 **새 객체**를 돌려준다. `d.plusDays(1);`만 쓰면 `d`는 그대로이다(`String`과 같은 성질).
2. **팩토리 메소드로 만든다**: `new`가 아니라 `now()`(현재), `of(…)`(지정), `parse("2026-12-10")`(문자열)로 만든다.
3. **월은 1부터**: 옛 `Date` / `Calendar`는 1월이 0이었지만 `java.time`은 1월이 1이다.
4. **달력 계산을 알아서 한다**: `2026-01-31`에 한 달을 더하면 2월 31일이 없으므로 **2월의 마지막 날**(`2026-02-28`)이 된다. 윤년도 계산한다.

### 자주 쓰는 계산

| 하고 싶은 일 | 코드 |
|---|---|
| 두 날짜 사이의 일 수 | `ChronoUnit.DAYS.between(시작, 끝)` |
| 두 날짜 사이의 년 · 월 · 일 | `Period.between(시작, 끝)` → `P26Y7M` |
| 날짜 비교 | `isBefore`, `isAfter`, `isEqual` |
| 원하는 모양으로 출력 | `t.format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm"))` |

- 패턴 문자: `yyyy` 연, `MM` 월(대문자), `dd` 일, `HH` 시(24시간), `mm` 분(소문자), `ss` 초. `MM`과 `mm`을 헷갈리지 않는다.

---

## 연습문제

**01.** `LocalDate d = LocalDate.of(2026, 12, 9);`일 때 다음 식의 결과를 쓰시오.

`d.plusDays(30)`, `d.getDayOfWeek()`, `d.getMonth()`, `d.isLeapYear()`, `d.withDayOfMonth(1)`

<details><summary>풀이</summary>

`2027-01-08`, `WEDNESDAY`, `DECEMBER`, `false`, `2026-12-01`

`java.time`의 객체는 바뀌지 않으므로(immutable) `plusDays()`는 새 객체를 돌려준다. `d`는 그대로이다.

</details>

**02.** 기계용 시간과 인류용 시간을 나타내는 클래스를 각각 쓰고 차이를 설명하시오.

<details><summary>풀이</summary>

- 기계용: `Instant` — 1970-01-01T00:00:00Z부터 흐른 시간(초 · 나노초). 시간대 개념이 없다.
- 인류용: `LocalDate` · `LocalTime` · `LocalDateTime`(시간대 없음), `ZonedDateTime`(시간대 포함) — 연 · 월 · 일 · 시 · 분처럼 사람이 쓰는 단위

</details>

**03.** `LocalDateTime`의 객체를 `new`가 아니라 `now()`, `of()`로 만드는 이유를 쓰시오.

<details><summary>풀이</summary>

생성자를 숨기고 **팩토리 메소드**로 객체를 만들게 했기 때문이다. `now()`는 현재 시각, `of(...)`는 지정한 날짜 · 시간으로 객체를 만든다.

</details>

**04.** 어떤 작업의 실행 시간을 밀리초 단위로 재는 코드를 두 가지 방법으로 쓰시오.

<details><summary>풀이</summary>

```java
long start = System.currentTimeMillis();
작업();
long end = System.currentTimeMillis();
System.out.println(end - start + " ms");

Instant s = Instant.now();
작업();
Instant e = Instant.now();
System.out.println(Duration.between(s, e).toMillis() + " ms");
```

</details>

---

[🏠 9주차 학습 가이드](../README.md) · **[📖 강의 노트](9-1-date-and-time.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/README.md) · [📮 과제](../4-assignment/README.md)

[◀ 9주차 학습 가이드: DateTime · 열거형 · 생성자와 소멸자](../README.md) · 다음: [9-2. 열거형 (Enumerations) ▶](9-2-enumeration.md)
