/**
 * [10-3 패킷 직렬화] 로그인 패킷의 메시지 클래스, 패킷 바이트 배열 → Message 객체 (역직렬화)
 * 해설 · 실행 결과 → README.md  (Packet.java 와 함께 컴파일)
 */
public class Message {
    private byte type;          // 4비트 (비트 자료형이 없어 byte)
    private byte code;          // 4비트
    private int seqNo;          // 4바이트
    private byte idLength;      // 1바이트
    private byte pwdLength;     // 1바이트
    private short bodyLength;   // 2바이트
    private String id;
    private String pwd;

    public Message() {
        this.type = 0;
        this.code = 0;
        this.seqNo = 0;
        this.idLength = 0;
        this.pwdLength = 0;
        this.bodyLength = 0;
        this.id = null;
        this.pwd = null;
    }

    public byte getType() {
        return type;
    }

    public void setType(byte type) {
        this.type = type;
    }

    public byte getCode() {
        return code;
    }

    public void setCode(byte code) {
        this.code = code;
    }

    public int getSeqNo() {
        return seqNo;
    }

    public void setSeqNo(int seqNo) {
        this.seqNo = seqNo;
    }

    public byte getIDLength() {
        return idLength;
    }

    public void setIDLength(byte idLength) {
        this.idLength = idLength;
    }

    public byte getPWDLength() {
        return pwdLength;
    }

    public void setPWDLength(byte pwdLength) {
        this.pwdLength = pwdLength;
    }

    public short getBodyLength() {
        return bodyLength;
    }

    public void setBodyLength(short bodyLength) {
        this.bodyLength = bodyLength;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String pwd) {
        this.pwd = pwd;
    }

    // 보낼 Message 객체 만들기 (길이 필드는 ID · PWD 에서 계산)
    public static Message makeMessage(byte type, byte code, int seqNo, String id, String pwd) {
        Message msg = new Message();

        msg.setType(type);
        msg.setCode(code);
        msg.setSeqNo(seqNo);

        if (id == null && pwd == null) {   // without ID and PWD
            msg.setIDLength((byte) 0);
            msg.setPWDLength((byte) 0);
            msg.setBodyLength((short) 0);
        } else {                           // with ID and PWD
            byte idLenByte = (byte) id.getBytes().length;
            byte pwdLenByte = (byte) pwd.getBytes().length;
            int bodyLen = id.getBytes().length + pwd.getBytes().length;

            msg.setIDLength(idLenByte);
            msg.setPWDLength(pwdLenByte);
            msg.setBodyLength((short) bodyLen);

            msg.setId(id);
            msg.setPwd(pwd);
        }
        return msg;
    }

    // 헤더 바이트 배열(9바이트) → Type, Code, SEQ, ID Length, PWD Length, Body Length
    public static void makeMessageHeader(Message msg, byte[] header) {
        int index = 0;   // index of Header byte array

        // Extract Type and Code information
        byte typeCodeByte = header[index];
        byte[] typeCode = Packet.byteToBits(typeCodeByte);
        index = index + 1;

        msg.setType(typeCode[0]);
        msg.setCode(typeCode[1]);

        // Extract SEQ information
        byte[] seqNoByte = new byte[Packet.LEN_SEQ];
        for (int i = 0; i < Packet.LEN_SEQ; i++) {
            seqNoByte[i] = header[index];
            index++;
        }

        int seqNo = Packet.bytesToInt(seqNoByte);
        msg.setSeqNo(seqNo);

        // Extract ID Length information
        byte idLenByte = header[index];
        index = index + 1;
        msg.setIDLength(idLenByte);

        // Extract PWD Length information
        byte pwdLenByte = header[index];
        index = index + 1;
        msg.setPWDLength(pwdLenByte);

        // Extract Body Length information
        byte[] bodyLenByte = new byte[Packet.LEN_BODY];
        for (int i = 0; i < Packet.LEN_BODY; i++) {
            bodyLenByte[i] = header[index];
            index++;
        }

        short bodyLen = Packet.bytesToShort(bodyLenByte);
        msg.setBodyLength(bodyLen);
    }

    // 바디 바이트 배열 → ID, PWD (헤더의 ID Length, PWD Length 로 경계를 나눈다)
    public static void makeMessageBody(Message msg, byte[] body) {
        int index = 0;   // index of Body byte array

        // Extract ID information from body
        byte[] idByte = new byte[msg.getIDLength()];
        for (int i = 0; i < msg.getIDLength(); i++) {
            idByte[i] = body[index];
            index++;
        }

        String id = new String(idByte);
        msg.setId(id);

        // Extract PWD information from body
        byte[] pwdByte = new byte[msg.getPWDLength()];
        for (int i = 0; i < msg.getPWDLength(); i++) {
            pwdByte[i] = body[index];
            index++;
        }

        String pwd = new String(pwdByte);
        msg.setPwd(pwd);
    }

    // Print Message Information
    public static void printMessage(Message msg) {
        System.out.println(">> New Packet Received");
        System.out.println("   Type    : " + msg.getType());
        System.out.println("   Code    : " + msg.getCode());
        System.out.println("   Seq     : " + msg.getSeqNo());
        System.out.println("   ID Len  : " + msg.getIDLength());
        System.out.println("   PWD Len : " + msg.getPWDLength());
        System.out.println("   Body Len: " + msg.getBodyLength());
        System.out.println("   ID      : " + msg.getId());
        System.out.println("   PWD     : " + msg.getPwd());
        System.out.println();
    }
}
