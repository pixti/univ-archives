# 포함 라이브러리

JAR 파일은 저장소에 올리지 않았다. 아래 주소에서 받아 이 폴더(`lib/`)에 넣는다.

| 파일 | 강의 근거 | 받는 주소 |
|---|---|---|
| mysql-connector-j-8.4.0.jar | 3주차 커넥션 풀과 트랜잭션 강의 자료 | https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar |
| mybatis-3.5.19.jar | 5주차 MyBatis 강의 자료 | https://repo.maven.apache.org/maven2/org/mybatis/mybatis/3.5.19/mybatis-3.5.19.jar |

- 원본 JAR을 그대로 쓴다. 각 라이선스와 고지는 JAR 안의 META-INF에 있다.
- JDBC와 MyBatis는 같은 MyBatis 내장 POOLED DataSource를 사용한다. Commons DBCP, Lombok, Spring, JPA, 테스트 프레임워크는 쓰지 않았다.
