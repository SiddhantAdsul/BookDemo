package com.example.bookstore.service;

import com.example.bookstore.entity.Book;
import com.example.bookstore.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class InventoryService {

    private final BookRepository bookRepository;

    // Non-thread-safe cache - concurrent access can corrupt state
    private final Map<Long, Book> bookCache = new HashMap<>();

    // Static mutable counter - not thread-safe under concurrent requests
    private static int totalPurchases = 0;

    public InventoryService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    // TOCTOU race condition: check and update are not atomic, no @Transactional
    public Book purchaseBook(Long id, int quantity) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        if (book.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for book: " + id);
        }

        book.setQuantity(book.getQuantity() - quantity);
        totalPurchases++; // race condition: read-modify-write without synchronization

        Book saved = bookRepository.save(book);
        bookCache.put(id, saved); // HashMap.put is not thread-safe
        return saved;
    }

    public Book getFromCache(Long id) {
        if (bookCache.containsKey(id)) {
            return bookCache.get(id);
        }
        // null can be cached if book doesn't exist
        Book book = bookRepository.findById(id).orElse(null);
        bookCache.put(id, book);
        return book;
    }

    // No @Transactional - partial failure leaves data inconsistent
    public void restockBook(Long id, int quantity) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        book.setQuantity(book.getQuantity() + quantity);
        bookRepository.save(book);
        bookCache.remove(id);
    }

    // Floating-point arithmetic for currency - precision issues
    public double calculateDiscountedPrice(Long id, double discountPercent) {
        Book book = bookCache.containsKey(id)
                ? bookCache.get(id)
                : bookRepository.findById(id).orElseThrow();
        return book.getPrice() - (book.getPrice() * discountPercent / 100);
    }

    public int getTotalPurchases() {
        return totalPurchases;
    }

    public void clearCache() {
        bookCache.clear();
    }
}
