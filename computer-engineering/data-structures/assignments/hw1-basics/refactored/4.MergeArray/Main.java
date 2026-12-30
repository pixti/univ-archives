import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        final int ARRAY_SIZE = 5;
        final int MERGED_SIZE = ARRAY_SIZE * 2;

        Scanner sc = new Scanner(System.in);
        ArrayList<Integer> arr1 = readArrayList(sc, ARRAY_SIZE);
        ArrayList<Integer> arr2 = readArrayList(sc, ARRAY_SIZE);
        ArrayList<Integer> mergedArray = mergeArrayList(arr1, arr2, MERGED_SIZE);
        printResult(mergedArray);
        sc.close();
    }

    // 공통피드백 0-1(while 종료조건 명시, continue/break 미사용), 0-7(size 동적 출력), 4-4(줄 단위 파싱으로 버퍼 잔여 방지)
    public static ArrayList<Integer> readArrayList(Scanner sc, int size) {
        ArrayList<Integer> list = new ArrayList<>(size);
        boolean isAscending = false;

        while (!isAscending) {
            System.out.print("Input " + size + " integers in ascending order : ");
            String line = sc.nextLine().trim();

            if (!tryParseIntegers(line, size, list)) {
                System.out.println("Invalid input. Try again.");
            } else if (!isAscendingOrder(list)) {
                System.out.println("No ascending order. Try again.");
            } else {
                isAscending = true;
            }
        }
        return list;
    }

    private static boolean tryParseIntegers(String line, int expectedSize, ArrayList<Integer> outList) {
        outList.clear();
        if (line.isEmpty()) {
            return false;
        }
        String[] tokens = line.split("\\s+");
        if (tokens.length != expectedSize) {
            return false;
        }
        try {
            for (int i = 0; i < expectedSize; i++) {
                outList.add(Integer.parseInt(tokens[i]));
            }
            return true;
        } catch (NumberFormatException ex) {
            outList.clear();
            return false;
        }
    }

    private static boolean isAscendingOrder(ArrayList<Integer> list) {
        for (int i = 1; i < list.size(); i++) {
            if (list.get(i) < list.get(i - 1)) {
                return false;
            }
        }
        return true;
    }

    // 공통피드백 4-1: 양쪽 모두 남은 동안 비교 후, 남은 한쪽은 별도 반복문으로 일괄 복사 (O(N))
    public static ArrayList<Integer> mergeArrayList(
            ArrayList<Integer> arr1, ArrayList<Integer> arr2, int totalSize) {
        ArrayList<Integer> mergedArray = new ArrayList<>(totalSize);
        int arr1Idx = 0;
        int arr2Idx = 0;
        int arr1Size = arr1.size();
        int arr2Size = arr2.size();

        while (arr1Idx < arr1Size && arr2Idx < arr2Size) {
            if (arr1.get(arr1Idx) <= arr2.get(arr2Idx)) {
                mergedArray.add(arr1.get(arr1Idx++));
            } else {
                mergedArray.add(arr2.get(arr2Idx++));
            }
        }
        for (; arr1Idx < arr1Size; arr1Idx++) {
            mergedArray.add(arr1.get(arr1Idx));
        }
        for (; arr2Idx < arr2Size; arr2Idx++) {
            mergedArray.add(arr2.get(arr2Idx));
        }
        return mergedArray;
    }

    // 공통피드백 4-3: [1, 2, ...] 대신 공백 구분 출력
    public static void printResult(ArrayList<Integer> mergedArray) {
        System.out.print("Merged array : ");
        for (int i = 0; i < mergedArray.size(); i++) {
            if (i > 0) {
                System.out.print(" ");
            }
            System.out.print(mergedArray.get(i));
        }
        System.out.println();
    }
}
