public class Member implements Comparable<Member> {
    private final String name;
    private final String phone;

    public Member(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public int compareTo(Member other) {
        return this.name.compareTo(other.name);
    }

    @Override
    public String toString() {
        return name + " " + phone;
    }
}
