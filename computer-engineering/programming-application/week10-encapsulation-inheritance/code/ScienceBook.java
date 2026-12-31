public class ScienceBook extends Book {
    private static final String DEFAULT_AREA = "General Science";

    private String area;

    public ScienceBook() {
        super();
        this.area = DEFAULT_AREA;
    }

    // super(...)로 부모 영역을 먼저 초기화한 뒤 자식 고유 필드(area) 초기화
    public ScienceBook(String title, String author, int numberOfPages, String area) {
        super(title, author, numberOfPages);
        this.area = area;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        if (area != null && !area.isBlank()) {
            this.area = area;
        }
    }

    // 부모의 getInitials() 결과를 재사용하고 전공 분야를 덧붙여 확장
    @Override
    public String getInitials() {
        String parentInitials = super.getInitials();
        return parentInitials + " [" + this.area + "]";
    }
}
