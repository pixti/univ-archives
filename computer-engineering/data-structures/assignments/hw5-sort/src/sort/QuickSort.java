package sort;

import utility.MyStack;

public class QuickSort {
	private static final int CALL_SIZE = 10;

    // 1. 처음 값이 pivot인 recursive quick sort
    public static <T extends Comparable<T>> void recursiveSort(T[] arr) {
        if (arr == null || arr.length < 2) return;
        recursiveSort(arr, 0, arr.length - 1);
    }

    private static <T extends Comparable<T>> void recursiveSort(T[] arr, int low, int high) {
        while (low < high) {
            if (high - low + 1 <= CALL_SIZE) {
                insertionSort(arr, low, high);
                return;
            }

            int pivotIndex = partitionFirstPivot(arr, low, high);

            int leftSize = pivotIndex - low;
            int rightSize = high - pivotIndex;

            if (leftSize < rightSize) {
                recursiveSort(arr, low, pivotIndex - 1);
                low = pivotIndex + 1;
            } else {
                recursiveSort(arr, pivotIndex + 1, high);
                high = pivotIndex - 1;
            }
        }
    }

    // 2. median of three가 pivot인 recursive quick sort
    public static <T extends Comparable<T>> void recursiveSortMedianOfThree(T[] arr) {
        if (arr == null || arr.length < 2) return;
        recursiveSortMedianOfThree(arr, 0, arr.length - 1);
    }

    private static <T extends Comparable<T>> void recursiveSortMedianOfThree(T[] arr, int low, int high) {
        while (low < high) {
            if (high - low + 1 <= CALL_SIZE) {
                insertionSort(arr, low, high);
                return;
            }

            int pivotIndex = partitionMedianOfThree(arr, low, high);

            int leftSize = pivotIndex - low;
            int rightSize = high - pivotIndex;

            // 작은 쪽만 재귀 호출하고, 큰 쪽은 while로 계속 처리
            if (leftSize < rightSize) {
                recursiveSortMedianOfThree(arr, low, pivotIndex - 1);
                low = pivotIndex + 1;
            } else {
                recursiveSortMedianOfThree(arr, pivotIndex + 1, high);
                high = pivotIndex - 1;
            }
        }
    }

    // 3. median of three가 pivot인 직접 stack iterative quick sort
    public static <T extends Comparable<T>> void iterativeSortMedianOfThree(T[] arr) {
    	if (arr == null || arr.length < 2) return;
    	
    	MyStack<Integer> stack = new MyStack<>();
    	
    	stack.push(0);
    	stack.push(arr.length - 1);
    	
    	while (stack.size() >= 2) {
    		int high = stack.pop();
    		int low = stack.pop();
    		
    		if (low < high) {
    			// 구간 크기가 작으면 quick sort를 더 진행하지 않고 insertion sort 처리
    			if (high - low + 1 <= CALL_SIZE) 
    				insertionSort(arr, low, high);
    			else {
    				int pivotIndex = partitionMedianOfThree(arr, low, high);
    				
    				int leftLow = low;
    				int leftHigh = pivotIndex - 1;
    				int rightLow = pivotIndex + 1;
    				int rightHigh = high;
    				
    				int leftSize = leftHigh - leftLow + 1;
    				int rightSize = rightHigh - rightLow + 1;
    				
    				// 큰 구간을 먼저 push하고, 작은 구간을 나중에 push
    				// stack은 LIFO라서 작은 구간이 먼저 처리됨
    				if (leftSize > rightSize) {
    					if (leftLow < leftHigh) {
    						stack.push(leftLow);
    						stack.push(leftHigh);
    					}
    					
    					if (rightLow < rightHigh) {
    						stack.push(rightLow);
    						stack.push(rightHigh);
    					}
    				} else {
    					if (rightLow < rightHigh) {
    						stack.push(rightLow);
    						stack.push(rightHigh);
    					}
    					
    					if (leftLow < leftHigh) {
    						stack.push(leftLow);
    						stack.push(leftHigh);
    					}
    				}
    			}
    		}
    	}
    }
    
    public static <T extends Comparable<T>> void downGradeIterativeSortMedianOfThree(T[] arr) {
    	if (arr == null || arr.length < 2) return;
    	
    	MyStack<Integer> stack = new MyStack<>();
    	
    	stack.push(0);
    	stack.push(arr.length - 1);
    	
    	while (stack.size() >= 2) {
    		int high = stack.pop();
    		int low = stack.pop();
    		
    		if (low < high) {
				int pivotIndex = partitionMedianOfThree(arr, low, high);
				
				int leftLow = low;
				int leftHigh = pivotIndex - 1;
				int rightLow = pivotIndex + 1;
				int rightHigh = high;
				
				int leftSize = leftHigh - leftLow + 1;
				int rightSize = rightHigh - rightLow + 1;
				
				// 큰 구간을 먼저 push하고, 작은 구간을 나중에 push
				// stack은 LIFO라서 작은 구간이 먼저 처리됨
				if (leftSize > rightSize) {
					if (leftLow < leftHigh) {
						stack.push(leftLow);
						stack.push(leftHigh);
					}
					
					if (rightLow < rightHigh) {
						stack.push(rightLow);
						stack.push(rightHigh);
					}
				} else {
					if (rightLow < rightHigh) {
						stack.push(rightLow);
						stack.push(rightHigh);
					}
					
					if (leftLow < leftHigh) {
						stack.push(leftLow);
						stack.push(leftHigh);
					}
				}
    		}
    	}
    }

    // 처음 값 pivot 사용하는 partition
    private static <T extends Comparable<T>> int partitionFirstPivot(T[] arr, int low, int high) {
        T pivot = arr[low];

        int left = low + 1;
        int right = high;

        while (true) {
            while (left <= high && arr[left].compareTo(pivot) < 0) {
                left++;
            }

            while (right >= low + 1 && arr[right].compareTo(pivot) > 0) {
                right--;
            }

            if (left >= right) {
                break;
            }

            swap(arr, left, right);
            left++;
            right--;
        }

        swap(arr, low, right);
        return right;
    }
    
    private static <T extends Comparable<T>> void insertionSort(T[] arr, int low, int high) {
        for (int i = low + 1; i <= high; i++) {
            T temp = arr[i];
            int j = i - 1;

            while (j >= low && arr[j].compareTo(temp) > 0) {
                arr[j + 1] = arr[j];
                j--;
            }

            arr[j + 1] = temp;
        }
    }

    // median of three pivot을 고르는 partition
    private static <T extends Comparable<T>> int partitionMedianOfThree(T[] arr, int low, int high) {
        int mid = low + (high - low) / 2;

        if (arr[mid].compareTo(arr[low]) < 0) {
            swap(arr, low, mid);
        }

        if (arr[high].compareTo(arr[low]) < 0) {
            swap(arr, low, high);
        }

        if (arr[high].compareTo(arr[mid]) < 0) {
            swap(arr, mid, high);
        }

        // low, mid, high 중 중간값이 arr[mid]에 있음
        // 기존 partitionFirstPivot을 재사용하기 위해 pivot을 low 위치로 옮김
        swap(arr, low, mid);

        return partitionFirstPivot(arr, low, high);
    }


    private static <T> void swap(T[] arr, int left, int right) {
        T temp = arr[left];
        arr[left] = arr[right];
        arr[right] = temp;
    }
}