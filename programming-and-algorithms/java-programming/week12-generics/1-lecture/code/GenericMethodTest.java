/**
 * [12-1 지네릭과 컬렉션1] 지네릭 메소드 : 접근자 <타입변수> 반환형 메소드명(인수들)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class GenericMethodTest {

    static class Sample {
        private int data;
        public Sample() { data = 0; }
        public <T> void print(T arg) { System.out.println(arg); }   // T 는 이 메소드에만 적용된다
    }

    // 💡 static 지네릭 메소드 : 반환형에도 T 를 쓸 수 있다
    static <T> T firstOf(T[] arr) {
        return arr[0];
    }

    public static void main(String[] args) {
        Sample ob = new Sample();
        ob.print(1);            // T = Integer (오토박싱)
        ob.print(1.1);          // T = Double
        ob.print("one");        // T = String

        String s = firstOf(new String[] {"apple", "banana"});   // 💡 T = String 으로 추론 → 형변환 필요 없음
        Integer n = GenericMethodTest.<Integer>firstOf(new Integer[] {7, 8});   // 💡 타입을 직접 지정할 수도 있다
        System.out.println(s + " " + n);
    }
}
