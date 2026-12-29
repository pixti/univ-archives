public class MyArrayList {
    private Object[] data;
    private int count;

    public MyArrayList() {
        data = new Object[4];
        count = 0;
    }

    public void add(Object item) {
        if (count == data.length) {
            Object[] newData = new Object[data.length * 2];
            for (int i = 0; i < data.length; i++) {
                newData[i] = data[i];
            }
            data = newData;
        }
        data[count] = item;
        count++;
    }

    public Object get(int index) {
        return data[index];
    }

    public int size() {
        return count;
    }
}