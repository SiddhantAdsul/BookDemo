package com.example.bookstore;

import com.example.bookstore.entity.Book;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.service.BookService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void getAllBooks_returnsAllBooks() {
        List<Book> books = Arrays.asList(
                new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10),
                new Book(2L, "Effective Java", "Joshua Bloch", "978-0134685991", 45.00, 5)
        );
        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = bookService.getAllBooks();

        assertEquals(2, result.size());
        verify(bookRepository).findAll();
    }

    @Test
    void getBookById_existingId_returnsBook() {
        Book book = new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10);
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        Optional<Book> result = bookService.getBookById(1L);

        assertTrue(result.isPresent());
        assertEquals("Clean Code", result.get().getTitle());
    }

    @Test
    void getBookById_nonExistingId_returnsEmpty() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Book> result = bookService.getBookById(99L);

        assertFalse(result.isPresent());
    }

    @Test
    void createBook_savesAndReturnsBook() {
        Book book = new Book(null, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10);
        Book saved = new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10);
        when(bookRepository.save(book)).thenReturn(saved);

        Book result = bookService.createBook(book);

        assertNotNull(result.getId());
        assertEquals(1L, result.getId());
    }

    @Test
    void updateBook_existingId_updatesBook() {
        Book existing = new Book(1L, "Old Title", "Old Author", "978-0000000000", 10.00, 1);
        Book details = new Book(null, "New Title", "New Author", "978-1111111111", 20.00, 2);
        Book saved = new Book(1L, "New Title", "New Author", "978-1111111111", 20.00, 2);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bookRepository.save(any(Book.class))).thenReturn(saved);

        Book result = bookService.updateBook(1L, details);

        assertEquals("New Title", result.getTitle());
        assertEquals("New Author", result.getAuthor());
    }

    @Test
    void updateBook_nonExistingId_throwsException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> bookService.updateBook(99L, new Book()));
    }

    @Test
    void deleteBook_callsRepositoryDeleteById() {
        bookService.deleteBook(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    void getBooksByAuthor_returnsMatchingBooks() {
        List<Book> books = List.of(
                new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10)
        );
        when(bookRepository.findByAuthor("Robert Martin")).thenReturn(books);

        List<Book> result = bookService.getBooksByAuthor("Robert Martin");

        assertEquals(1, result.size());
        assertEquals("Robert Martin", result.get(0).getAuthor());
    }
}
