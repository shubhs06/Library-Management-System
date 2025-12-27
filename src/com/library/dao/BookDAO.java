package com.library.dao;

import com.library.model.Book;
import com.library.util.DatabaseConnection;
import com.library.util.ValidationUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {
    
    public boolean addBook(Book book) throws SQLException {
        if (!ValidationUtil.isValidTitle(book.getTitle()) || 
            !ValidationUtil.isValidName(book.getAuthor()) ||
            !ValidationUtil.isValidISBN(book.getIsbn()) ||
            !ValidationUtil.isValidYear(book.getPublicationYear()) ||
            !ValidationUtil.isValidCopies(book.getTotalCopies())) {
            throw new IllegalArgumentException("Invalid book data");
        }
        
        String sql = "INSERT INTO books (title, author, isbn, genre, publication_year, total_copies, available_copies) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, ValidationUtil.sanitizeString(book.getTitle()));
            pstmt.setString(2, ValidationUtil.sanitizeString(book.getAuthor()));
            pstmt.setString(3, book.getIsbn());
            pstmt.setString(4, book.getGenre() != null ? ValidationUtil.sanitizeString(book.getGenre()) : null);
            pstmt.setInt(5, book.getPublicationYear());
            pstmt.setInt(6, book.getTotalCopies());
            pstmt.setInt(7, book.getAvailableCopies());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        book.setBookId(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        }
    }
    
    public Book getBookById(int bookId) throws SQLException {
        String sql = "SELECT * FROM books WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractBookFromResultSet(rs);
                }
            }
        }
        return null;
    }
    
    public Book getBookByISBN(String isbn) throws SQLException {
        String sql = "SELECT * FROM books WHERE isbn = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, isbn);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractBookFromResultSet(rs);
                }
            }
        }
        return null;
    }
    
    public List<Book> getAllBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
        }
        return books;
    }
    
    public List<Book> searchBooks(String searchTerm) throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? OR genre LIKE ? ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    books.add(extractBookFromResultSet(rs));
                }
            }
        }
        return books;
    }
    
    public List<Book> getAvailableBooks() throws SQLException {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE available_copies > 0 ORDER BY title";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                books.add(extractBookFromResultSet(rs));
            }
        }
        return books;
    }
    
    public boolean updateBook(Book book) throws SQLException {
        if (!ValidationUtil.isValidTitle(book.getTitle()) || 
            !ValidationUtil.isValidName(book.getAuthor()) ||
            !ValidationUtil.isValidYear(book.getPublicationYear()) ||
            !ValidationUtil.isValidCopies(book.getTotalCopies())) {
            throw new IllegalArgumentException("Invalid book data");
        }
        
        String sql = "UPDATE books SET title = ?, author = ?, genre = ?, publication_year = ?, total_copies = ?, available_copies = ? WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, ValidationUtil.sanitizeString(book.getTitle()));
            pstmt.setString(2, ValidationUtil.sanitizeString(book.getAuthor()));
            pstmt.setString(3, book.getGenre() != null ? ValidationUtil.sanitizeString(book.getGenre()) : null);
            pstmt.setInt(4, book.getPublicationYear());
            pstmt.setInt(5, book.getTotalCopies());
            pstmt.setInt(6, book.getAvailableCopies());
            pstmt.setInt(7, book.getBookId());
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public boolean deleteBook(int bookId) throws SQLException {
        String sql = "DELETE FROM books WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateAvailableCopies(int bookId, int newAvailableCopies) throws SQLException {
        String sql = "UPDATE books SET available_copies = ? WHERE book_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, newAvailableCopies);
            pstmt.setInt(2, bookId);
            
            return pstmt.executeUpdate() > 0;
        }
    }
    
    public boolean isISBNExists(String isbn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE isbn = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, isbn);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    
    private Book extractBookFromResultSet(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setBookId(rs.getInt("book_id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setIsbn(rs.getString("isbn"));
        book.setGenre(rs.getString("genre"));
        book.setPublicationYear(rs.getInt("publication_year"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        
        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            book.setCreatedAt(createdTs.toLocalDateTime().toLocalDate());
        }
        
        Timestamp updatedTs = rs.getTimestamp("updated_at");
        if (updatedTs != null) {
            book.setUpdatedAt(updatedTs.toLocalDateTime().toLocalDate());
        }
        
        return book;
    }
}
