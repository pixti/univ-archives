# 13-6. 파일 6: 객체 직렬화

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-5. 파일 5: 토큰 분리하기](13-5-tokenizing.md) · 다음: [13-7. 파일 7: 파일 관리 (File 클래스) ▶](13-7-file-class.md)

> 관련 코드: [`code/SerializationTest.java`](code/SerializationTest.java), [`3-practice/files2/SerializeStudentsTest.java`](../3-practice/files2/SerializeStudentsTest.java)

**목차**

1. 객체 직렬화
2. [실습] 객체 직렬화 하기 · 복원 · transient
3. CSV(텍스트) 저장과 객체 직렬화 비교

---

## 1. 객체 직렬화

- **객체 직렬화**(serialization)는 실행할 때 동적으로 만들어지는 **인스턴스의 상태**(필드 값)를 저장하거나 네트워크로 전송하는 기술이다. 객체의 상태를 프로그램이 끝난 뒤에도 **지속**시키는 방법을 제공한다.
  - **직렬화**: 메모리의 객체 → 일렬로 늘어선 바이트(byte) 열
  - **역직렬화**(복원): 바이트 열 → 원래 구조 그대로의 객체
- 분산 환경에서 객체를 공유할 때 유용하게 쓰인다.
- 객체 상태는 **바이트 스트림**으로 메모리 상태 그대로 저장된다(메모장으로 열면 깨져 보인다).
- **`java.io.Serializable` 인터페이스를 구현한 클래스**로부터 만들어진 객체들만 직렬화할 수 있다. 구현하지 않으면 `NotSerializableException`이 난다.
  - `Serializable`은 메소드가 하나도 없는 **표시용(마커) 인터페이스**이다. "이 클래스는 직렬화해도 된다"는 표시만 한다([10-2 인터페이스](../../week10-inheritance/1-lecture/10-2-abstract-classes-interfaces.md#2-인터페이스)).
- 직렬화 작업에서 **제외**하려는 필드에는 **`transient`** 키워드를 붙인다(예: 비밀번호). 복원하면 그 필드는 기본값(`0`, `null`)이 된다.
- 직렬화할 때는 `ObjectOutputStream`의 **`writeObject()`**, 복원할 때는 `ObjectInputStream`의 **`readObject()`** 를 쓴다.
  - `readObject()`는 `Object`를 돌려주므로 원래 타입으로 **형변환**한다([10-3 클래스 형변환](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#3-클래스-형변환-type-casting)).
  - `readObject()`는 `IOException` 외에 `ClassNotFoundException`(저장된 객체의 클래스를 찾지 못함)도 처리해야 한다.

![객체 직렬화와 역직렬화](images/serialization.svg)

```java
ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("a.ser"));
oos.writeObject(obj);                                   // 직렬화

ObjectInputStream ois = new ObjectInputStream(new FileInputStream("a.ser"));
Student s = (Student) ois.readObject();                 // 복원 + 형변환
```

- `ObjectOutputStream`도 `DataOutputStream`처럼 저수준 `FileOutputStream`을 감싸는 **보조 스트림**이다.
- 💡 **참고**: `private static final long serialVersionUID = 1L;`은 클래스의 버전 번호이다. 저장한 뒤 클래스에 필드를 추가하는 등 모양이 바뀌면, 저장할 때와 복원할 때의 클래스가 같은지 이 번호로 확인한다(실습 2번).

---

## 2. [실습] 객체 직렬화 하기 · 복원 · transient

`Student` 객체 두 개를 `Vector`([12-3 Vector](../../week12-generics/1-lecture/12-3-list-arraylist-vector-stack.md#4-vector))에 넣고 `Vector`를 통째로 직렬화한 뒤, 다시 읽어 `Iterator`로 출력한다. `Vector`도 `Serializable`이어서 안에 든 객체까지 함께 저장된다.

강의는 같은 `Student`의 `id`에 `transient`를 붙여 다시 실행했다. 정리 코드는 한 번에 비교하도록 `id`가 `transient`인 `TransientStudent`를 함께 넣었다.

<!-- code: code/SerializationTest.java#Student,TransientStudent,main -->
```java
static class Student implements Serializable {   // 직렬화 하기 위해 인터페이스 구현
    String name;
    int id;
    String address;

    public Student(int id, String name, String add) {
        this.id = id;
        this.name = name;
        this.address = add;
    }
    public int getID() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
}

static class TransientStudent implements Serializable {
    String name;
    transient int id;                             // 직렬화 시에 제외됨 → 복원하면 기본값 0
    String address;

    public TransientStudent(int id, String name, String add) {
        this.id = id;
        this.name = name;
        this.address = add;
    }
    public int getID() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
}

public static void main(String[] args) {
    Vector<Object> v = new Vector<>();            // 강의 코드 : raw 타입 Vector
    v.add(new Student(2011, "홍길동", "경북 구미시"));
    v.add(new Student(2011, "장길산", "서울 도봉구"));
    v.add(new TransientStudent(2011, "임꺽정", "강원 춘천시"));
    try {
        FileOutputStream fos = new FileOutputStream(new File("test3.ser"));   // 강의: "c:\\Temp\\test3.txt"
        ObjectOutputStream oos = new ObjectOutputStream(fos);
        oos.writeObject(v);                       // 직렬화 : Vector 와 그 안의 객체들을 통째로
        oos.close();
        System.out.println("성공적으로 마쳤습니다.");
    } catch (IOException e) {
        e.printStackTrace();
    }

    try {
        FileInputStream fis = new FileInputStream(new File("test3.ser"));
        ObjectInputStream ois = new ObjectInputStream(fis);
        Vector<?> v2 = (Vector<?>) ois.readObject();   // 직렬화된 객체 읽기 (Object 로 반환 → 형변환)
        ois.close();
        Iterator<?> ite = v2.iterator();
        while (ite.hasNext()) {
            Object o = ite.next();
            if (o instanceof Student s) {
                System.out.println(s.getID() + s.getName() + s.getAddress());
            } else if (o instanceof TransientStudent t) {
                System.out.println(t.getID() + t.getName() + t.getAddress() + "   ← transient id");
            }
        }
    } catch (Exception e) {                       // IOException, ClassNotFoundException
        e.printStackTrace();
    }
}
```
<!-- /code -->

```text
성공적으로 마쳤습니다.
2011홍길동경북 구미시
2011장길산서울 도봉구
0임꺽정강원 춘천시   ← transient id
```

- `transient int id`는 직렬화에서 빠지므로 복원한 객체의 `id`는 `int`의 기본값 **0**이다.
- `s.getID() + s.getName()`은 `int + String`이라 문자열 연결이 되어 `2011홍길동`처럼 붙어서 나온다.
- `o instanceof Student s`는 검사와 형변환을 한 번에 하는 패턴 매칭이다([10-3 instanceof](../../week10-inheritance/1-lecture/10-3-binding-anonymous-classes-casting-wrapper-classes.md#5-instanceof-연산자)). 강의 코드는 `(Student) ite.next()`로 형변환했다.

---

## 3. CSV(텍스트) 저장과 객체 직렬화 비교

실습 1 · 2번은 같은 학생 데이터를 CSV 텍스트와 객체 직렬화로 저장했다([실습 files2](../3-practice/files2/README.md)).

| 비교 | CSV (텍스트) | 객체 직렬화 |
|---|---|---|
| 저장 형태 | 사람이 읽을 수 있는 문자열 `1,kim,40,50,60` | JVM이 읽는 이진(바이트) 데이터 |
| 쓰는 스트림 | `FileWriter` / `BufferedWriter`, `FileReader` / `BufferedReader` | `FileOutputStream` / `ObjectOutputStream`, `FileInputStream` / `ObjectInputStream` |
| 저장 · 복원 | `toString()`으로 문자열을 만들고, `split` · `parseInt`로 객체를 다시 만든다 | `writeObject()` / `readObject()`로 **파싱 없이** 통째로 |
| 필수 조건 | 없음 | `implements Serializable` |
| 메모장으로 열면 | 그대로 보인다 | 깨져 보인다 |

---

## 더 알아보기: 직렬화의 규칙 정리

| 규칙 | 설명 |
|---|---|
| 직렬화 가능 조건 | 클래스가 `Serializable`을 구현해야 한다. 아니면 `NotSerializableException`(`IOException`의 자식) |
| 필드도 직렬화 가능해야 | 필드의 타입이 직렬화할 수 없는 클래스이면 역시 예외. 그 필드에 `transient`를 붙여 제외할 수 있다 |
| 저장되지 않는 것 | `transient` 필드, `static` 필드 (static은 객체가 아니라 클래스에 속하므로) |
| 복원 시 제외된 필드 | 기본값 (`0`, `null`, `false`) |
| 컬렉션 · 배열 | `ArrayList`, `HashMap`, 배열은 직렬화를 지원하므로 안의 원소가 직렬화 가능하면 통째로 저장된다 |
| 읽는 순서 | 쓴 순서대로 `readObject()`, `readInt()` … |
| `serialVersionUID` | 클래스의 버전 번호. 저장할 때와 읽을 때 다르면 `InvalidClassException` |

### 객체 직렬화 vs 텍스트 저장

- 직렬화: 코드가 짧고 객체 구조를 그대로 복원한다. 하지만 **자바 프로그램끼리만** 읽을 수 있고, 클래스가 바뀌면 읽지 못할 수 있다.
- 텍스트(CSV · JSON): 사람이 읽을 수 있고 다른 언어 프로그램과도 주고받을 수 있다. 대신 저장 · 파싱 코드를 직접 짜야 한다.

---

## 연습문제

**01.** 객체 직렬화가 무엇인지 쓰고, 직렬화할 수 있는 클래스의 조건과 직렬화 · 복원에 쓰는 클래스와 메소드를 쓰시오.

<details><summary>풀이</summary>

- 실행 중 만들어진 객체의 상태를 바이트 열로 바꿔 파일에 저장하거나 네트워크로 보내는 기술이다.
- `java.io.Serializable` 인터페이스를 구현해야 한다.
- 직렬화: `ObjectOutputStream`의 `writeObject()`, 복원: `ObjectInputStream`의 `readObject()`

</details>

**02.** 다음 클래스의 객체 `new Member("hong", "1234", 20)`을 직렬화한 뒤 복원해서 `toString()`을 출력하면 어떻게 되는지 쓰시오.

```java
class Member implements Serializable {
    String id;
    transient String password;
    int age;
    Member(String id, String password, int age) { this.id = id; this.password = password; this.age = age; }
    public String toString() { return id + "/" + password + "/" + age; }
}
```

<details><summary>풀이</summary>

`hong/null/20` — `transient` 필드는 직렬화에서 빠지므로 복원하면 기본값(참조형은 `null`)이 된다.

</details>

**03.** `Serializable`을 구현하지 않은 클래스의 객체를 `writeObject()`로 저장하면 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

`java.io.NotSerializableException`이 발생한다(`IOException`의 자식).

</details>

**04.** `Student[] list`를 `list.ser`에 직렬화했다. 이 파일을 읽어 배열을 복원하는 코드를 쓰시오(예외 처리 포함).

<details><summary>풀이</summary>

```java
try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("list.ser"))) {
    Student[] list = (Student[]) ois.readObject();     // Object → Student[] 형변환
    for (Student s : list) System.out.println(s);
} catch (IOException | ClassNotFoundException e) {
    e.printStackTrace();
}
```

</details>

**05.** 다음 코드의 실행 결과를 쓰시오.

```java
ByteArrayOutputStream bo = new ByteArrayOutputStream();
try (ObjectOutputStream oo = new ObjectOutputStream(bo)) {
    oo.writeObject(new ArrayList<>(List.of("a", "b")));
    oo.writeInt(5);
}
try (ObjectInputStream oi = new ObjectInputStream(new ByteArrayInputStream(bo.toByteArray()))) {
    List<String> back = (List<String>) oi.readObject();
    System.out.println(back + " " + oi.readInt());
}
```

<details><summary>풀이</summary>

`[a, b] 5` — 쓴 순서대로 읽는다. `ArrayList`와 `String`은 직렬화를 지원한다.

</details>

**06.** `static int count`와 `transient int temp` 필드가 있는 객체를 직렬화한 뒤 복원했을 때 두 필드의 값이 어떻게 되는지 쓰시오.

<details><summary>풀이</summary>

`transient` 필드는 저장되지 않아 기본값 0이 된다. `static` 필드도 객체와 함께 저장되지 않으며, 복원한 뒤에는 그때 클래스에 있는 static 값을 그대로 쓴다.

</details>

**07.** `Serializable`을 구현하지 않은 클래스의 객체를 `writeObject`하면 어떤 예외가 나는지 쓰고, 그 예외가 checked인지 쓰시오.

<details><summary>풀이</summary>

`NotSerializableException` — `IOException`의 자식이라 checked 예외이다.

</details>

**08.** 직렬화한 뒤 클래스에 필드를 하나 추가했더니 저장해 둔 파일을 읽을 때 `InvalidClassException`이 났다. 원인과 대처 방법을 쓰시오.

<details><summary>풀이</summary>

클래스가 바뀌어 자동으로 계산되는 `serialVersionUID`가 달라졌기 때문이다. 처음부터 `private static final long serialVersionUID = 1L;`처럼 직접 정해 두면, 필드를 추가해도 같은 버전으로 보고 읽을 수 있다(추가된 필드는 기본값).

</details>

---

[🏠 13주차 학습 가이드](../README.md) · **[📖 강의 노트](13-1-stream-byte-stream.md)** · [💻 예제 코드](code/README.md) · [📝 퀴즈](../2-quiz/README.md) · [🧪 실습](../3-practice/files1/README.md) · [📮 과제](../4-assignment/files1/README.md)

[◀ 13-5. 파일 5: 토큰 분리하기](13-5-tokenizing.md) · 다음: [13-7. 파일 7: 파일 관리 (File 클래스) ▶](13-7-file-class.md)
