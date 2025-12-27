package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.TransactionDAO;
import com.library.dao.UserDAO;
import com.library.model.Book;
import com.library.model.Transaction;
import com.library.model.User;
import com.library.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class LibraryService {
    private final BookDAO bookDAO;
    private final UserDAO userDAO;
    private final TransactionDAO transactionDAO;
    
    private static final int MAX_BOOKS_PER_MEMBER = 5;
    private static final int LOAN_PERIOD_DAYS = 14;
    private static final BigDecimal FINE_PER_DAY = BigDecimal.valueOf(2.00);
    
    public LibraryService() {
        this.bookDAO = new BookDAO();
        this.userDAO = new UserDAO();
        this.transactionDAO = new TransactionDAO();
    }
    
    public User authenticateUser(String username, String password) throws SQLException {
        if (!ValidationUtil.isValidUsername(username) || !ValidationUtil.isNotEmpty(password)) {
            throw new IllegalArgumentException("Invalid username or password");
        }
        
        User user = userDAO.authenticateUser(username, password);
        if (user == null) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        return user;
    }
    
    public boolean registerUser(User user) throws SQLException {
        if (userDAO.isUsernameExists(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        if (userDAO.isEmailExists(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        return userDAO.addUser(user);
    }
    
    public boolean addBook(Book book, User currentUser) throws SQLException {
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            throw new IllegalArgumentException("Only admin and librarian can add books");
        }
        
        if (bookDAO.isISBNExists(book.getIsbn())) {
            throw new IllegalArgumentException("Book with this ISBN already exists");
        }
        
        return bookDAO.addBook(book);
    }
    
    public boolean updateBook(Book book, User currentUser) throws SQLException {
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            throw new IllegalArgumentException("Only admin and librarian can update books");
        }
        
        Book existingBook = bookDAO.getBookById(book.getBookId());
        if (existingBook == null) {
            throw new IllegalArgumentException("Book not found");
        }
        
        if (!existingBook.getIsbn().equals(book.getIsbn()) && bookDAO.isISBNExists(book.getIsbn())) {
            throw new IllegalArgumentException("Book with this ISBN already exists");
        }
        
        return bookDAO.updateBook(book);
    }
    
    public boolean deleteBook(int bookId, User currentUser) throws SQLException {
        if (!currentUser.isAdmin()) {
            throw new IllegalArgumentException("Only admin can delete books");
        }
        
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        
        List<Transaction> activeTransactions = transactionDAO.getTransactionsByBookId(bookId);
        boolean hasActiveTransactions = activeTransactions.stream()
            .anyMatch(Transaction::isIssued);
        
        if (hasActiveTransactions) {
            throw new IllegalArgumentException("Cannot delete book with active transactions");
        }
        
        return bookDAO.deleteBook(bookId);
    }
    
    public Book getBookById(int bookId) throws SQLException {
        return bookDAO.getBookById(bookId);
    }
    
    public Book getBookByISBN(String isbn) throws SQLException {
        return bookDAO.getBookByISBN(isbn);
    }
    
    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }
    
    public List<Book> searchBooks(String searchTerm) throws SQLException {
        if (!ValidationUtil.isNotEmpty(searchTerm)) {
            return getAllBooks();
        }
        return bookDAO.searchBooks(searchTerm);
    }
    
    public List<Book> getAvailableBooks() throws SQLException {
        return bookDAO.getAvailableBooks();
    }
    
    public boolean issueBook(int bookId, int userId, User currentUser) throws SQLException {
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            throw new IllegalArgumentException("Only admin and librarian can issue books");
        }
        
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        
        if (!book.isAvailable()) {
            throw new IllegalArgumentException("Book is not available");
        }
        
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        int activeTransactionsCount = transactionDAO.getActiveTransactionsCountForUser(userId);
        if (activeTransactionsCount >= MAX_BOOKS_PER_MEMBER) {
            throw new IllegalArgumentException("User has reached maximum book limit");
        }
        
        if (transactionDAO.isBookIssuedToUser(bookId, userId)) {
            throw new IllegalArgumentException("User already has this book issued");
        }
        
        LocalDate issueDate = LocalDate.now();
        LocalDate dueDate = issueDate.plusDays(LOAN_PERIOD_DAYS);
        
        Transaction transaction = new Transaction(bookId, userId, issueDate, dueDate);
        
        if (transactionDAO.issueBook(transaction)) {
            int newAvailableCopies = book.getAvailableCopies() - 1;
            return bookDAO.updateAvailableCopies(bookId, newAvailableCopies);
        }
        
        return false;
    }
    
    public boolean returnBook(int transactionId, User currentUser) throws SQLException {
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            throw new IllegalArgumentException("Only admin and librarian can return books");
        }
        
        Transaction transaction = transactionDAO.getTransactionById(transactionId);
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction not found");
        }
        
        if (!transaction.isIssued()) {
            throw new IllegalArgumentException("Book is already returned");
        }
        
        LocalDate returnDate = LocalDate.now();
        BigDecimal fineAmount = calculateFine(transaction.getDueDate(), returnDate);
        
        if (transactionDAO.returnBook(transactionId, returnDate, fineAmount)) {
            Book book = bookDAO.getBookById(transaction.getBookId());
            int newAvailableCopies = book.getAvailableCopies() + 1;
            return bookDAO.updateAvailableCopies(transaction.getBookId(), newAvailableCopies);
        }
        
        return false;
    }
    
    public List<Transaction> getUserTransactions(int userId) throws SQLException {
        return transactionDAO.getTransactionsByUserId(userId);
    }
    
    public List<Transaction> getBookTransactions(int bookId) throws SQLException {
        return transactionDAO.getTransactionsByBookId(bookId);
    }
    
    public List<Transaction> getActiveTransactions() throws SQLException {
        return transactionDAO.getActiveTransactions();
    }
    
    public List<Transaction> getOverdueTransactions() throws SQLException {
        return transactionDAO.getOverdueTransactions();
    }
    
    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.getAllTransactions();
    }
    
    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }
    
    public List<User> searchUsers(String searchTerm) throws SQLException {
        if (!ValidationUtil.isNotEmpty(searchTerm)) {
            return getAllUsers();
        }
        return userDAO.searchUsers(searchTerm);
    }
    
    public boolean updateUser(User user, User currentUser) throws SQLException {
        if (!currentUser.isAdmin() && !currentUser.isLibrarian()) {
            throw new IllegalArgumentException("Only admin and librarian can update users");
        }
        
        User existingUser = userDAO.getUserById(user.getUserId());
        if (existingUser == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        if (!existingUser.getEmail().equals(user.getEmail()) && userDAO.isEmailExists(user.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        return userDAO.updateUser(user);
    }
    
    public boolean deleteUser(int userId, User currentUser) throws SQLException {
        if (!currentUser.isAdmin()) {
            throw new IllegalArgumentException("Only admin can delete users");
        }
        
        User user = userDAO.getUserById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        int activeTransactionsCount = transactionDAO.getActiveTransactionsCountForUser(userId);
        if (activeTransactionsCount > 0) {
            throw new IllegalArgumentException("Cannot delete user with active transactions");
        }
        
        return userDAO.deleteUser(userId);
    }
    
    private BigDecimal calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate.isBefore(dueDate) || returnDate.isEqual(dueDate)) {
            return BigDecimal.ZERO;
        }
        
        long daysOverdue = returnDate.toEpochDay() - dueDate.toEpochDay();
        return FINE_PER_DAY.multiply(BigDecimal.valueOf(daysOverdue));
    }
    
    public BigDecimal calculateFineForTransaction(int transactionId) throws SQLException {
        Transaction transaction = transactionDAO.getTransactionById(transactionId);
        if (transaction == null || !transaction.isIssued()) {
            return BigDecimal.ZERO;
        }
        
        return calculateFine(transaction.getDueDate(), LocalDate.now());
    }
}
