package kz.iitu.springlab.web;

import kz.iitu.springlab.catalog.Book;
import kz.iitu.springlab.catalog.BookService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BookRestControllerTest {

    private MockMvc mockMvc;
    private BookService service;

    @BeforeEach
    void setUp() {
        service = mock(BookService.class);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new BookRestController(service))
                .build();
    }

    @Test
    void shouldReturn200WhenBooksExist() throws Exception {
        Book book = new Book(
                1L, "Effective Java", "Joshua Bloch", 2018
        );

        when(service.findAll(null))
                .thenReturn(List.of(book));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title")
                        .value("Effective Java"));
    }

    @Test
    void shouldReturn404WhenBookNotFound() throws Exception {
        when(service.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenLimitIsNegative() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("limit", "-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}