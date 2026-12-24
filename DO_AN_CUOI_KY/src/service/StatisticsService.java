package service;

import datastructure.AVLTree;
import datastructure.BookMinHeap;
import model.Book;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class StatisticsService {

    public record BenchmarkResult(
            int datasetSize,
            int queryCount,
            int treeHeight,
            long avlTotalNanos,
            long linearTotalNanos,
            int avlMatches,
            int linearMatches
    ) {
        public double avlMillis() {
            return avlTotalNanos / 1_000_000.0;
        }

        public double linearMillis() {
            return linearTotalNanos / 1_000_000.0;
        }

        public double speedup() {
            return avlTotalNanos == 0 ? 0.0 : (double) linearTotalNanos / avlTotalNanos;
        }
    }

    public static List<Book> getTopBorrowedBooks(List<Book> allBooks, int topK) {
        if (allBooks == null || allBooks.isEmpty() || topK <= 0) {
            return new ArrayList<>();
        }
        BookMinHeap minHeap = new BookMinHeap(topK);
        for (Book book : allBooks) {
            minHeap.offerTopK(book);
        }
        return minHeap.extractDescending();
    }

    public static BenchmarkResult runSearchBenchmark(int datasetSize, int queryCount) {
        AVLTree benchTree = new AVLTree();
        List<Book> benchList = new ArrayList<>(datasetSize);

        for (int i = 1; i <= datasetSize; i++) {
            String id = String.format("BK%06d", i);
            Book b = new Book(id, "Sach Mau " + i, "Tac Gia " + (i % 500), 5, i % 100);
            benchTree.insert(b);
            benchList.add(b);
        }

        Random random = new Random(42);
        String[] queries = new String[queryCount];
        for (int i = 0; i < queryCount; i++) {
            if (i % 10 == 0) {
                queries[i] = String.format("BK%06d", datasetSize + i + 1);
            } else {
                int target = 1 + random.nextInt(datasetSize);
                queries[i] = String.format("BK%06d", target);
            }
        }


        for (int i = 0; i < Math.min(100, queryCount); i++) {
            benchTree.search(queries[i]);
        }

        int avlMatches = 0;
        long avlStart = System.nanoTime();
        for (String q : queries) {
            if (benchTree.search(q) != null) {
                avlMatches++;
            }
        }
        long avlTotalNanos = System.nanoTime() - avlStart;

        int linearMatches = 0;
        long linearStart = System.nanoTime();
        for (String q : queries) {
            if (linearSearch(benchList, q) != null) {
                linearMatches++;
            }
        }
        long linearTotalNanos = System.nanoTime() - linearStart;

        return new BenchmarkResult(
                datasetSize,
                queryCount,
                benchTree.getHeight(),
                avlTotalNanos,
                linearTotalNanos,
                avlMatches,
                linearMatches
        );
    }

    private static Book linearSearch(List<Book> books, String bookId) {
        for (int i = 0, n = books.size(); i < n; i++) {
            Book b = books.get(i);
            if (b.getBookId().equals(bookId)) {
                return b;
            }
        }
        return null;
    }
}
