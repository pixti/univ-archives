package crowdfunding.dto;

/**
 * 리워드 대표 이미지 한 장의 정보와 실제 파일 바이트.
 *
 * <p>DB의 reward 테이블(image_name, image_type, image_data 열)에서 읽어 온 값을 담으며,
 * 서버가 클라이언트로 이미지를 전송할 때 사용한다.</p>
 */
public class RewardImageDTO {
    /** 이미지가 연결된 리워드 번호 */
    private final long rewardId;
    /** 원본 파일 이름 (예: tumbler_set.jpg) */
    private final String name;
    /** MIME 타입 (예: image/jpeg) */
    private final String type;
    /** 이미지 파일 전체 바이트 */
    private final byte[] data;

    public RewardImageDTO(long rewardId, String name, String type, byte[] data) {
        this.rewardId = rewardId;
        this.name = name;
        this.type = type;
        this.data = data;
    }

    public long getRewardId() { return rewardId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public byte[] getData() { return data; }
}
