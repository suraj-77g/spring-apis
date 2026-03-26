package com.example.library.model;

public class Book {
    private Long id;
    private String title;
    private String author;
    private String category;
    private String isbn;

    public Book() {}

    public Book(Long id, String title, String author, String category, String isbn) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isbn = isbn;
    }

    public static BookBuilder builder() {
        return new BookBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public static class BookBuilder {
        private Long id;
        private String title;
        private String author;
        private String category;
        private String isbn;

        public BookBuilder id(Long id) { this.id = id; return this; }
        public BookBuilder title(String title) { this.title = title; return this; }
        public BookBuilder author(String author) { this.author = author; return this; }
        public BookBuilder category(String category) { this.category = category; return this; }
        public BookBuilder isbn(String isbn) { this.isbn = isbn; return this; }

        public Book build() {
            return new Book(id, title, author, category, isbn);
        }
    }
}
