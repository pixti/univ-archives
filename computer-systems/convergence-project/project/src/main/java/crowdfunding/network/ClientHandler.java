package crowdfunding.network;

import crowdfunding.dto.MemberDTO;
import crowdfunding.dto.ProjectFilter;
import crowdfunding.dto.RewardImageDTO;
import crowdfunding.service.BusinessException;
import crowdfunding.service.CrowdfundingService;
import crowdfunding.support.ImageFiles;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.sql.SQLException;

/**
 * 클라이언트 한 명을 전담하는 서버 스레드.
 *
 * <p>연결이 끊길 때까지 요청 패킷을 하나씩 읽고, 요청 종류에 따라 처리한 뒤 응답을 보낸다.</p>
 * <ul>
 *   <li>메뉴 요청(0x30~0x5a): 텍스트 기반 응답. 역할별 Actions 클래스로 넘긴다.</li>
 *   <li>이미지 업로드(0x20)·다운로드(0x21): 여러 패킷에 걸친 이미지 전송</li>
 *   <li>기본 프로토콜(로그인·로그아웃·프로젝트 목록·리워드 목록·펀딩): 바이너리 응답</li>
 * </ul>
 *
 * <p>로그인 상태(member)는 이 객체에 저장된다. 즉 "연결 하나 = 세션 하나"이며,
 * 후원자 번호처럼 권한과 관계된 값은 클라이언트가 보낸 값이 아니라 이 로그인 정보에서 꺼내 쓴다.
 * 그래서 다른 사람 행세를 하는 요청을 막을 수 있다.</p>
 *
 * <p>요청 처리 중 오류가 나도 연결을 끊지 않고 실패 결과를 보낸 뒤 다음 요청을 기다린다.</p>
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final CrowdfundingService service;
    /** 이 연결에서 로그인한 회원. 로그인 전이거나 로그아웃하면 null */
    private MemberDTO member;

    /**
     * @param socket  접속한 클라이언트와 연결된 소켓
     * @param service 모든 클라이언트 스레드가 공유하는 서비스 객체
     */
    public ClientHandler(Socket socket, CrowdfundingService service) {
        this.socket = socket;
        this.service = service;
    }

    @Override
    /** 연결이 끊기거나(read가 null 반환) 통신 오류가 날 때까지 요청을 반복 처리한다. */
    public void run() {
        try (Socket connection = socket;
             DataInputStream input = new DataInputStream(new BufferedInputStream(connection.getInputStream()));
             DataOutputStream output = new DataOutputStream(new BufferedOutputStream(connection.getOutputStream()))) {
            Packet request;
            while ((request = Protocol.read(input)) != null) {
                try {
                    reply(request, input, output);
                // 업무 규칙 위반: 예외 코드에 맞는 결과 코드로 바꿔서 보낸다.
                } catch (BusinessException e) {
                    Protocol.write(output, result(errorCode(e)));
                // 금액 계산 중 long 범위를 넘은 경우(Math.multiplyExact 등) → 잘못된 요청
                } catch (ArithmeticException e) {
                    Protocol.write(output, result(Protocol.BAD_REQUEST));
                } catch (SQLException | RuntimeException e) {
                    // 예상하지 못한 오류(DB 오류 등): 서버 로그에 남기고 클라이언트에는 서버 오류만 알린다.
                    System.out.println("요청 처리 오류: " + e.getMessage());
                    Protocol.write(output, result(Protocol.SERVER_ERROR));
                }
            }
        } catch (IOException e) {
            System.out.println("클라이언트 연결 종료: " + e.getMessage());
        }
    }

    /**
     * 요청 코드 범위를 보고 처리 방식을 고른다.
     * 메뉴 요청은 텍스트, 이미지 요청은 분할 전송, 나머지는 기본 프로토콜로 처리한다.
     */
    private void reply(Packet request, DataInputStream input, DataOutputStream output)
            throws IOException, SQLException {
        if (request.getType() == Protocol.REQUEST && request.getCode() >= MakerActions.CREATE_PROJECT
                && request.getCode() <= SupportActions.REVIEW) {
            menuRequest(request, output);
        } else if (request.getType() == Protocol.REQUEST && request.getCode() == Protocol.UPLOAD_IMAGE) {
            receiveImage(request, input, output);
        } else if (request.getType() == Protocol.REQUEST && request.getCode() == Protocol.DOWNLOAD_IMAGE) {
            sendImage(request, output);
        } else {
            Packet response;
            try {
                response = handle(request);
            } catch (IOException e) {
                System.out.println("응답 생성 오류: " + e.getMessage());
                response = result(Protocol.SERVER_ERROR);
            }
            Protocol.write(output, response);
        }
    }

    /**
     * 메뉴 요청을 처리한다: 본문을 입력값 배열로 분리 → 권한 확인 후 처리 → 결과 텍스트 전송.
     * 실패하면 RESULT/ERROR 패킷에 사유 문장을 담아 보낸다.
     */
    private void menuRequest(Packet request, DataOutputStream output) throws IOException {
        String[] fields;
        try {
            fields = FinalWire.decode(request.getData());
        } catch (IOException e) {
            FinalWire.sendError(output, "요청의 길이와 문자열 형식을 확인해주세요.");
            return;
        }
        String response;
        try {
            response = handleMenu(request.getCode(), fields);
        // 업무 규칙 위반이나 입력 형식 오류는 사용자가 고칠 수 있도록 사유를 그대로 보여준다.
        } catch (BusinessException | IllegalArgumentException e) {
            FinalWire.sendError(output, e.getMessage());
            return;
        } catch (SQLException | RuntimeException e) {
            System.out.println("메뉴 처리 오류: " + e.getMessage());
            FinalWire.sendError(output, "처리하지 못했습니다. 잠시 후 다시 시도해주세요.");
            return;
        }
        FinalWire.sendText(output, request.getCode(), response);
    }

    /**
     * 로그인 상태와 역할을 확인한 뒤 알맞은 Actions 클래스로 메뉴 요청을 넘긴다.
     *
     * <ul>
     *   <li>회원가입: 로그아웃 상태에서만 가능</li>
     *   <li>공개 목록·상세·카테고리(0x51~0x53): 로그인한 모든 역할</li>
     *   <li>메이커 메뉴(0x30~0x39): MAKER만</li>
     *   <li>관리자 메뉴(0x40~0x45): ADMIN만</li>
     *   <li>서포터 메뉴(0x54~0x5a): SUPPORTER만</li>
     * </ul>
     * 클라이언트 메뉴에 보이지 않는 요청을 직접 보내더라도 여기서 역할이 맞지 않으면 거절된다.
     */
    private String handleMenu(int code, String[] fields) throws SQLException {
        if (code == SupportActions.SIGNUP) {
            if (member != null) throw new BusinessException("회원가입은 로그아웃한 뒤 이용해주세요.");
            return SupportActions.handle(code, 0, fields, service);
        }
        if (member == null) throw new BusinessException("먼저 로그인해주세요.");
        long user = member.getMemberId();
        if (code >= SupportActions.PUBLIC_PROJECTS && code <= SupportActions.CATEGORIES) {
            return SupportActions.handle(code, user, fields, service);
        }
        if (code >= MakerActions.CREATE_PROJECT && code <= MakerActions.PROJECT_FORM && "MAKER".equals(member.getRole())) {
            return MakerActions.handle(code, user, fields, service);
        }
        if (code >= AdminActions.PENDING && code <= AdminActions.REGISTRATIONS && "ADMIN".equals(member.getRole())) {
            return AdminActions.handle(code, user, fields, service);
        }
        if (code >= SupportActions.ACCOUNT && code <= SupportActions.REVIEW && "SUPPORTER".equals(member.getRole())) {
            return SupportActions.handle(code, user, fields, service);
        }
        throw new BusinessException("이 계정에서 이용할 수 없는 메뉴입니다.");
    }

    /**
     * 이미지 업로드를 처리한다 (메이커 전용).
     *
     * <ol>
     *   <li>메타데이터를 읽고, 본인 리워드이며 수정 가능한 상태인지 먼저 확인한다.</li>
     *   <li>"받을 준비됨" 응답(본문이 빈 UPLOAD_IMAGE)을 보낸다.</li>
     *   <li>조각들을 받아 이미지를 합친다.</li>
     *   <li>이미지를 검증하고 DB에 저장한 뒤 SUCCESS를 보낸다.</li>
     * </ol>
     * 권한 확인을 이미지 수신 전에 해서, 권한이 없는 사용자가 큰 파일을 보내는 낭비를 막는다.
     */
    private void receiveImage(Packet request, DataInputStream input, DataOutputStream output)
            throws IOException, SQLException {
        if (member == null || !"MAKER".equals(member.getRole())) {
            Protocol.write(output, result(Protocol.IMAGE_DENIED));
            return;
        }
        ImageTransfer.Metadata info;
        try {
            info = ImageTransfer.readMetadata(request.getData());
        } catch (IOException e) {
            Protocol.write(output, result(Protocol.INVALID_IMAGE));
            return;
        }
        long makerId = member.getMemberId();
        service.checkRewardImageUpload(makerId, info.rewardId);
        Protocol.write(output, new Packet(Protocol.RESPONSE, Protocol.UPLOAD_IMAGE, new byte[0]));

        byte[] image;
        // 이미지를 받는 동안만 읽기 제한 시간을 두고, 끝나면 원래 값으로 되돌린다.
        int previousTimeout = socket.getSoTimeout();
        socket.setSoTimeout(ImageTransfer.READ_TIMEOUT_MS);
        try {
            image = ImageTransfer.receive(input, Protocol.REQUEST, info.size);
        } catch (IOException e) {
            Protocol.write(output, result(Protocol.INVALID_IMAGE));
            // 남은 조각을 다음 요청으로 읽지 않도록 이 연결을 닫는다.
            throw e;
        } finally {
            socket.setSoTimeout(previousTimeout);
        }
        service.saveRewardImage(makerId, info.rewardId,
                new RewardImageDTO(info.rewardId, info.fileName, info.mimeType, image));
        Protocol.write(output, result(Protocol.SUCCESS));
    }

    /**
     * 이미지 다운로드를 처리한다 (로그인한 모든 역할).
     * 조회 권한은 서비스에서 확인한다(공개된 프로젝트이거나 본인 프로젝트 등).
     * 메타데이터 응답을 먼저 보내고 이어서 이미지 조각들을 보낸다.
     */
    private void sendImage(Packet request, DataOutputStream output) throws IOException, SQLException {
        // 1. 로그인한 회원만 다운로드할 수 있다.
        if (member == null) {
            Protocol.write(output, result(Protocol.IMAGE_DENIED));
            return;
        }
        // 2. 요청 본문에서 리워드 번호(8바이트)를 읽고 형식을 검사한다.
        long rewardId;
        try {
            rewardId = Protocol.readId(request.getData());
        } catch (IOException e) {
            Protocol.write(output, result(Protocol.BAD_REQUEST));
            return;
        }
        if (rewardId <= 0) {
            Protocol.write(output, result(Protocol.BAD_REQUEST));
            return;
        }
        // 3. 볼 수 있는 프로젝트의 리워드인지 확인하고 이미지를 꺼낸다.
        //    권한이 없거나 이미지가 없으면 BusinessException → run()에서 IMAGE_DENIED/NO_IMAGE로 응답
        RewardImageDTO image = service.getRewardImage(member.getMemberId(), rewardId);
        byte[] metadata;
        try {
            metadata = ImageTransfer.metadata(rewardId, image.getName(), image.getType(), image.getData().length);
            // DB에 저장된 데이터가 손상되지 않았는지 보내기 전에 한 번 더 확인한다.
            ImageFiles.validateContents(image.getType(), image.getData());
        } catch (IOException e) {
            Protocol.write(output, result(Protocol.INVALID_IMAGE));
            return;
        }
        // 4. 메타데이터 응답을 먼저 보내고, 이어서 이미지 조각들과 IMAGE_END를 보낸다.
        Protocol.write(output, new Packet(Protocol.RESPONSE, Protocol.DOWNLOAD_IMAGE, metadata));
        ImageTransfer.send(output, Protocol.RESPONSE, image.getData());
    }

    /**
     * 기본 프로토콜 요청(로그인, 로그아웃, 프로젝트 목록, 리워드 목록, 펀딩)을 처리한다.
     * 로그인·로그아웃을 제외한 요청은 서포터로 로그인한 경우에만 처리한다.
     *
     * @return 클라이언트에 보낼 응답 패킷
     */
    private Packet handle(Packet request) throws IOException, SQLException {
        if (request.getType() != Protocol.REQUEST) {
            return result(Protocol.BAD_REQUEST);
        }

        if (request.getCode() == Protocol.LOGIN) {
            // 다시 로그인을 시도하면 이전 로그인 정보는 사용하지 않는다.
            member = null;
            String[] credentials;
            try {
                credentials = Protocol.readLoginData(request.getData());
            } catch (IOException e) {
                return result(Protocol.BAD_REQUEST);
            }
            // 로그인 실패 시 서비스가 BusinessException(LOGIN_FAILED)을 던지고, run()에서 결과 코드로 바뀐다.
            member = service.login(credentials[0], credentials[1]);
            return new Packet(Protocol.RESPONSE, Protocol.LOGIN, Protocol.memberData(member));
        }

        if (request.getCode() == Protocol.LOGOUT) {
            try {
                Protocol.expectEmpty(request.getData());
            } catch (IOException e) {
                return result(Protocol.BAD_REQUEST);
            }
            member = null;
            return new Packet(Protocol.RESPONSE, Protocol.LOGOUT, new byte[0]);
        }

        if (member == null || !"SUPPORTER".equals(member.getRole())) {
            return result(Protocol.BAD_REQUEST);
        }

        switch (request.getCode()) {
            case Protocol.PROJECTS:
                try {
                    Protocol.expectEmpty(request.getData());
                } catch (IOException e) {
                    return result(Protocol.BAD_REQUEST);
                }
                return new Packet(Protocol.RESPONSE, Protocol.PROJECTS,
                        Protocol.projectListData(service.searchProjects(new ProjectFilter())));

            case Protocol.REWARDS:
                long projectId;
                try {
                    projectId = Protocol.readProjectId(request.getData());
                } catch (IOException e) {
                    return result(Protocol.BAD_REQUEST);
                }
                return new Packet(Protocol.RESPONSE, Protocol.REWARDS,
                        Protocol.rewardListData(service.listRewardsForFunding(member.getMemberId(), projectId)));

            case Protocol.FUND:
                long[] selection;
                try {
                    selection = Protocol.readFundingData(request.getData());
                } catch (IOException e) {
                    return result(Protocol.BAD_REQUEST);
                }
                // 후원자 ID는 클라이언트의 입력이 아니라 이 연결의 로그인 정보에서 가져온다.
                service.applyReward(member.getMemberId(), selection[0], selection[1], (int) selection[2]);
                return result(Protocol.SUCCESS);

            default:
                return result(Protocol.BAD_REQUEST);
        }
    }

    /** 본문 없이 결과 코드만 담은 RESULT 패킷을 만든다. */
    private Packet result(int code) {
        return new Packet(Protocol.RESULT, code, new byte[0]);
    }

    /**
     * 서비스 계층의 예외 코드(문자열)를 프로토콜 결과 코드(숫자)로 바꾼다.
     * 여러 원인을 클라이언트 입장에서 같은 의미인 코드 하나로 묶기도 한다
     * (예: 승인 전·시작 전·마감·없는 프로젝트 → 모두 CLOSED "현재 후원할 수 없음").
     */
    private int errorCode(BusinessException e) {
        switch (e.getCode()) {
            case "LOGIN_FAILED":
                return Protocol.LOGIN_FAILED;
            case "DUPLICATE_FUNDING":
                return Protocol.DUPLICATE;
            case "OUT_OF_STOCK":
                return Protocol.STOCK;
            case "PROJECT_NOT_APPROVED":
            case "PROJECT_NOT_STARTED":
            case "PROJECT_CLOSED":
            case "PROJECT_NOT_FOUND":
                return Protocol.CLOSED;
            case "INVALID_REWARD":
            case "REWARD_NOT_FOUND":
                return Protocol.INVALID_REWARD;
            case "IMAGE_FORBIDDEN":
            case "PROJECT_NOT_VISIBLE":
                return Protocol.IMAGE_DENIED;
            case "NO_IMAGE":
                return Protocol.NO_IMAGE;
            case "INVALID_IMAGE":
                return Protocol.INVALID_IMAGE;
            default:
                return Protocol.BAD_REQUEST;
        }
    }
}
