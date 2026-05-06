package com.example.bookstore.controller;

import com.example.bookstore.entity.Book;
import com.example.bookstore.service.BookService;
import com.example.bookstore.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final InventoryService inventoryService;

    public BookController(BookService bookService, InventoryService inventoryService) {
        this.bookService = bookService;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        // No input validation - null title, negative price accepted
        Book created = bookService.createBook(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        try {
            Book updated = bookService.updateBook(id, book);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/author/{author}")
    public List<Book> getBooksByAuthor(@PathVariable String author) {
        return bookService.getBooksByAuthor(author);
    }

    // No validation on quantity - negative values accepted
    @PostMapping("/{id}/purchase")
    public ResponseEntity<Book> purchaseBook(@PathVariable Long id,
                                             @RequestParam int quantity) {
        try {
            Book book = inventoryService.purchaseBook(id, quantity);
            return ResponseEntity.ok(book);
        } catch (RuntimeException e) {
            // Swallowing exception detail - bad error handling
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/restock")
    public ResponseEntity<Void> restockBook(@PathVariable Long id,
                                            @RequestParam int quantity) {
        inventoryService.restockBook(id, quantity);
        return ResponseEntity.ok().build();
    }

    // Returns raw double for a monetary value - precision problems
    @GetMapping("/{id}/discount")
    public double getDiscountedPrice(@PathVariable Long id,
                                     @RequestParam double discountPercent) {
        return inventoryService.calculateDiscountedPrice(id, discountPercent);
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        return Map.of(
                "totalPurchases", inventoryService.getTotalPurchases(),
                "cacheSize", 0
        );
    }

    // Bulk create with no transaction - partial failure leaves orphaned records
    @PostMapping("/bulk")
    public List<Book> bulkCreateBooks(@RequestBody List<Book> books) {
        return bookService.bulkCreate(books);
    }

    @DeleteMapping("/cache")
    public ResponseEntity<Void> clearCache() {
        inventoryService.clearCache();
        return ResponseEntity.noContent().build();
    }
}
