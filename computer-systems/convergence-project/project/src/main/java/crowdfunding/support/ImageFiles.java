package crowdfunding.support;

import crowdfunding.dto.RewardDTO;
import crowdfunding.dto.RewardImageDTO;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Map;

/**
 * 리워드 대표 이미지 파일을 다루는 유틸리티 클래스.
 *
 * <ul>
 *   <li>업로드 전: 로컬 파일을 읽어 DTO에 담는다({@link #read}, {@link #attach}).</li>
 *   <li>검증: 파일 이름, 확장자와 MIME 타입의 일치, 크기, 파일 첫 바이트(매직 넘버)를 확인한다.
 *       확장자만 바꾼 가짜 이미지 파일도 걸러낸다.</li>
 *   <li>다운로드 후: 받은 이미지를 로컬 폴더에 저장한다({@link #save}, {@link #saveToOtherDirectory}).</li>
 * </ul>
 * 같은 검증 코드를 클라이언트(전송 전)와 서버(저장 전)가 함께 사용한다.
 */
public final class ImageFiles {
    /** 이미지 1장의 최대 크기(5MB). 너무 크면 DB 전송 한도(max_allowed_packet)를 넘을 수 있다. */
    public static final int MAX_BYTES = 5 * 1024 * 1024;

    /** 허용하는 확장자와 그에 해당하는 MIME 타입 */
    private static final Map<String, String> TYPES = Map.of(
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "png", "image/png",
            "gif", "image/gif", "bmp", "image/bmp", "webp", "image/webp");

    /** 정적 메서드만 가진 유틸리티 클래스이므로 객체 생성을 막는다. */
    private ImageFiles() {
    }

    /** 이미지 파일을 읽어서 리워드에 대표 이미지로 설정한다. (등록 전에 호출) */
    public static void attach(RewardDTO reward, Path file) throws IOException {
        RewardImageDTO image = read(reward.getRewardId(), file);
        reward.setImageName(image.getName());
        reward.setImageType(image.getType());
        reward.setImageData(image.getData());
    }

