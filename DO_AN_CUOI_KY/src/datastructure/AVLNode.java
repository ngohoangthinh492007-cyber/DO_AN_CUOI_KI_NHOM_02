package datastructure;

import model.Book;

public class AVLNode {
    Book book;
    AVLNode left;
    AVLNode right;
    int height;

    public AVLNode(Book book) {
        this.book = book;
        this.height = 1;
    }

    public Book getBook() {
        return book;
    }

    public AVLNode getLeft() {
        return left;
    }

    public AVLNode getRight() {
        return right;
    }

    public int getHeight() {
        return height;
    }
}
