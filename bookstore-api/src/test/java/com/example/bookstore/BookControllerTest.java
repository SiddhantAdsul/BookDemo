package com.example.bookstore;

import com.example.bookstore.controller.BookController;
import com.example.bookstore.entity.Book;
import com.example.bookstore.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllBooks_returnsOkWithBooks() throws Exception {
        List<Book> books = List.of(
                new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10)
        );
        when(bookService.getAllBooks()).thenReturn(books);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[0].author").value("Robert Martin"));
    }

    @Test
    void getBookById_existingId_returnsBook() throws Exception {
        Book book = new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10);
        when(bookService.getBookById(1L)).thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getBookById_nonExistingId_returnsNotFound() throws Exception {
        when(bookService.getBookById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBook_returnsCreatedWithBook() throws Exception {
        Book book = new Book(null, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10);
        Book saved = new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10);
        when(bookService.createBook(any(Book.class))).thenReturn(saved);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Clean Code"));
    }

    @Test
    void updateBook_existingId_returnsUpdatedBook() throws Exception {
        Book updated = new Book(1L, "Updated Title", "Updated Author", "978-0132350884", 40.00, 8);
        when(bookService.updateBook(eq(1L), any(Book.class))).thenReturn(updated);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));
    }

    @Test
    void updateBook_nonExistingId_returnsNotFound() throws Exception {
        when(bookService.updateBook(eq(99L), any(Book.class)))
                .thenThrow(new RuntimeException("Book not found"));

        mockMvc.perform(put("/api/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new Book())))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getBooksByAuthor_returnsMatchingBooks() throws Exception {
        List<Book> books = List.of(
                new Book(1L, "Clean Code", "Robert Martin", "978-0132350884", 35.99, 10)
        );
        when(bookService.getBooksByAuthor("Robert Martin")).thenReturn(books);

        mockMvc.perform(get("/api/books/author/Robert Martin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("Robert Martin"));
    }
}
