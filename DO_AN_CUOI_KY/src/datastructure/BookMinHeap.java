package datastructure;

import model.Book;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class BookMinHeap {

    private final Book[] heap;
    private int size;

    public BookMinHeap(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity phải lớn hơn 0");
        }
        this.heap = new Book[capacity];
        this.size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Book peek() {
        return size == 0 ? null : heap[0];
    }

    public void offerTopK(Book book) {
        if (book == null) {
            return;
        }
        if (size < heap.length) {
            heap[size] = book;
            siftUp(size);
            size++;
        } else if (compare(book, heap[0]) > 0) {
            heap[0] = book;
            siftDown(0);
        }
    }

    public Book poll() {
        if (size == 0) {
            return null;
        }
        Book min = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            siftDown(0);
        } else {
            heap[0] = null;
        }
        return min;
    }


    public List<Book> extractDescending() {
        List<Book> result = new ArrayList<>(size);
        while (!isEmpty()) {
            result.add(poll());
        }
        Collections.reverse(result);
        return result;
    }

    private int compare(Book a, Book b) {
        int cmp = Integer.compare(a.getBorrowCount(), b.getBorrowCount());
        if (cmp != 0) {
            return cmp;
        }
       
        return b.getBookId().compareTo(a.getBookId());
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (compare(heap[index], heap[parent]) < 0) {
                swap(index, parent);
                index = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int smallest = index;

            if (left < size && compare(heap[left], heap[smallest]) < 0) {
                smallest = left;
            }
            if (right < size && compare(heap[right], heap[smallest]) < 0) {
                smallest = right;
            }
            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        Book temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}
