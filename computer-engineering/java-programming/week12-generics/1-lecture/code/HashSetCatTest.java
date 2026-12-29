import java.util.HashSet;
import java.util.Iterator;

/**
 * [12-2 지네릭과 컬렉션2] [실습] HashSet 예제 : 사용자 정의 객체(Cat)의 중복과 hashCode() · equals() 재정의
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class HashSetCatTest {

    static class Cat {                          // hashCode(), equals() 를 재정의하지 않은 Cat
        int size;
        public Cat(int s) { size = s; }
        public String toString() { return size + ""; }
    }

    static class EqualsCat {                    // 강의의 "사용자 정의 객체 중복 제거" Cat
        int size;
        public EqualsCat(int s) { size = s; }
        public String toString() { return size + ""; }

        @Override
        public int hashCode() {
            return Integer.toString(size).hashCode();
        }

        @Override
        public boolean equals(Object a) {
            if (!(a instanceof EqualsCat)) return false;   // 💡 강의 코드는 바로 형변환한다
            EqualsCat obj = (EqualsCat) a;
            return (obj.size == this.size);
        }
    }

    static void print(HashSet<?> set) {
        Iterator<?> iterator = set.iterator();
        while (iterator.hasNext()) {
            System.out.print(iterator.next() + " ");
        }
        System.out.println("(size " + set.size() + ")");
    }

    public static void main(String[] args) {
        System.out.println("---- (1) Cat 5개 ----");
        HashSet<Cat> cset = new HashSet<Cat>();
        cset.add(new Cat(2));
        cset.add(new Cat(1));
        cset.add(new Cat(3));
        cset.add(new Cat(5));
        cset.add(new Cat(4));
        print(cset);                            // 저장한 순서에 상관없이 처리된다

        System.out.println("---- (2) new Cat(2) 를 하나 더 ----");
        cset.add(new Cat(2));                   // 내용은 같지만 다른 객체 → 추가된다
        print(cset);

        System.out.println("---- (3) 같은 객체 c 를 두 번 ----");
        HashSet<Cat> cset2 = new HashSet<Cat>();
        Cat c = new Cat(2);
        cset2.add(c);
        cset2.add(new Cat(1));
        cset2.add(new Cat(3));
        cset2.add(new Cat(5));
        cset2.add(new Cat(4));
        cset2.add(c);                           // 같은 객체 → 한 번만 저장
        print(cset2);

        System.out.println("---- (4) hashCode() · equals() 재정의 ----");
        HashSet<EqualsCat> eset = new HashSet<EqualsCat>();
        eset.add(new EqualsCat(2));
        eset.add(new EqualsCat(1));
        eset.add(new EqualsCat(3));
        eset.add(new EqualsCat(5));
        eset.add(new EqualsCat(4));
        eset.add(new EqualsCat(2));             // 내용이 같으면 같은 원소 → 추가되지 않는다
        print(eset);
    }
}
