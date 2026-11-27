package kz.iitu.springlab.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {

    private BookRepository repository;
    private BookService service;

    @BeforeEach
    void setUp() {
        repository = mock(BookRepository.class);
        service = new BookService(repository);
    }

    @Test
    void shouldReturnAllBooks() {
        Book book = new Book(
                1L, "Effective Java", "Joshua Bloch", 2018
        );

        when(repository.findAll()).thenReturn(List.of(book));

        List<Book> result = service.findAll(null);

        assertEquals(1, result.size());
        assertEquals(book, result.get(0));

        verify(repository).findAll();
    }

    @Test
    void shouldFilterBooksByAuthor() {
        Book first = new Book(
                1L, "Effective Java", "Joshua Bloch", 2018
        );

        Book second = new Book(
                2L, "Clean Code", "Robert Martin", 2008
        );

        when(repository.findAll())
                .thenReturn(List.of(first, second));

        List<Book> result = service.findAll("BLOCH");

        assertEquals(1, result.size());
        assertEquals(first, result.get(0));
    }

    @Test
    void shouldFindBookById() {
        Book book = new Book(
                1L, "Effective Java", "Joshua Bloch", 2018
        );

        when(repository.findById(1L))
                .thenReturn(Optional.of(book));

        assertEquals(Optional.of(book), service.findById(1L));
    }

    @Test
    void shouldReturnEmptyWhenBookNotFound() {
        when(repository.findById(999L))
                .thenReturn(Optional.empty());

        assertTrue(service.findById(999L).isEmpty());
    }
}
