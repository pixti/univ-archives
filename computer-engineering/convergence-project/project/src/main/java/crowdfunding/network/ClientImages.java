package crowdfunding.network;

import crowdfunding.dto.RewardImageDTO;
import crowdfunding.support.ImageFiles;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * 클라이언트 측 이미지 업로드·다운로드 처리.
 *
 * <p>업로드 순서 (메이커)</p>
 * <ol>
 *   <li>로컬 이미지 파일을 읽고 검증한다.</li>
 *   <li>UPLOAD_IMAGE 요청에 메타데이터(리워드 번호, 파일 이름, 형식, 크기)를 담아 보낸다.</li>
 *   <li>서버가 "받을 준비됨"(본문이 빈 UPLOAD_IMAGE 응답)을 보내면 이미지를 조각으로 나누어 전송한다.</li>
 *   <li>서버의 최종 결과(RESULT)를 출력한다.</li>
 * </ol>
 * <p>다운로드 순서 (모든 역할)</p>
 * <ol>
 *   <li>DOWNLOAD_IMAGE 요청에 리워드 번호를 담아 보낸다.</li>
 *   <li>메타데이터 응답을 받은 뒤, 이어지는 조각들을 받아 하나로 합친다.</li>
 *   <li>원본 이미지가 있던 폴더와 다른 폴더를 입력받아 저장한다.</li>
 * </ol>
 */
class ClientImages {
    private final Scanner keyboard;
    private final DataInputStream input;
    private final DataOutputStream output;
    /**
     * 이 클라이언트에서 업로드한 리워드별 원본 이미지 폴더.
     * 다운로드할 때 원본과 같은 폴더에 저장하지 못하게 막는 데 사용한다.
     */
    private final Map<Long, Path> originalDirectories = new HashMap<>();

    ClientImages(Scanner keyboard, DataInputStream input, DataOutputStream output) {
        this.keyboard = keyboard;
        this.input = input;
        this.output = output;
    }

    /** 리워드 대표 이미지를 서버로 업로드한다 (메이커 메뉴 1번). */
    void upload() throws IOException {
        long rewardId = readRewardId();
        if (rewardId == 0) {
            return;
        }
        Path original;
        RewardImageDTO image;
        byte[] metadata;
        try {
            Path file = readPath("원본 이미지 경로 (0: 돌아가기): ");
            if (file == null) {
                return;
            }
            // 실제 절대 경로로 바꿔 두어야 나중에 폴더를 정확히 비교할 수 있다.
            original = file.toRealPath();
            image = ImageFiles.read(rewardId, original);
            metadata = ImageTransfer.metadata(rewardId, image.getName(), image.getType(), image.getData().length);
        } catch (IOException e) {
            System.out.println("이미지를 읽을 수 없습니다. " + e.getMessage());
            return;
        }

        // 1단계: 메타데이터를 보내고 서버가 받을 준비가 되었는지 확인한다.
        // 권한이 없거나 리워드가 없으면 서버는 준비 응답 대신 실패 결과(RESULT)를 보낸다.
        Packet ready = ClientMain.exchange(input, output, Protocol.UPLOAD_IMAGE, metadata);
        if (ready.getType() == Protocol.RESULT) {
            ClientMain.showResult(ready, null);
            return;
        }
        ClientMain.expect(ready, Protocol.UPLOAD_IMAGE);
        Protocol.expectEmpty(ready.getData());
        // 2단계: 이미지 본문을 32KB 조각으로 나누어 보낸다.
        ImageTransfer.send(output, Protocol.REQUEST, image.getData());
        // 3단계: 서버가 이미지를 검증하고 DB에 저장한 결과를 받는다.
        Packet result = ClientMain.readResponse(input);
        ClientMain.showResult(result, "이미지를 등록했습니다.");
        if (result.getCode() == Protocol.SUCCESS) {
            // 업로드에 성공하면 원본 폴더를 기억해 두었다가 다운로드할 때 비교한다.
            originalDirectories.put(rewardId, original.getParent());
        }
    }

