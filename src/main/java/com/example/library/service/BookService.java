package com.example.library.service;

import com.example.library.dto.BookRequest;
import com.example.library.exception.BusinessException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional
    public Book create(BookRequest req) {
        if (bookRepository.existsByIsbn(req.isbn())) {
            throw new BusinessException("A book with this ISBN already exists: " + req.isbn());
        }
        return bookRepository.save(new Book(req.title().trim(), req.author().trim(), req.isbn(), req.totalCopies()));
    }

    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
    }
}
