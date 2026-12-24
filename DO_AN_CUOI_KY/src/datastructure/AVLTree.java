package datastructure;

import model.Book;

import java.util.ArrayList;
import java.util.List;

public class AVLTree {
    private AVLNode root;
    private int size;

    public AVLTree() {
        this.root = null;
        this.size = 0;
    }

    // them sach
    public void insert(Book book) {
        if (book == null || book.getBookId() == null) {
            throw new IllegalArgumentException("Book and Book Id must not be null!");
        }
        root = insertNode(root, book);
    }

    // xoa sach
    public void delete(String bookId) {
        if (bookId == null) {
            return;
        }
        root = deleteNode(root, bookId);
    }

    // tim sach
    public Book search(String bookId) {
        if (bookId == null) {
            return null;
        }
        AVLNode current = root;
        while (current != null) {
            int cmp = bookId.compareTo(current.book.getBookId());
            if (cmp == 0) {
                return current.book;
            } else if (cmp < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }
        return null;
    }

    // bst sach
    public List<Book> getAllBooks() {
        List<Book> result = new ArrayList<>();
        inOrderTraversal(root, result);
        return result;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public int getHeight() {
        return height(root);
    }

    public void clear() {
        root = null;
        size = 0;
    }

    private AVLNode insertNode(AVLNode node, Book book) {
        if (node == null) {
            size++;
            return new AVLNode(book);
        }
        int cmp = book.getBookId().compareTo(node.book.getBookId());
        if (cmp < 0) {
            node.left = insertNode(node.left, book);
        } else if (cmp > 0) {
            node.right = insertNode(node.right, book);
        } else {
            node.book = book;
            return node;
        }
        updateHeight(node);
        return rebalance(node);
    }

    private AVLNode deleteNode(AVLNode node, String bookId) {
        if (node == null) {
            return null;
        }
        int cmp = bookId.compareTo(node.book.getBookId());
        if (cmp < 0) {
            node.left = deleteNode(node.left, bookId);
        } else if (cmp > 0) {
            node.right = deleteNode(node.right, bookId);
        } else {
            size--;
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                AVLNode successor = getMinValueNode(node.right);
                node.book = successor.book;
                size++;
                node.right = deleteNode(node.right, successor.book.getBookId());
            }
        }
        if (node == null) {
            return null;
        }
        updateHeight(node);
        return rebalance(node);
    }

    // rebalance: khi roi vao 4 trh --> tu dong xoay cay nhi phan
    private AVLNode rebalance(AVLNode node) {
        int balance = getBalance(node);
        if (balance > 1 && getBalance(node.left) >= 0) {
            return rightRotate(node);
        }
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) {
            return leftRotate(node);
        }
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    private AVLNode rightRotate(AVLNode y) {
        AVLNode x = y.left;
        AVLNode t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private AVLNode leftRotate(AVLNode x) {
        AVLNode y = x.right;
        AVLNode t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private AVLNode getMinValueNode(AVLNode node) {
        AVLNode current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    private int height(AVLNode node) {
        return node == null ? 0 : node.height;
    }

    private void updateHeight(AVLNode node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int getBalance(AVLNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void inOrderTraversal(AVLNode node, List<Book> result) {
        if (node == null) {
            return;
        }
        inOrderTraversal(node.left, result);
        result.add(node.book);
        inOrderTraversal(node.right, result);
    }
}
