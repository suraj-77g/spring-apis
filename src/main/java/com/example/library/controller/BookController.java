package com.example.library.controller;

import com.example.library.dto.PagedResponse;
import com.example.library.model.Book;
import com.example.library.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Library Catalog", description = "Endpoints for managing books with cursor pagination")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "Get a page of books", description = "Query books by category with cursor-based pagination for high performance")
    public PagedResponse<Book> getBooks(
            @Parameter(description = "Category to filter by (optional)") @RequestParam(required = false) String category,
            @Parameter(description = "Last seen ID for cursor pagination (optional)") @RequestParam(required = false) Long cursor,
            @Parameter(description = "Maximum number of items to return") @RequestParam(defaultValue = "20") int limit) {
        
        int resolvedLimit = Math.min(limit, 100);
        return bookService.getBooks(category, cursor, resolvedLimit);
    }
}
