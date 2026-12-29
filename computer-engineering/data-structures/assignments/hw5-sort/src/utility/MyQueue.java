package utility;

import java.util.Iterator;

public class MyQueue<T> implements Iterable<T> {
	private T[] queue;
	private final int DEFAULT_CAPACITY = 4;
	private int front, rear, numItems, capacity;
	
	public MyQueue() {
		queue = (T[]) new Object[DEFAULT_CAPACITY];
		front = rear = numItems= 0;
		capacity = queue.length;
	}
	
	public int size() {return numItems;}
	
	public T getFront() {return queue[front + 1];}
	
	public T getRear() {return queue[rear];}
	
	public void enqueue(T newItem) {
		if(isFull()) resize(capacity*2);
		rear = ++rear % capacity;
		queue[rear] = newItem;
		numItems++;
	}
	
	public T dequeue() {
		T frontValue = null;
		if(!isEmpty()) {
			front = ++front % capacity;
			frontValue = queue[front];
			queue[front] = null;
			numItems--;
			shrink();
		}
		return frontValue;
	}
	
	public boolean isEmpty() {
		return front == rear;
	}
	
	public void clear() {
		queue = (T[]) new Object[DEFAULT_CAPACITY];
		front = rear = numItems =0;
		capacity = queue.length;
	}
	@Override
	public String toString() {
		StringBuilder temp = new StringBuilder();
		if(!isEmpty()) {
			if(front < rear) {
				for(int index = (front + 1); index <= rear; index++) {
					temp.append(queue[index] + " ");
				}
			}else {
				int start = (front + 1) % capacity;
				for(int index = start; index < capacity; index++) {
					temp.append(queue[index] + " ");
				}
				for(int index = 0; index <= rear; index++) {
					temp.append(queue[index] + " ");
				}
			}
		}
		return temp.toString();
	}
	
	private boolean isFull() {
		return (numItems + 1) == queue.length;
	}
	
	private void shrink() {
		if(capacity > DEFAULT_CAPACITY && numItems < capacity*0.25) {
			resize((int)(capacity*0.5));
		}
	}
	
	private void resize(int newCapacity) {
		T[] newQueue = (T[]) new Object[newCapacity];
		int oldCapacity = capacity;
		capacity = newCapacity;
		int newQueueIndex = 0;
		
		if(front < rear) {
			for(int index = front; index <= rear; index++) {
				newQueue[newQueueIndex++] = queue[index];
			}
		}else {
			for(int index = front; index < oldCapacity; index++) {
				newQueue[newQueueIndex++] = queue[index];
			}
			for(int index = 0; index <= rear; index++) {
				newQueue[newQueueIndex++] = queue[index];
			}
		}
		front = 0;
		rear = numItems;
		queue = newQueue;
	}
	
	@Override
	public Iterator<T> iterator() {return new MyQueueIterator();}
	
	private class MyQueueIterator implements Iterator<T> {
		private int index = front + 1;
		 private int count = 0;

	    @Override
	    public boolean hasNext() {
	        return count < numItems;
	    }

	    @Override
	    public T next() {
	        T value = queue[index];

	        index = (index + 1) % capacity;
	        count++;

	        return value;
	    }
	}

}
