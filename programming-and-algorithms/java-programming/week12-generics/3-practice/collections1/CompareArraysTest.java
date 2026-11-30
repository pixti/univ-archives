import java.util.Arrays;
import java.util.Objects;

/**
 * [12강 실습] 3. 두 배열을 비교하는 지네릭 메소드 compare_Arrays (equals() vs ==)
 * 문제 · 해설 · 실행 결과 · 필기 → README.md
 */
public class CompareArraysTest {

    public static <T> boolean compare_Arrays(T[] arr1, T[] arr2) {
        if (arr1.length != arr2.length) {          // 길이가 다르면 바로 false
            return false;
        }
        for (int i = 0; i < arr1.length; i++) {
            if (!arr1[i].equals(arr2[i])) {        // == 가 아니라 equals() 로 내용 비교
                return false;
            }
        }
        return true;
    }

    // 💡 더 안전하게 : 배열이나 요소가 null 이어도 비교할 수 있다
    public static <T> boolean compareArraysSafe(T[] arr1, T[] arr2) {
        if (arr1 == arr2) return true;             // 같은 배열이거나 둘 다 null
        if (arr1 == null || arr2 == null) return false;
        if (arr1.length != arr2.length) return false;
        for (int i = 0; i < arr1.length; i++) {
            if (!Objects.equals(arr1[i], arr2[i])) return false;   // 둘 다 null → true, 한쪽만 null → false
        }
        return true;
    }

    public static void main(String[] args) {
        Integer[] arr1 = {1, 2, 3, 4};
        Integer[] arr2 = {1, 2, 4, 4};
        Integer[] arr3 = {1, 2, 3, 4};
        String[] arr4 = {"Java", "World"};
        String[] arr5 = {"JavaScript", "World"};
        String[] arr6 = {"Java", "World"};

        System.out.println("Original arrays:");
        System.out.println("arr1: " + Arrays.toString(arr1));
        System.out.println("arr2: " + Arrays.toString(arr2));
        System.out.println("arr3: " + Arrays.toString(arr3));
        System.out.println("arr4: " + Arrays.toString(arr4));
        System.out.println("arr5: " + Arrays.toString(arr5));
        System.out.println("arr6: " + Arrays.toString(arr6));
        System.out.println("\nCompare arr1 and arr2: " + compare_Arrays(arr1, arr2));   // false
        System.out.println("Compare arr1 and arr3: " + compare_Arrays(arr1, arr3));     // true
        System.out.println("Compare arr4 and arr5: " + compare_Arrays(arr4, arr5));     // false
        System.out.println("Compare arr4 and arr6: " + compare_Arrays(arr4, arr6));     // true

        System.out.println("---- == 와 equals() ----");   // 💡 확인용
        Integer a = 1000, b = 1000;
        Integer c = 100, d = 100;
        System.out.println("Integer 1000 : == " + (a == b) + ", equals " + a.equals(b));
        System.out.println("Integer 100  : == " + (c == d) + ", equals " + c.equals(d));
        String s1 = new String("Java");
        String s2 = new String("Java");
        System.out.println("new String   : == " + (s1 == s2) + ", equals " + s1.equals(s2));
        System.out.println("Arrays.equals(arr1, arr3) : " + Arrays.equals(arr1, arr3));
        System.out.println("null 요소 : " + compareArraysSafe(new String[] {null, "A"}, new String[] {null, "A"}));
    }
}