    /**
     * 로컬 이미지 파일을 읽고 검증한다.
     *
     * @param rewardId 이미지를 연결할 리워드 번호
     * @param file     읽을 이미지 파일 경로
     * @return 파일 이름, MIME 타입, 바이트를 담은 DTO
     * @throws IOException 파일이 없거나, 크기·형식이 맞지 않는 경우
     */
    public static RewardImageDTO read(long rewardId, Path file) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IOException("이미지 파일을 선택해주세요.");
        }
        String name = file.getFileName().toString();
        String type = TYPES.get(extension(name));
        long size = Files.size(file);
        if (size > MAX_BYTES) {
            throw new IOException("이미지는 5MB 이하여야 합니다.");
        }
        validateMetadata(name, type, (int) size);
        try (InputStream input = Files.newInputStream(file)) {
            // 크기보다 1바이트 더 읽도록 요청해서, 확인한 뒤에 파일이 커졌는지도 알아낸다.
            // 실제로 읽은 길이가 처음 확인한 크기와 다르면 읽는 도중 파일이 바뀐 것이다.
            byte[] data = input.readNBytes((int) size + 1);
            if (data.length != size) {
                throw new IOException("읽는 중에 파일 크기가 바뀌었습니다. 다시 선택해주세요.");
            }
            validateContents(type, data);
            return new RewardImageDTO(rewardId, name, type, data);
        }
    }

    /**
     * 파일 이름·MIME 타입·크기를 검증한다.
     *
     * <ul>
     *   <li>크기: 1바이트 이상 5MB 이하</li>
     *   <li>이름: 255자 이하, 확장자가 있어야 하고, 경로 구분자(\\, /)나 Windows에서 금지된 문자가 없어야 함.
     *       경로 문자를 막아 다른 폴더에 파일이 저장되는 것을 방지한다.</li>
     *   <li>CON, NUL 같은 Windows 예약 장치 이름은 사용할 수 없음</li>
     *   <li>MIME 타입이 확장자에 해당하는 타입과 같아야 함</li>
     * </ul>
     */
    public static void validateMetadata(String name, String type, int length) throws IOException {
        if (length < 1 || length > MAX_BYTES) {
            throw new IOException("이미지 크기는 1바이트 이상 5MB 이하여야 합니다.");
        }
        if (name == null || name.length() > 255 || name.lastIndexOf('.') < 1
                || !name.matches("[^\\\\/:*?\"<>|\\p{Cntrl}]+")
                || name.matches("(?i)(con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³]) *\\..*")) {
            throw new IOException("경로를 제외한 이미지 파일명을 확인해주세요.");
        }
        if (type == null || !type.equals(TYPES.get(extension(name)))) {
            throw new IOException("파일 확장자와 형식을 확인해주세요. jpg, jpeg, png, gif, bmp, webp를 사용할 수 있습니다.");
        }
    }

    /**
     * 파일의 첫 바이트(매직 넘버)로 실제 이미지 형식이 맞는지 확인한다.
     * 예: JPEG은 FF D8 FF, PNG는 89 'PNG' 0D 0A 1A 0A로 시작한다.
     * WebP는 'RIFF' 헤더 뒤 8번째 바이트부터 'WEBP' 표시가 있다.
     */
    public static void validateContents(String type, byte[] data) throws IOException {
        boolean matches = switch (type) {
            case "image/jpeg" -> startsWith(data, 0, 0xff, 0xd8, 0xff);
            case "image/png" -> startsWith(data, 0, 0x89, 'P', 'N', 'G', 13, 10, 26, 10);
            case "image/gif" -> startsWith(data, 0, 'G', 'I', 'F', '8', '7', 'a')
                    || startsWith(data, 0, 'G', 'I', 'F', '8', '9', 'a');
            case "image/bmp" -> startsWith(data, 0, 'B', 'M');
            case "image/webp" -> startsWith(data, 0, 'R', 'I', 'F', 'F')
                    && startsWith(data, 8, 'W', 'E', 'B', 'P');
            default -> false;
        };
        if (!matches) {
            throw new IOException("파일 내용이 지정한 이미지 형식과 다릅니다.");
        }
    }

    /** data의 offset 위치부터 주어진 바이트들이 순서대로 있는지 확인한다. */
    private static boolean startsWith(byte[] data, int offset, int... bytes) {
        if (data.length < offset + bytes.length) {
            return false;
        }
        for (int i = 0; i < bytes.length; i++) {
            // byte는 부호가 있으므로 & 0xff로 0~255 값으로 바꿔서 비교한다.
            if ((data[offset + i] & 0xff) != bytes[i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * 받은 이미지를 directory에 저장하고 저장된 경로를 돌려준다.
     * 같은 이름의 파일이 있으면 덮어쓰지 않고 "이름(1).jpg", "이름(2).jpg"처럼 번호를 붙인다.
     */
    public static Path save(RewardImageDTO image, Path directory) throws IOException {
        String name = image.getName();
        validateMetadata(name, image.getType(), image.getData().length);
        validateContents(image.getType(), image.getData());
        Files.createDirectories(directory);
        int dot = name.lastIndexOf('.');
        Path target = directory.resolve(name);
        int index = 1;
        while (true) {
            OutputStream output;
            try {
                // CREATE_NEW: 파일이 이미 있으면 예외가 난다. 존재 확인과 생성을 한 번에 하므로
                // 확인한 뒤 다른 프로그램이 같은 이름의 파일을 만드는 경우에도 덮어쓰지 않는다.
                output = Files.newOutputStream(target, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            } catch (FileAlreadyExistsException e) {
                String suffix = "(" + index++ + ")" + name.substring(dot);
                // 번호를 붙여도 파일 이름이 255자를 넘지 않도록 앞부분을 자른다.
                String base = name.substring(0, Math.min(dot, 255 - suffix.length()));
                target = directory.resolve(base + suffix);
                continue;
            }
            try (output) {
                output.write(image.getData());
            } catch (IOException e) {
                // 쓰는 도중 실패하면 불완전한 파일이 남지 않도록 지운다.
                Files.deleteIfExists(target);
                throw e;
            }
            return target;
        }
    }

    /**
     * 원본 이미지가 있는 폴더와 다른 폴더에만 저장한다 (요구사항: "다른 폴더로 다운로드").
     * toRealPath()로 실제 경로를 구해 비교하므로, 상대 경로나 바로가기로 같은 폴더를 지정해도 막는다.
     *
     * @param originalFile      업로드했던 원본 이미지 파일
     * @param downloadDirectory 저장할 폴더
     * @throws IOException 원본과 같은 폴더를 고른 경우
     */
    public static Path saveToOtherDirectory(RewardImageDTO image, Path originalFile,
                                            Path downloadDirectory) throws IOException {
        Path original = originalFile.toRealPath();
        if (!Files.isRegularFile(original)) {
            throw new IOException("원본 이미지 파일을 확인해주세요.");
        }
        Files.createDirectories(downloadDirectory);
        Path directory = downloadDirectory.toRealPath();
        if (Files.isSameFile(original.getParent(), directory)) {
            throw new IOException("원본 이미지와 다른 폴더를 선택해주세요.");
        }
        return save(image, directory);
    }

    /** 파일 이름에서 확장자를 소문자로 꺼낸다. 확장자가 없으면 빈 문자열. */
    private static String extension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
