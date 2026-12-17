# 0. 핵심 개념 요약 (시험 직전용)

[🏠 기말 대비 목록](README.md) · 다음: [1. 클래스 · static ▶](1-classes-static.md)

---

7~13주차 전체를 **개념 위주로 한 장**에 줄였다. 각 항목의 ⚠는 시험에서 가장 자주 틀리는 지점이다. 자세한 풀이가 필요하면 제목의 링크로 이동한다.

## 1. 클래스 · static ([자세히](1-classes-static.md))

- **static 필드 = 공동 통장** (클래스당 하나, 모든 객체 공유) / **일반 필드 = 개인 지갑** (객체마다 따로)
- ⚠ `ob1.z = 3; ob2.z = 4;`처럼 객체 이름으로 써도 static이면 **같은 칸을 덮어쓴다**.
- **static 메소드 안에서는 static 멤버만** 쓴다. 일반 필드 · 일반 메소드 · `this` ❌ (어느 객체의 것인지 모르기 때문)
- 필드는 기본값(0, `false`, `null`) 자동 초기화, **지역 변수는 초기화 안 하면 오류**
- **오버로딩**: 이름 같고 매개변수(개수 · 타입 · 순서)가 다름. ⚠ **반환형만 다르면 오류**
- **인수 전달은 항상 값 복사**. 객체의 **내용 변경**은 보이고, 매개변수에 **새 객체 대입**은 안 보인다.
- 한 파일에 `public class`는 **하나**, 이름은 파일명과 같게
- 내부 클래스 생성: `A.B in = outer.new B();` — 바깥 `private` 필드도 바로 쓴다.

## 2. 생성자 · 열거형 ([자세히](2-constructors-enum.md))

- 생성자는 **클래스명과 같고 반환형 없음**. ⚠ `void Cat()`은 생성자가 아니라 일반 메소드
- 생성자를 **하나라도 만들면 기본 생성자가 사라진다** → `new Cat()` 쓰려면 직접 작성
- `this(...)`는 같은 클래스의 다른 생성자 호출, **첫 줄**에만
- ⚠ `this(...)` 체이닝 출력은 **가장 안쪽 생성자의 출력이 먼저** 나온다.
- 초기화 순서: **static 블록(1회)** → 필드 초기값 · 초기화 블록 → 생성자 몸체
- `final` 필드는 **모든 생성자**에서 한 번 초기화
- 복사 생성자 `Cube(Cube c)`는 **새 객체**, `c2 = c1`은 **같은 객체 공유**
- enum: `ordinal()`은 **0부터**, `values()`는 전체 배열, 없는 이름의 `valueOf()`는 `IllegalArgumentException`
- `LocalDate`는 불변 → `plusDays()`는 **새 객체를 반환**

## 3. 상속 ([자세히](3-inheritance.md))

| | 오버로딩 | 오버라이딩 |
|---|---|---|
| 매개변수 | **다르다** | **같다** |
| 관계 | 같은 클래스 | 부모 - 자식 |
| 접근자 | 상관없음 | **좁힐 수 없음** |

- 자식 생성자 첫 줄에 `super(...)`가 없으면 **`super()` 자동 삽입** → 생성은 **부모 → 자식**, 소멸은 반대
- ⚠ 부모에 `P()`가 없으면 자식 생성자에서 `super(값)`을 직접 불러야 한다.
- 재정의된 부모 메소드는 `super.메소드()`. ⚠ `super.`를 빼면 **무한 재귀**
- 접근 범위: `public` > `protected`(+다른 패키지 자식) > default(같은 패키지) > `private`(같은 클래스)
- `final` 메소드는 재정의 불가, `final` 클래스는 상속 불가
- O/X 퀴즈 (1)~(9) 답: **X X X O O O X O O**

## 4. 추상 클래스 · 인터페이스 · 바인딩 ([자세히](4-abstract-interface-binding.md))

| | 추상 클래스 | 인터페이스 |
|---|---|---|
| 상속 | `extends` **1개** | `implements` **여러 개** |
| 필드 | 일반 필드 가능 | `public static final` **상수만** |
| 메소드 | 추상 + 일반 | 추상 + `default` + `static` |
| 생성자 | 있음 | 없음 |

- 둘 다 `new` 불가, **변수 타입으로는 사용 가능**
- 추상 메소드가 하나라도 있으면 클래스도 `abstract`, 추상 메소드는 몸체 `{ }` 없음
- ⚠ 인터페이스 메소드를 구현할 때 **`public` 필수**
- **바인딩 공식** `A a = new B();`
  - 호출 가능 여부 · 필드 · static 메소드 · 오버로딩 선택 → **왼쪽(A)**
  - 재정의된 메소드 실행 → **오른쪽(B)** (동적 바인딩)
- 업캐스팅은 자동, 다운캐스팅은 **실제 객체가 그 타입일 때만** 성공 (아니면 `ClassCastException`, 형제끼리는 컴파일 오류) → `instanceof`로 검사
- Wrapper: `Integer`는 -128~127만 캐시 → **비교는 `equals()`**, `null` 언박싱은 `NullPointerException`

