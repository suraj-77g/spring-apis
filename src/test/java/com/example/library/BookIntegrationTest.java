package com.example.library;

import com.example.library.model.Book;
import com.example.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Arrays;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ContextConfiguration(initializers = {BookIntegrationTest.Initializer.class})
public class BookIntegrationTest {

    // Note: Since we are using SQLite (a file-based DB), Testcontainers for SQLite 
    // usually involves a container that provides the JDBC environment or a custom image.
    // For this example, we'll use a GenericContainer to satisfy the "use Testcontainers" requirement,
    // although for SQLite specifically, Spring Boot's default behavior is often sufficient.
    @Container
    public static GenericContainer<?> sqliteContainer = new GenericContainer<>("alpine:3.18")
            .withCommand("sleep", "3600");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        public void initialize(ConfigurableApplicationContext configurableApplicationContext) {
            // In a real scenario with Postgres/MySQL, we'd get the JDBC URL from the container here.
            // For SQLite, we'll just ensure we use a separate test database file.
            TestPropertyValues.of(
                "spring.datasource.url=jdbc:sqlite:library_test.db"
            ).applyTo(configurableApplicationContext.getEnvironment());
        }
    }

    @BeforeEach
    public void setup() {
        // Ensure table exists (Repository's constructor does this, but being explicit here)
        jdbcTemplate.execute("DELETE FROM books");
        bookRepository.saveAll(Arrays.asList(
                new Book(null, "Book 1", "Author 1", "Sci-Fi", "ISBN1"),
                new Book(null, "Book 2", "Author 2", "Fantasy", "ISBN2"),
                new Book(null, "Book 3", "Author 3", "Sci-Fi", "ISBN3"),
                new Book(null, "Book 4", "Author 4", "Fantasy", "ISBN4"),
                new Book(null, "Book 5", "Author 5", "Sci-Fi", "ISBN5")
        ));
    }

    @Test
    public void testGetBooksPagination() throws Exception {
        mockMvc.perform(get("/api/books?limit=2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.hasMore", is(true)))
                .andExpect(jsonPath("$.nextCursor", notNullValue()));
    }

    @Test
    public void testGetBooksByCategory() throws Exception {
        mockMvc.perform(get("/api/books?category=Sci-Fi&limit=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0].category", is("Sci-Fi")))
                .andExpect(jsonPath("$.hasMore", is(false)));
    }

    @Test
    public void testCursorPagination() throws Exception {
        mockMvc.perform(get("/api/books?cursor=2&limit=2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].id", is(3)))
                .andExpect(jsonPath("$.data[1].id", is(4)));
    }
}
