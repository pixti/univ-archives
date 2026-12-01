package org.example.persistence;

import org.apache.commons.dbcp2.BasicDataSource;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * [3-1 커넥션 풀] Commons DBCP2의 BasicDataSource(커넥션 풀)를 하나만 만들어 제공한다
 * DB 접속 정보는 클래스패스의 config/db.properties에서 읽는다 (db.properties.example 참고)
 * 해설 · 실행 결과 → README.md
 */
public class PooledDataSource {
    private static BasicDataSource basicDS;

    // static 블록: 이 클래스가 처음 사용되어 초기화될 때 한 번만 실행된다
    static {
        basicDS = new BasicDataSource();
        Properties properties = new Properties();

        // FileInputStream("src/main/resources/...")은 jar로 배포하면 경로가 없어지므로 클래스패스 기준으로 읽는다
        try (InputStream inputStream = PooledDataSource.class.getClassLoader()
                .getResourceAsStream("config/db.properties")) {
            if (inputStream == null) {   // 💡 추가: 파일이 없으면 원인을 바로 알 수 있게
                throw new IllegalStateException(
                        "config/db.properties가 없다. db.properties.example을 복사해서 만든다.");
            }
            properties.load(inputStream);
        } catch (IOException e) {
            e.printStackTrace();
        }

        basicDS.setDriverClassName(properties.getProperty("DRIVER_CLASS"));   // JDBC 드라이버 로드
        basicDS.setUrl(properties.getProperty("DB_CONNECTION_URL"));
        basicDS.setUsername(properties.getProperty("DB_USER"));
        basicDS.setPassword(properties.getProperty("DB_PWD"));

        // 커넥션 풀 설정
        basicDS.setInitialSize(10);   // 처음 getConnection() 때 만들어 둘 커넥션 수
        basicDS.setMaxTotal(10);      // 동시에 빌려줄 수 있는 최대 커넥션 수
        basicDS.setMaxIdle(10);       // 💡 추가: 반납 후 풀에 남길 최대 수 (기본값 8). maxTotal과 같게
    }

    public static DataSource getDataSource() {
        return basicDS;
    }
}