    /** 리워드 대표 이미지를 서버에서 받아 원본과 다른 폴더에 저장한다. */
    void download() throws IOException {
        long rewardId = readRewardId();
        if (rewardId == 0) {
            return;
        }
        // 1단계: 다운로드 요청 → 메타데이터 응답 (이미지가 없으면 RESULT로 실패가 온다)
        Packet response = ClientMain.exchange(input, output, Protocol.DOWNLOAD_IMAGE, Protocol.idData(rewardId));
        if (response.getType() == Protocol.RESULT) {
            ClientMain.showResult(response, null);
            return;
        }
        ClientMain.expect(response, Protocol.DOWNLOAD_IMAGE);
        ImageTransfer.Metadata metadata = ImageTransfer.readMetadata(response.getData());
        if (metadata.rewardId != rewardId) {
            throw new IOException("요청한 리워드와 이미지의 번호가 다릅니다.");
        }
        // 2단계: 메타데이터의 크기만큼 조각들을 받아 합친 뒤, 실제 이미지 형식이 맞는지 확인한다.
        byte[] data = ImageTransfer.receive(input, Protocol.RESPONSE, metadata.size);
        ImageFiles.validateContents(metadata.mimeType, data);
        RewardImageDTO image = new RewardImageDTO(rewardId, metadata.fileName, metadata.mimeType, data);
        System.out.printf("받은 이미지: %s (%s, %d바이트)%n", image.getName(), image.getType(), data.length);
        while (true) {
            try {
                // 3단계: 저장할 폴더를 입력받는다. 저장할 수 없는 폴더면 다시 묻는다.
                Path directory = readPath("저장할 폴더 (원본과 다른 폴더, 0: 돌아가기): ");
                if (directory == null) {
                    return;
                }
                Path saved = saveDownload(image, directory);
                System.out.println("저장한 파일: " + saved);
                return;
            } catch (IOException e) {
                System.out.println("이미지를 저장할 수 없습니다. " + e.getMessage());
            }
        }
    }

    /**
     * 받은 이미지를 저장한다. 원본 이미지가 있는 폴더에는 저장하지 않는다.
     *
     * <ul>
     *   <li>이 클라이언트에서 업로드한 이미지이면: 기억해 둔 원본 폴더와 같으면 거부한다.</li>
     *   <li>그 밖의 경우(클라이언트를 다시 실행했거나 다른 사람이 올린 이미지): 선택한 폴더에
     *       이름과 내용이 똑같은 파일이 있으면 그 파일을 원본으로 보고 하위 "다운로드" 폴더에 저장한다.</li>
     * </ul>
     *
     * @return 실제로 저장된 파일 경로
     */
    private Path saveDownload(RewardImageDTO image, Path directory) throws IOException {
        Files.createDirectories(directory);
        Path target = directory.toRealPath();
        Path original = originalDirectories.get(image.getRewardId());
        if (target.equals(original)) {
            throw new IOException("원본 이미지를 올린 폴더입니다. 다른 폴더를 선택해주세요.");
        }
        Path sameName = target.resolve(image.getName());
        if (original == null && Files.isRegularFile(sameName) && Files.size(sameName) == image.getData().length) {
            // 클라이언트를 다시 실행한 뒤에도 같은 원본이 있는 폴더를 피한다.
            try (InputStream file = Files.newInputStream(sameName)) {
                if (Arrays.equals(image.getData(), file.readNBytes(image.getData().length + 1))) {
                    return ImageFiles.saveToOtherDirectory(image, sameName, target.resolve("다운로드"));
                }
            }
        }
        return ImageFiles.save(image, target);
    }

    /**
     * 리워드 번호를 입력받는다.
     *
     * @return 입력한 번호. 0(돌아가기)이나 잘못된 입력이면 0
     */
    private long readRewardId() {
        System.out.print("리워드 번호 (0: 돌아가기): ");
        long id;
        try {
            id = Long.parseLong(keyboard.nextLine().trim());
        } catch (NumberFormatException e) {
            id = -1;
        }
        if (id < 0) {
            System.out.println("리워드 번호를 확인해주세요.");
            return 0;
        }
        return id;
    }

    /**
     * 파일·폴더 경로를 입력받는다.
     * Windows 탐색기의 "경로로 복사"를 붙여 넣으면 앞뒤에 큰따옴표가 붙으므로 제거한다.
     *
     * @return 입력한 경로, 0을 입력하면 null(돌아가기)
     */
    private Path readPath(String prompt) throws IOException {
        System.out.print(prompt);
        String text = keyboard.nextLine().trim();
        if (text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
            text = text.substring(1, text.length() - 1);
        }
        if ("0".equals(text)) {
            return null;
        }
        if (text.isBlank()) {
            throw new IOException("파일이나 폴더 경로를 입력해주세요.");
        }
        try {
            return Path.of(text);
        } catch (InvalidPathException e) {
            throw new IOException("경로에 사용할 수 없는 문자가 있습니다.", e);
        }
    }
}
