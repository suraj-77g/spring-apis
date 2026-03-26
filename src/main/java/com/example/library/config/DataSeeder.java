package com.example.library.config;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private final BookRepository bookRepository;
    private static final String[] CATEGORIES = {"Sci-Fi", "Fantasy", "Mystery", "Biography", "History", "Technology"};

    public DataSeeder(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (bookRepository.count() == 0) {
            log.info("Seeding database with initial books...");
            Random random = new Random();
            List<Book> books = new ArrayList<>();
            
            for (int i = 1; i <= 1000; i++) {
                books.add(Book.builder()
                        .title("Book Title " + i)
                        .author("Author " + (i % 50))
                        .category(CATEGORIES[random.nextInt(CATEGORIES.length)])
                        .isbn("ISBN-" + String.format("%06d", i))
                        .build());
                
                if (i % 100 == 0) {
                    bookRepository.saveAll(books);
                    books.clear();
                    log.info("Saved {} books...", i);
                }
            }
            log.info("Database seeding complete.");
        }
    }
}
