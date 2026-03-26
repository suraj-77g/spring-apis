package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class BookRepository {

    private final JdbcTemplate jdbcTemplate;

    public BookRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        initTable();
    }

    private void initTable() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS books (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "author TEXT, " +
                "category TEXT, " +
                "isbn TEXT)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_category_id ON books(category, id)");
    }

    public List<Book> findByIdGreaterThanOrderByIdAsc(Long id, int limit) {
        String sql = "SELECT * FROM books WHERE id > ? ORDER BY id ASC LIMIT ?";
        return jdbcTemplate.query(sql, new BookRowMapper(), id, limit);
    }

    public List<Book> findByCategoryAndIdGreaterThanOrderByIdAsc(String category, Long id, int limit) {
        String sql = "SELECT * FROM books WHERE category = ? AND id > ? ORDER BY id ASC LIMIT ?";
        return jdbcTemplate.query(sql, new BookRowMapper(), category, id, limit);
    }

    public void saveAll(List<Book> books) {
        String sql = "INSERT INTO books (title, author, category, isbn) VALUES (?, ?, ?, ?)";
        jdbcTemplate.batchUpdate(sql, books, books.size(), (ps, book) -> {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getCategory());
            ps.setString(4, book.getIsbn());
        });
    }

    public long count() {
        Long count = jdbcTemplate.queryForObject("SELECT count(*) FROM books", Long.class);
        return count != null ? count : 0L;
    }

    private static class BookRowMapper implements RowMapper<Book> {
        @Override
        public Book mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Book(
                    rs.getLong("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getString("isbn")
            );
        }
    }
}
