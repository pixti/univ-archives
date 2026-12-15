package crowdfunding.config;

import crowdfunding.dao.ProjectMapper;
import org.apache.ibatis.datasource.pooled.PooledDataSource;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import javax.sql.DataSource;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * DB 연결 설정을 읽고 연결 풀을 만드는 클래스.
 *
 * <p>설정 과정</p>
 * <ol>
 *   <li>실행 위치(작업 디렉터리)의 db.properties에서 드라이버·URL·계정·비밀번호를 읽는다.</li>
 *   <li>클래스패스의 mybatis-config.xml에 그 값을 넣어 MyBatis {@link SqlSessionFactory}를 만든다.</li>
 *   <li>MyBatis가 만든 연결 풀(POOLED DataSource)을 JDBC DAO에서도 함께 사용한다.</li>
 * </ol>
 * 따라서 MyBatis 매퍼와 일반 JDBC 코드가 같은 연결 풀을 공유한다.
 *
 * <p>{@link AutoCloseable}을 구현하므로 try-with-resources로 사용하면 종료 시 연결이 모두 닫힌다.</p>
 */
public class Database implements AutoCloseable {
    /** MyBatis 매퍼를 실행할 때 사용할 세션 팩토리 */
    private final SqlSessionFactory factory;
    /** JDBC 코드에서 Connection을 얻을 때 사용할 연결 풀 */
    private final DataSource dataSource;

    /**
     * db.properties와 mybatis-config.xml을 읽어 연결 풀을 준비한다.
     *
     * @throws RuntimeException 설정 파일을 읽지 못한 경우
     */
    public Database() {
        // 1. 접속 정보 읽기 (비밀번호가 코드에 들어가지 않도록 외부 파일로 분리)
        Properties properties = new Properties();
        try (Reader reader = new FileReader("db.properties", StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            throw new RuntimeException("db.properties 파일을 확인하세요.", e);
        }

        // 2. mybatis-config.xml의 ${DB_USER} 같은 자리표시자를 properties 값으로 채워 팩토리 생성
        try (Reader reader = Resources.getResourceAsReader("mybatis-config.xml")) {
            factory = new SqlSessionFactoryBuilder().build(reader, properties);
            // XML 매퍼 파일 대신 애너테이션 기반 매퍼 인터페이스를 직접 등록한다.
            factory.getConfiguration().addMapper(ProjectMapper.class);
            // 3. MyBatis가 만든 연결 풀을 꺼내 JDBC DAO에서도 재사용한다.
            dataSource = factory.getConfiguration().getEnvironment().getDataSource();
        } catch (IOException e) {
            throw new RuntimeException("mybatis-config.xml 파일을 확인하세요.", e);
        }
    }

    public DataSource getDataSource() {
        return dataSource;
    }

    public SqlSessionFactory getFactory() {
        return factory;
    }

    /** 연결 풀에 남아 있는 모든 DB 연결을 닫는다. */
    @Override
    public void close() {
        ((PooledDataSource) dataSource).forceCloseAll();
    }
}
