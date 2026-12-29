package crowdfunding.dto;

import java.sql.Date;

/**
 * 리워드 정보 DTO.
 *
 * <p>등록·수정 요청에서는 입력값(이름, 제공 내용, 금액, 수량, 제공 예정일)을 담고,
 * 조회에서는 DB의 재고 정보와 대표 이미지 정보까지 담는다.</p>
 */
public class RewardDTO {
    // ----- 메이커가 입력하는 값 -----
    /** 리워드 이름 */
    private String name;
    /** 제공 내용 */
    private String description;
    /** 리워드 1개당 후원 금액(원) */
    private long amount;
    /** 등록·수정할 때 입력한 제공 수량 */
    private int quantity;
    /** 제공 예정일 */
    private Date deliveryDate;

    // ----- DB에서 조회되는 값 -----
    private long rewardId;
    private long projectId;
    /** 전체 제공 수량 */
    private int totalQuantity;
    /** 남은 수량 (후원하면 줄고, 후원을 취소하면 다시 늘어난다) */
    private int remainingQuantity;
    /** 대표 이미지가 등록되어 있는지 여부 */
    private boolean hasImage;
    /** 대표 이미지 파일 이름 */
    private String imageName;
    /** 대표 이미지 MIME 타입 */
    private String imageType;
    /** 대표 이미지 바이트 (리워드와 이미지를 함께 저장할 때만 채운다. 목록 조회에서는 null) */
    private byte[] imageData;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Date getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(Date deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public long getRewardId() {
        return rewardId;
    }

    public void setRewardId(long rewardId) {
        this.rewardId = rewardId;
    }

    public long getProjectId() {
        return projectId;
    }

    public void setProjectId(long projectId) {
        this.projectId = projectId;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getRemainingQuantity() {
        return remainingQuantity;
    }

    public void setRemainingQuantity(int remainingQuantity) {
        this.remainingQuantity = remainingQuantity;
    }

    public boolean isHasImage() {
        return hasImage;
    }

    public void setHasImage(boolean hasImage) {
        this.hasImage = hasImage;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getImageType() {
        return imageType;
    }

    public void setImageType(String imageType) {
        this.imageType = imageType;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }
}
