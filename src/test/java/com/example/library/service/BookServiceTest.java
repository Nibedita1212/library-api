package com.example.library.service;

import com.example.library.dto.BookRequest;
import com.example.library.exception.BusinessException;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void create_savesBookWithAvailableCopiesEqualToTotal() {
        when(bookRepository.existsByIsbn("111")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book result = bookService.create(new BookRequest(" Dune ", "Frank Herbert", "111", 3));

        assertEquals("Dune", result.getTitle());
        assertEquals(3, result.getAvailableCopies());
    }

    @Test
    void create_duplicateIsbn_throwsBusinessException() {
        when(bookRepository.existsByIsbn("111")).thenReturn(true);

        assertThrows(BusinessException.class,
                () -> bookService.create(new BookRequest("Dune", "Frank Herbert", "111", 1)));
        verify(bookRepository, never()).save(any());
    }
}
