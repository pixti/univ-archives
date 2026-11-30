import java.util.Iterator;
import java.util.Vector;

/**
 * [12-3 지네릭과 컬렉션3] [실습] Vector 사용 : addElement · capacity() · 반복 처리 3가지
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class VectorTest {
    public static void main(String[] args) {
        Vector<String> v = new Vector<String>();
        v.add("aaa");
        v.addElement("bbb");
        v.addElement("ccc");
        System.out.println(v.capacity());                 // 현 용량 반환 (강의 코드의 system 은 System 의 오타)

        // 데이터 반복 처리 - 첫번째 방법
        System.out.println("데이터 반복 처리 - 첫번째 방법");
        for (int i = 0; i < v.size(); i++) {
            System.out.println("Index: " + i + " - Item: " + v.get(i));
        }

        // 데이터 반복 처리 - 두번째 방법 (강의 코드의 … 부분)
        System.out.println("데이터 반복 처리 - 두번째 방법");
        for (String str : v) {
            System.out.println("Item is: " + str);
        }

        // 데이터 반복 처리 - 세번째 방법
        System.out.println("데이터 반복 처리 - 세번째 방법");
        for (Iterator<String> it = v.iterator(); it.hasNext();) {
            System.out.println("데이터 : " + it.next());
        }

        for (int i = 0; i < 8; i++) v.add("x" + i);       // 💡 11개가 되면 용량이 10 → 20 (100% 증가)
        System.out.println("size : " + v.size() + ", capacity : " + v.capacity());
        v.removeAllElements();                            // 💡 모든 요소 제거
        System.out.println("removeAllElements 후 size : " + v.size() + ", capacity : " + v.capacity());
    }
}
