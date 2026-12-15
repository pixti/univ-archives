package crowdfunding.dao;

import crowdfunding.dto.ProjectDTO;
import crowdfunding.dto.ProjectFilter;
import org.apache.ibatis.annotations.SelectProvider;

import java.util.List;

/**
 * 프로젝트 조회용 MyBatis 매퍼 인터페이스.
 *
 * <p>구현 클래스는 직접 작성하지 않는다. MyBatis가 실행 시점에 프록시 객체를 만들고,
 * {@link SelectProvider}에 지정된 {@link ProjectSqlProvider}의 메서드를 호출해
 * 검색 조건에 맞는 SQL 문자열을 동적으로 생성한 뒤 실행한다.
 * 조회 결과의 열은 별칭(AS)을 통해 {@link ProjectDTO}의 필드에 자동으로 매핑된다.</p>
 */
public interface ProjectMapper {
    /**
     * 서포터용 프로젝트 목록. 승인되고 펀딩 시작일이 지난 프로젝트만 대상으로
     * 이름·카테고리·진행 상태 필터와 정렬 기준을 적용한다.
     */
    @SelectProvider(type = ProjectSqlProvider.class, method = "search")
    List<ProjectDTO> search(ProjectFilter filter);

    /** 관리자용 프로젝트별 펀딩 현황. 총 펀딩 금액·달성률·서포터 수 기준 정렬을 지원한다. */
    @SelectProvider(type = ProjectSqlProvider.class, method = "adminStatus")
    List<ProjectDTO> adminStatus(ProjectFilter filter);

    /** 프로젝트 한 건의 상세 정보. 조회 권한(공개 여부)은 서비스 계층에서 확인한다. */
    @SelectProvider(type = ProjectSqlProvider.class, method = "detail")
    ProjectDTO detail(ProjectFilter filter);
}
