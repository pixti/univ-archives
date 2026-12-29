/**
 * [10-3 패킷 직렬화] 로그인 패킷의 필드 길이 · 프로토콜 상수, 자료형 ↔ 바이트 배열 변환, Message → 패킷 바이트 배열 (직렬화)
 * 해설 · 실행 결과 → README.md  (Message.java 와 함께 컴파일)
 */
public class Packet {
    // Size (in bytes) of each field in packet format
    public static final int LEN_HEADER = 9;     // 1 + 4 + 1 + 1 + 2
    public static final int LEN_TYPECODE = 1;   // Type: upper 4 bits, Code: lower 4 bits
    public static final int LEN_SEQ = 4;
    public static final int LEN_ID = 1;
    public static final int LEN_PWD = 1;
    public static final int LEN_BODY = 2;

    // Protocol Type
    public static final byte REQUEST = 1;       // 로그인 정보 요청
    public static final byte RESPONSE = 2;      // 로그인 정보 응답
    public static final byte RESULT = 3;        // 로그인 결과

    // Protocol Code
    public static final byte NOT_USED = 0;
    public static final byte SUCCESS = 1;
    public static final byte FAIL_ID = 2;       // Wrong ID
    public static final byte FAIL_PWD = 3;      // Wrong PWD

    // int(4바이트) → byte[4]  (상위 바이트부터: 빅 엔디언)
    public static byte[] intToBytes(int data) {
        return new byte[] {
            (byte) ((data >> 24) & 0xff),
            (byte) ((data >> 16) & 0xff),
            (byte) ((data >> 8) & 0xff),
            (byte) ((data >> 0) & 0xff),
        };
    }

    // byte[4] → int
    public static int bytesToInt(byte[] data) {
        return (int) (
            (0xff & data[0]) << 24 |
            (0xff & data[1]) << 16 |
            (0xff & data[2]) << 8  |
            (0xff & data[3]) << 0
        );
    }

    // short(2바이트) → byte[2]
    public static byte[] shortToBytes(int data) {
        return new byte[] {
            (byte) ((data >> 8) & 0xff),
            (byte) ((data >> 0) & 0xff),
        };
    }

    // byte[2] → short
    public static short bytesToShort(byte[] data) {
        return (short) (
            (0xff & data[0]) << 8 |
            (0xff & data[1]) << 0
        );
    }

    // 4비트 두 개(Type, Code) → 1바이트
    public static byte bitsToByte(byte data1, byte data2) {
        return (byte) (
            (0x0f & data1) << 4 |   // Type: upper 4 bits
            (0x0f & data2) << 0     // Code: lower 4 bits
        );
    }

    // 1바이트 → 4비트 두 개(Type, Code)
    public static byte[] byteToBits(byte data) {
        return new byte[] {
            (byte) ((data >> 4) & 0x0f),
            (byte) ((data >> 0) & 0x0f),
        };
    }

    // Message 객체 → 패킷 바이트 배열 (패킷 직렬화)
    public static byte[] makePacket(Message msg) {
        byte type = msg.getType();
        byte code = msg.getCode();
        int seqNo = msg.getSeqNo();
        byte idLenByte = msg.getIDLength();
        byte pwdLenByte = msg.getPWDLength();
        short bodyLen = msg.getBodyLength();
        String id = msg.getId();
        String pwd = msg.getPwd();

        byte[] packet = new byte[LEN_HEADER + (int) bodyLen];
        int index = 0;   // index of packet byte array

        // Type + Code (1바이트)
        packet[index] = bitsToByte(type, code);
        index = index + LEN_TYPECODE;

        // SEQ (4바이트)
        byte[] seqNoByte = intToBytes(seqNo);
        System.arraycopy(seqNoByte, 0, packet, index, seqNoByte.length);
        index = index + seqNoByte.length;

        // ID Length, PWD Length (각 1바이트)
        packet[index] = idLenByte;
        index = index + LEN_ID;

        packet[index] = pwdLenByte;
        index = index + LEN_PWD;

        // Body Length (2바이트)
        byte[] bodyLenByte = shortToBytes(bodyLen);
        System.arraycopy(bodyLenByte, 0, packet, index, bodyLenByte.length);
        index = index + bodyLenByte.length;

        // Body: ID, PWD
        if (bodyLen > 0) {
            byte[] idByte = id.getBytes();
            byte[] pwdByte = pwd.getBytes();

            System.arraycopy(idByte, 0, packet, index, idByte.length);
            index = index + idByte.length;
            System.arraycopy(pwdByte, 0, packet, index, pwdByte.length);
        }

        // System.out.println("Packet(Hex): " + convertBytesToHex(packet));   // 💡 주석을 풀면 패킷 내용을 16진수로 볼 수 있다
        return packet;
    }

    // Convert Bytes to Hex to see Packet
    public static String convertBytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte temp : bytes) {
            sb.append(String.format("%02x", temp));
        }
        return sb.toString();
    }
}