## 5. 예외 처리 ([자세히](5-exceptions.md))

- 던질 수 있는 것은 **`Throwable` 계열만** (⚠ 문자열 throw 불가)
- **checked** (`IOException`, `FileNotFoundException`, `ClassNotFoundException`) → try-catch 또는 `throws` **필수**
- **unchecked** (`RuntimeException` 계열: NPE, 0 나누기, 인덱스, `NumberFormat`, `ClassCast`) → 강제 안 함
- `throw` = 몸체에서 **던짐** (`throw new X();`) / `throws` = 선언부에서 **떠넘김**
- ⚠ catch는 **자식 먼저, 부모 나중** (반대면 컴파일 오류). 처음 맞는 catch **하나만** 실행
- 예외가 난 줄 이후의 try 문장은 **건너뜀**
- **finally는 return이 있어도 실행**. 반환값은 finally **전에** 정해지고, finally 안의 `return`은 덮어쓴다.
- 사용자 예외: `extends Exception`(checked) / `RuntimeException`(unchecked), 메시지는 **`super(msg)`** → `getMessage()`
- `println(e)` → `java.lang.Exception: msg`

## 6. 지네릭 · 컬렉션 ([자세히](6-generics-collections.md))

- 지네릭에 **기본형 불가**: `ArrayList<Integer>`, `Integer[]`
- 지네릭 메소드: `public static <T> void f(T[] a)` — `<T>`는 반환형 **앞**
- 크기 비교는 `<T extends Comparable<T>>` + `compareTo()`. ⚠ `max(6, 3.52)`는 `Integer`와 `Double`이라 **컴파일 오류**
- `List<Integer>`는 `List<Number>`의 자식이 아니다. 읽기는 `? extends`, 넣기는 `? super`
- ⚠ `list.remove(1)` = **1번 위치**, `list.remove(Integer.valueOf(1))` = **값 1**
- `add(i, v)`는 끼워 넣기(크기 +1), `set(i, v)`는 바꾸기
- Stack = LIFO(`push` · `pop` · `peek`), Queue = FIFO(`offer` · `poll`), PriorityQueue = **작은 값부터**
- Set은 중복 불가, Map은 **같은 키로 put하면 값 덮어쓰기**. Hash~ 순서 없음 / Linked~ 넣은 순서 / Tree~ 정렬
- Map 반복: `for (Map.Entry<K, V> e : map.entrySet())` → `getKey()`, `getValue()`
- 반복 중 삭제는 `Iterator`의 `it.remove()`
- `Comparable`(`compareTo`, 자기 기본 기준) vs `Comparator`(`compare`, 외부 기준)

## 7. 파일 입출력 ([자세히](7-file-io.md))

- **바이트** 스트림: `InputStream` · `OutputStream` / **문자** 스트림: `Reader` · `Writer`
- 짝 맞추기: `FileOutputStream` ↔ `FileInputStream`, `OutputStreamWriter` ↔ `InputStreamReader`, `writeInt` ↔ `readInt`
- `DataOutputStream`은 기본형을 그대로 저장 (`int` 4, `double` 8, `boolean` 1, `char` 2바이트). **쓴 순서대로 읽는다**
- 보조 스트림은 **스트림을 감싸서** 생성: `new DataOutputStream(new FileOutputStream("a.dat"))`
- ⚠ `writeChars()`는 있지만 **`readChars()`는 없다** (길이 정보가 없어서). 문자열은 `writeUTF` / `readUTF`
- `write(int)`는 **하위 1바이트만** 저장, `read()`는 0~255, 끝이면 **-1**
- 255 저장: 바이트 형태 **4바이트**, 문자 형태 **3바이트**(유니코드 기준 6)
- 자바 `char` = 유니코드 **2바이트**. `'가'`는 MS949 2바이트, UTF-8 3바이트
- `OutputStreamWriter` 기본 인코딩 = **MS949**(수업 환경). ⚠ `getEncoding()`은 `"UTF-8"`을 **`UTF8`**로 돌려준다
- 인코딩 ≠ 디코딩이면 **한글 깨짐**
- `FileReader` · `FileWriter`는 기본 인코딩 고정, 파일명만 받음. `PrintWriter`는 `println(3.14)` 바로 가능
- `useDelimiter("\\s*또는\\s*")` → 앞뒤 공백까지 구분자. `"또는"`만 쓰면 토큰에 공백이 남아 `nextInt()` 오류
- ⚠ `nextInt()` 뒤 `nextLine()`은 남은 줄바꿈만 읽어 **빈 문자열**
- 버퍼는 `close()` · `flush()`해야 기록된다. `try (...)`는 자동으로 닫는다(연 순서의 **반대**로)
- 직렬화: `Serializable` 구현 + `writeObject` / `readObject`, **`transient` 필드는 제외**(복원 시 기본값)
- `File`은 **경로 정보**일 뿐 내용을 읽지 않는다

---

[🏠 기말 대비 목록](README.md) · 다음: [1. 클래스 · static ▶](1-classes-static.md)
