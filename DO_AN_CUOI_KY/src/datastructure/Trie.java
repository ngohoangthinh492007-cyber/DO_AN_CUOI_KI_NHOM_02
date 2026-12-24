package datastructure;

import model.Book;

import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Trie {
    private static final Locale VI_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final int NODE_INITIAL_CAPACITY = 4;

    private static class TrieNode {
        CustomHashMap<Character, TrieNode> children;
        List<Book> books;

        boolean hasChildren() {
            return children != null && !children.isEmpty();
        }

        boolean hasBooks() {
            return books != null && !books.isEmpty();
        }
    }

    private TrieNode root;
    private int bookCount;

    public Trie() {
        this.root = new TrieNode();
        this.bookCount = 0;
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text.trim(), Normalizer.Form.NFC)
                .toLowerCase(VI_LOCALE);
    }

    public void insert(Book book) {
        if (book == null || book.getTitle() == null) {
            return;
        }
        String key = normalize(book.getTitle());
        TrieNode current = root;

        for (int i = 0; i < key.length(); i++) {
            char ch = key.charAt(i);
            if (current.children == null) {
                current.children = new CustomHashMap<>(NODE_INITIAL_CAPACITY);
            }
            TrieNode next = current.children.get(ch);
            if (next == null) {
                next = new TrieNode();
                current.children.put(ch, next);
            }
            current = next;
        }

        if (current.books == null) {
            current.books = new ArrayList<>(1);
        } else {
            for (int i = 0; i < current.books.size(); i++) {
                Book existing = current.books.get(i);
                if (Objects.equals(existing.getBookId(), book.getBookId())) {
                    current.books.set(i, book);
                    return;
                }
            }
        }
        current.books.add(book);
        bookCount++;
    }

    public boolean remove(Book book) {
        if (book == null) {
            return false;
        }
        return remove(book.getTitle(), book.getBookId());
    }

    public boolean remove(String title, String bookId) {
        if (title == null || bookId == null) {
            return false;
        }
        String key = normalize(title);
        boolean[] removed = {false};
        removeHelper(root, key, 0, bookId, removed);
        if (removed[0]) {
            bookCount--;
        }
        return removed[0];
    }

    private boolean removeHelper(TrieNode node, String key, int index, String bookId, boolean[] removed) {
        if (index == key.length()) {
            if (node.books == null) {
                return false;
            }
            for (int i = 0; i < node.books.size(); i++) {
                if (Objects.equals(node.books.get(i).getBookId(), bookId)) {
                    node.books.remove(i);
                    removed[0] = true;
                    break;
                }
            }
            if (node.books.isEmpty()) {
                node.books = null;
            }
            return node != root && !node.hasBooks() && !node.hasChildren();
        }

        if (node.children == null) {
            return false;
        }
        char ch = key.charAt(index);
        TrieNode child = node.children.get(ch);
        if (child == null) {
            return false;
        }

        boolean shouldDeleteChild = removeHelper(child, key, index + 1, bookId, removed);
        if (shouldDeleteChild) {
            node.children.remove(ch);
            if (node.children.isEmpty()) {
                node.children = null;
            }
        }
        return node != root && !node.hasBooks() && !node.hasChildren();
    }

    public void update(String oldTitle, Book updatedBook) {
        if (updatedBook == null) {
            return;
        }
        if (oldTitle != null) {
            remove(oldTitle, updatedBook.getBookId());
        }
        insert(updatedBook);
    }

    public List<Book> searchByPrefix(String prefix) {
        List<Book> results = new ArrayList<>();
        if (prefix == null) {
            return results;
        }

        String key = normalize(prefix);
        TrieNode current = root;

        for (int i = 0; i < key.length(); i++) {
            if (current.children == null) {
                return results;
            }
            TrieNode next = current.children.get(key.charAt(i));
            if (next == null) {
                return results;
            }
            current = next;
        }

        Deque<TrieNode> stack = new ArrayDeque<>();
        stack.push(current);
        while (!stack.isEmpty()) {
            TrieNode node = stack.pop();
            if (node.books != null) {
                results.addAll(node.books);
            }
            if (node.children != null) {
                for (TrieNode child : node.children.values()) {
                    stack.push(child);
                }
            }
        }
        return results;
    }

    public int size() {
        return bookCount;
    }

    public void clear() {
        this.root = new TrieNode();
        this.bookCount = 0;
    }
}
