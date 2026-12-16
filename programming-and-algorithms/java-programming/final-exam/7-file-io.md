# 7. 파일 입출력 (13주차)

[🏠 기말 대비 목록](README.md) · [◀ 6. 지네릭과 컬렉션](6-generics-collections.md) · 다음: [실전 모의고사 ▶](8-mock-exam.md)

---

## 먼저 구분할 것

| 목적 | 클래스 | 핵심 |
|---|---|---|
| 바이트 입력·출력 | `FileInputStream` · `FileOutputStream` | 이미지, 바이너리 등 바이트 단위 |
| 문자 변환 | `InputStreamReader` · `OutputStreamWriter` | 바이트와 문자 사이 변환, 문자셋 지정 가능 |
| 문자 파일 | `FileReader` · `FileWriter` | 문자 단위 파일 입출력 |
| 성능 향상 | `BufferedInputStream` · `BufferedReader` 등 | 버퍼로 입출력 횟수 감소 |
| 기본형 데이터 | `DataInputStream` · `DataOutputStream` | `writeInt`/`readInt` 등 같은 순서·형식으로 읽고 씀 |
| 객체 | `ObjectInputStream` · `ObjectOutputStream` | 직렬화 가능한 객체 저장·복원 |
| 편의 입출력 | `Scanner` · `PrintWriter` | 토큰/행 입력, 서식 출력 |

## 시험에 자주 나오는 규칙

- `writeChar`/`readChar`는 문자 하나를 다루고, `writeChars(String)`는 문자마다 2바이트를 쓴다. `readChars` 메소드는 없다.
- `writeUTF`와 `readUTF`는 한 쌍으로 문자열을 저장하고 읽는다. `writeChars`에는 문자열 길이 정보가 없다.
- `OutputStreamWriter`는 문자 데이터를 지정된 문자셋으로 바이트화한다. 문자셋을 생략하면 실행 환경 기본값을 따른다. JDK 18 이상 기본 문자셋은 UTF-8이다.
- `InputStreamReader`는 바이트를 문자로 디코딩한다. 저장할 때와 읽을 때 문자셋이 다르면 문자가 깨질 수 있다.
- `Scanner.useDelimiter`는 정규식을 구분자로 받는다. `"\\s*또는\\s*"`는 `또는` 양쪽 공백까지 구분자로 처리한다.
- `File`은 파일/디렉터리 경로와 존재 여부 등을 다루는 객체다. 파일 내용을 읽고 쓰는 스트림 자체는 아니다.
- 스트림은 사용 후 닫는다. `try (...) {}` 형태의 try-with-resources는 블록 종료 시 자동으로 닫아 준다.
- 객체 직렬화 대상 클래스는 `Serializable`을 구현해야 한다. `transient` 필드는 기본 직렬화 대상에서 제외된다.

## 빠른 점검

1. `DataOutputStream.writeInt(42)`로 기록한 값은 어떤 메소드로 읽을까? → `DataInputStream.readInt()`
2. `writeChars("ABC")`가 기록하는 문자 데이터 크기는? → 6바이트
3. `File` 객체만 만들면 파일 내용이 읽히는가? → 아니다. 입력 스트림이나 Reader가 필요하다.
4. 파일은 UTF-8로 저장했는데 MS949로 디코딩하면? → 한글이 깨질 수 있다.
5. `Scanner`에서 `nextInt()`를 호출하기 전에 확인할 것은? → 다음 토큰이 정수인지, 구분자 적용 뒤 공백이 남지 않는지.

---

[🏠 기말 대비 목록](README.md) · [◀ 6. 지네릭과 컬렉션](6-generics-collections.md) · 다음: [실전 모의고사 ▶](8-mock-exam.md)
