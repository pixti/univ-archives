package crowdfunding.dto;

/**
 * 후원(funding) 한 건의 핵심 정보.
 *
 * <p>후원 취소나 리뷰 작성처럼 기존 후원을 찾아 처리할 때 사용한다.</p>
 */
public class FundingDTO {
    private final long fundingId;
    /** 신청한 리워드 번호 (취소 시 이 리워드의 재고를 되돌린다) */
    private final long rewardId;
    /** 신청 수량 */
    private final int quantity;
    /** 후원 상태 (ACTIVE 또는 CANCELLED) */
    private final String status;

    public FundingDTO(long fundingId, long rewardId, int quantity, String status) {
        this.fundingId = fundingId;
        this.rewardId = rewardId;
        this.quantity = quantity;
        this.status = status;
    }

    public long getFundingId() {
        return fundingId;
    }

    public long getRewardId() {
        return rewardId;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getStatus() {
        return status;
    }
}
