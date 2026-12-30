public class MyArrayList<E> {
    private static final int DEFAULT_CAPACITY = 4;

    private Object[] data;
    private int size;

    public MyArrayList() {
        this(DEFAULT_CAPACITY);
    }

    public MyArrayList(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException("초기 용량은 1 이상이어야 합니다: " + initialCapacity);
        }
        this.data = new Object[initialCapacity];
        this.size = 0;
    }

    public void add(E item) {
        if (size == data.length) {
            resize();
        }
        data[size++] = item;
    }

    @SuppressWarnings("unchecked")
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("인덱스 범위 초과: " + index + " (size=" + size + ")");
        }
        return (E) data[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void resize() {
        Object[] newData = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            newData[i] = data[i];
        }
        this.data = newData;
    }
}
