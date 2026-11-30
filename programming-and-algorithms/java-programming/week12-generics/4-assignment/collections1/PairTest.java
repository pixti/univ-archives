/**
 * [12강 과제] 1. 두 개의 수를 저장하는 Pair<T, U> (타입 매개변수 2개)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class PairTest {
    public static void main(String[] args) {
        Pair<Integer, Integer> p1 = new Pair<Integer, Integer>(1, 2);
        Pair<Integer, Double>  p2 = new Pair<Integer, Double>(3, 4.5);
        Pair<Double, Integer>  p3 = new Pair<Double, Integer>(6.7, 8);
        Pair<Double, Double>   p4 = new Pair<Double, Double>(9.1, 2.3);

        System.out.println(p1.getFirst() + " , " + p1.getSecond());
        System.out.println(p2.getFirst() + " , " + p2.getSecond());
        System.out.println(p3.getFirst() + " , " + p3.getSecond());
        System.out.println(p4.getFirst() + " , " + p4.getSecond());

        // Pair<Double, Integer> bad = new Pair<Double, Integer>(6, 8);   // ❌ 컴파일 오류 : int 는 Double 로 박싱되지 않는다
        NumberPair<Integer, Double> np = new NumberPair<>(3, 4.5);         // 💡 다이아몬드 연산자, 숫자만 받는 Pair
        System.out.println("NumberPair 합 : " + np.sum());
    }
}

// 첫 번째 값과 두 번째 값의 타입이 다를 수 있으므로 타입 매개변수 2 개
class Pair<T, U> {
    private T first;
    private U second;

    public Pair(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public T getFirst() {
        return first;
    }

    public U getSecond() {
        return second;
    }

    public void setFirst(T first) {
        this.first = first;
    }

    public void setSecond(U second) {
        this.second = second;
    }
}

// 💡 (심화) "수"만 받도록 제한하기 : 바운디드 타입
class NumberPair<T extends Number, U extends Number> {
    private T first;
    private U second;

    public NumberPair(T first, U second) {
        this.first = first;
        this.second = second;
    }

    public double sum() {
        return first.doubleValue() + second.doubleValue();   // Number 의 메소드를 쓸 수 있다
    }
}
