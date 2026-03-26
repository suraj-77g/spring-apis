package com.example.library.service;

import com.example.library.dto.PagedResponse;
import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public PagedResponse<Book> getBooks(String category, Long cursor, int limit) {
        Long lastId = (cursor == null) ? -1L : cursor;

        // Fetch limit + 1 to check for hasMore
        List<Book> books;
        if (category == null || category.isEmpty()) {
            books = bookRepository.findByIdGreaterThanOrderByIdAsc(lastId, limit + 1);
        } else {
            books = bookRepository.findByCategoryAndIdGreaterThanOrderByIdAsc(category, lastId, limit + 1);
        }

        boolean hasMore = books.size() > limit;
        List<Book> data = hasMore ? books.subList(0, limit) : books;
        Long nextCursor = data.isEmpty() ? null : data.get(data.size() - 1).getId();

        return new PagedResponse<>(data, nextCursor, hasMore);
    }
}
