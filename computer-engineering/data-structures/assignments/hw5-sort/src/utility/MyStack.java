package utility;

public class MyStack<T> {
	private T[] data;
	private final int DEFAULT_CAPACITY = 4;
	private int capacity;
	private int top;
	
	public MyStack() {
		data = (T[]) new Object[DEFAULT_CAPACITY];
		capacity = DEFAULT_CAPACITY;
		top = 0;
	}
	
	public int size() {
		int numItems = top;
		return numItems;
	}
	
	public boolean isEmpty() {return top == 0;}
	
	public void clear() {
		data = (T[]) new Object[DEFAULT_CAPACITY];
		top = 0;
	}
	
	public T top() {
		T temp = null;
		if(!isEmpty()) temp = data[top - 1];
		return temp;
	}
	
	public T push(T item) {
		if(top == capacity) resize(capacity*2);
		data[top++] = item;
		return item;
	}
	
	public T pop() {
		T temp = null;
		if(!isEmpty()) {
			temp = data[--top];
			shrink();
		}
		return temp;
	}
	
	private void shrink() {
		if(capacity > DEFAULT_CAPACITY && top < capacity/4)
			resize(capacity/2);
	}
	
	private void resize(int newCapacity) {
		T[] temp = (T[]) new Object[newCapacity];
		for(int index = 0; index < top; index++) {
			temp[index] = data[index]; 
		}
		capacity = newCapacity;
		data = temp;
	}
	
}
