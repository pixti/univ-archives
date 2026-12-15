package crowdfunding.network;

import crowdfunding.support.ImageFiles;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * 이미지 파일을 여러 패킷으로 나누어 주고받는 클래스 (업로드·다운로드 공용).
 *
 * <p>패킷 본문은 최대 65,535바이트라서 이미지(최대 5MB)를 한 번에 보낼 수 없다.
 * 그래서 다음 순서로 나누어 전송한다.</p>
 * <ol>
 *   <li>메타데이터 패킷: 리워드 번호, 파일 이름, MIME 타입, 전체 크기</li>
 *   <li>IMAGE_CHUNK 패킷 N개: [순번 4바이트][이미지 조각 최대 32KB]</li>
 *   <li>IMAGE_END 패킷: 본문 없음, 전송 끝 표시</li>
 * </ol>
 * 수신 측은 미리 받은 전체 크기만큼 배열을 만들어 두고,
 * 각 조각의 순번과 길이가 예상과 맞는지 검사하면서 차례로 채운다.
 */
public class ImageTransfer {
    /** 조각 하나의 최대 크기 (32KB). 순번 4바이트를 더해도 패킷 최대 크기보다 작다. */
    public static final int CHUNK_SIZE = 32 * 1024;
    /** 이미지 수신 중 상대가 응답하지 않을 때 기다리는 최대 시간 (30초) */
    public static final int READ_TIMEOUT_MS = 30_000;

    /** 이미지 본문보다 먼저 보내는 정보. 생성할 때 값이 올바른지 바로 검사한다. */
    public static class Metadata {
        public final long rewardId;
        public final String fileName;
        public final String mimeType;
        public final int size;

        /** 리워드 번호와 파일 이름·형식·크기를 검사한 뒤 객체를 만든다. 잘못된 값이면 IOException. */
        private Metadata(long rewardId, String fileName, String mimeType, int size) throws IOException {
            if (rewardId <= 0) {
                throw new IOException("리워드 번호를 확인해주세요.");
            }
            ImageFiles.validateMetadata(fileName, mimeType, size);
            this.rewardId = rewardId;
            this.fileName = fileName;
            this.mimeType = mimeType;
            this.size = size;
        }
    }

    /**
     * 메타데이터를 패킷 본문으로 만든다.
     * 형식: [리워드 번호 8바이트][파일 이름 문자열][MIME 타입 문자열][전체 크기 4바이트]
     */
    public static byte[] metadata(long rewardId, String fileName, String mimeType, int size) throws IOException {
        Metadata info = new Metadata(rewardId, fileName, mimeType, size);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream output = new DataOutputStream(bytes);
        output.writeLong(info.rewardId);
        Protocol.writeString(output, info.fileName);
        Protocol.writeString(output, info.mimeType);
        output.writeInt(info.size);
        return bytes.toByteArray();
    }

    /**
     * 패킷 본문에서 메타데이터를 읽는다. {@link #metadata}의 역과정이며,
     * 정해진 항목 뒤에 남는 바이트가 있으면 잘못된 패킷으로 본다.
     */
    public static Metadata readMetadata(byte[] data) throws IOException {
        DataInputStream input = new DataInputStream(new ByteArrayInputStream(data));
        Metadata info = new Metadata(input.readLong(), Protocol.readString(input),
                Protocol.readString(input), input.readInt());
        Protocol.expectEnd(input);
        return info;
    }

    /**
     * 이미지를 32KB 조각으로 나누어 보내고 마지막에 IMAGE_END를 보낸다.
     * 한 연결에서 이미지 한 장을 끝까지 보낸 뒤에야 다음 요청을 처리한다.
     *
     * @param type 업로드는 REQUEST, 다운로드는 RESPONSE
     */
    public static void send(DataOutputStream output, int type, byte[] image) throws IOException {
        checkSize(image.length);
        int sequence = 0;
        for (int offset = 0; offset < image.length; offset += CHUNK_SIZE) {
            int count = Math.min(CHUNK_SIZE, image.length - offset);
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(4 + count);
            DataOutputStream chunk = new DataOutputStream(bytes);
            // 수신 측이 조각 순서를 확인할 수 있도록 0부터 증가하는 순번을 앞에 붙인다.
            chunk.writeInt(sequence++);
            chunk.write(image, offset, count);
            Protocol.write(output, new Packet(type, Protocol.IMAGE_CHUNK, bytes.toByteArray()));
        }
        Protocol.write(output, new Packet(type, Protocol.IMAGE_END, new byte[0]));
    }

    /**
     * 조각들을 받아 원래 이미지 바이트로 합친다. {@link #send}의 역과정이다.
     *
     * @param size 메타데이터로 미리 받은 전체 크기
     * @throws IOException 조각 길이·순서가 맞지 않거나 연결이 끊긴 경우
     */
    public static byte[] receive(DataInputStream input, int type, int size) throws IOException {
        checkSize(size);
        byte[] image = new byte[size];
        int sequence = 0;
        for (int offset = 0; offset < size; offset += CHUNK_SIZE) {
            int count = Math.min(CHUNK_SIZE, size - offset);
            Packet packet = readFrame(input, type, Protocol.IMAGE_CHUNK);
            // 조각 길이 = 순번(4바이트) + 이번에 받아야 할 이미지 바이트 수
            if (packet.getData().length != 4 + count) {
                throw new IOException("이미지 조각 길이가 맞지 않습니다.");
            }
            DataInputStream chunk = new DataInputStream(new ByteArrayInputStream(packet.getData()));
            if (chunk.readInt() != sequence++) {
                throw new IOException("이미지 조각 순서가 맞지 않습니다.");
            }
            chunk.readFully(image, offset, count);
        }
        // 모든 조각을 받은 뒤에는 반드시 본문이 빈 IMAGE_END가 와야 한다.
        Packet end = readFrame(input, type, Protocol.IMAGE_END);
        Protocol.expectEmpty(end.getData());
        return image;
    }

    /** 패킷 하나를 읽고, 기대한 TYPE과 CODE가 아니면 전송 오류로 처리한다. */
    private static Packet readFrame(DataInputStream input, int type, int code) throws IOException {
        Packet packet = Protocol.read(input);
        if (packet == null || packet.getType() != type || packet.getCode() != code) {
            throw new IOException("이미지 전송이 끝나기 전에 잘못된 메시지를 받았거나 연결이 끊겼습니다.");
        }
        return packet;
    }

    /** 이미지 크기가 허용 범위(1바이트 ~ 5MB)인지 확인한다. */
    private static void checkSize(int size) throws IOException {
        if (size <= 0 || size > ImageFiles.MAX_BYTES) {
            throw new IOException("이미지 크기는 1바이트 이상 5MB 이하여야 합니다.");
        }
    }
}
