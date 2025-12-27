package com.library.console;

import com.library.model.Book;
import com.library.model.Transaction;
import com.library.model.User;
import com.library.service.LibraryService;
import com.library.util.DatabaseConnection;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class ConsoleApp {
    private final LibraryService libraryService;
    private final Scanner scanner;
    private User currentUser;
    
    public ConsoleApp() {
        this.libraryService = new LibraryService();
        this.scanner = new Scanner(System.in);
    }
    
    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        app.start();
    }
    
    public void start() {
        try {
            if (!DatabaseConnection.testConnection()) {
                System.err.println("Failed to connect to database. Please check your database configuration.");
                return;
            }
            
            System.out.println("=== Library Management System ===");
            System.out.println("Welcome to the Library Management System!");
            
            while (true) {
                if (currentUser == null) {
                    showLoginMenu();
                } else {
                    showMainMenu();
                }
            }
        } catch (Exception e) {
            System.err.println("Application error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection();
        }
    }
    
    private void showLoginMenu() {
        System.out.println("\n=== Login Menu ===");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    login();
                    break;
                case 2:
                    register();
                    break;
                case 3:
                    System.out.println("Thank you for using Library Management System!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    
    private void login() {
        System.out.println("\n=== Login ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        
        try {
            currentUser = libraryService.authenticateUser(username, password);
            System.out.println("Login successful! Welcome, " + currentUser.getFullName() + "!");
        } catch (IllegalArgumentException e) {
            System.err.println("Login failed: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    private void register() {
        System.out.println("\n=== Register ===");
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine();
            
            System.out.print("Password: ");
            String password = scanner.nextLine();
            
            System.out.print("Full Name: ");
            String fullName = scanner.nextLine();
            
            System.out.print("Email: ");
            String email = scanner.nextLine();
            
            System.out.print("Phone (optional): ");
            String phone = scanner.nextLine();
            
            System.out.print("Address (optional): ");
            String address = scanner.nextLine();
            
            User user = new User(username, password, fullName, email, User.UserType.MEMBER);
            user.setPhone(phone.isEmpty() ? null : phone);
            user.setAddress(address.isEmpty() ? null : address);
            
            if (libraryService.registerUser(user)) {
                System.out.println("Registration successful! You can now login.");
            } else {
                System.out.println("Registration failed. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Registration failed: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    private void showMainMenu() {
        System.out.println("\n=== Main Menu ===");
        System.out.println("Logged in as: " + currentUser.getFullName() + " (" + currentUser.getUserType() + ")");
        
        if (currentUser.isAdmin() || currentUser.isLibrarian()) {
            System.out.println("1. Book Management");
            System.out.println("2. User Management");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. View Transactions");
            System.out.println("6. View Overdue Books");
            System.out.println("7. Search Books");
            System.out.println("8. My Profile");
        } else {
            System.out.println("1. Search Books");
            System.out.println("2. View Available Books");
            System.out.println("3. My Transactions");
            System.out.println("4. My Profile");
        }
        
        System.out.println("0. Logout");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            if (currentUser.isAdmin() || currentUser.isLibrarian()) {
                handleAdminMenu(choice);
            } else {
                handleMemberMenu(choice);
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    
    private void handleAdminMenu(int choice) {
        try {
            switch (choice) {
                case 1:
                    bookManagement();
                    break;
                case 2:
                    userManagement();
                    break;
                case 3:
                    issueBook();
                    break;
                case 4:
                    returnBook();
                    break;
                case 5:
                    viewTransactions();
                    break;
                case 6:
                    viewOverdueBooks();
                    break;
                case 7:
                    searchBooks();
                    break;
                case 8:
                    viewProfile();
                    break;
                case 0:
                    logout();
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void handleMemberMenu(int choice) {
        try {
            switch (choice) {
                case 1:
                    searchBooks();
                    break;
                case 2:
                    viewAvailableBooks();
                    break;
                case 3:
                    viewMyTransactions();
                    break;
                case 4:
                    viewProfile();
                    break;
                case 0:
                    logout();
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (Exception e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
    
    private void bookManagement() {
        System.out.println("\n=== Book Management ===");
        System.out.println("1. Add New Book");
        System.out.println("2. Update Book");
        System.out.println("3. Delete Book");
        System.out.println("4. View All Books");
        System.out.println("0. Back");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    updateBook();
                    break;
                case 3:
                    deleteBook();
                    break;
                case 4:
                    viewAllBooks();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    
    private void addBook() {
        System.out.println("\n=== Add New Book ===");
        try {
            System.out.print("Title: ");
            String title = scanner.nextLine();
            
            System.out.print("Author: ");
            String author = scanner.nextLine();
            
            System.out.print("ISBN: ");
            String isbn = scanner.nextLine();
            
            System.out.print("Genre: ");
            String genre = scanner.nextLine();
            
            System.out.print("Publication Year: ");
            int year = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Total Copies: ");
            int copies = Integer.parseInt(scanner.nextLine());
            
            Book book = new Book(title, author, isbn, genre, year, copies);
            
            if (libraryService.addBook(book, currentUser)) {
                System.out.println("Book added successfully!");
            } else {
                System.out.println("Failed to add book.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers for year and copies.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void updateBook() {
        System.out.println("\n=== Update Book ===");
        try {
            System.out.print("Enter Book ID: ");
            int bookId = Integer.parseInt(scanner.nextLine());
            
            Book book = libraryService.getBookById(bookId);
            if (book == null) {
                System.out.println("Book not found.");
                return;
            }
            
            System.out.println("Current Book Details:");
            System.out.println(book);
            
            System.out.print("New Title (leave blank to keep current): ");
            String title = scanner.nextLine();
            if (!title.isEmpty()) book.setTitle(title);
            
            System.out.print("New Author (leave blank to keep current): ");
            String author = scanner.nextLine();
            if (!author.isEmpty()) book.setAuthor(author);
            
            System.out.print("New Genre (leave blank to keep current): ");
            String genre = scanner.nextLine();
            if (!genre.isEmpty()) book.setGenre(genre);
            
            System.out.print("New Publication Year (leave blank to keep current): ");
            String yearStr = scanner.nextLine();
            if (!yearStr.isEmpty()) book.setPublicationYear(Integer.parseInt(yearStr));
            
            System.out.print("New Total Copies (leave blank to keep current): ");
            String copiesStr = scanner.nextLine();
            if (!copiesStr.isEmpty()) book.setTotalCopies(Integer.parseInt(copiesStr));
            
            if (libraryService.updateBook(book, currentUser)) {
                System.out.println("Book updated successfully!");
            } else {
                System.out.println("Failed to update book.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid numbers.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void deleteBook() {
        System.out.println("\n=== Delete Book ===");
        try {
            System.out.print("Enter Book ID: ");
            int bookId = Integer.parseInt(scanner.nextLine());
            
            Book book = libraryService.getBookById(bookId);
            if (book == null) {
                System.out.println("Book not found.");
                return;
            }
            
            System.out.println("Book to delete:");
            System.out.println(book);
            
            System.out.print("Are you sure you want to delete this book? (y/N): ");
            String confirm = scanner.nextLine();
            
            if (confirm.equalsIgnoreCase("y")) {
                if (libraryService.deleteBook(bookId, currentUser)) {
                    System.out.println("Book deleted successfully!");
                } else {
                    System.out.println("Failed to delete book.");
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid Book ID.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void viewAllBooks() {
        System.out.println("\n=== All Books ===");
        try {
            List<Book> books = libraryService.getAllBooks();
            if (books.isEmpty()) {
                System.out.println("No books found.");
            } else {
                System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s%n", 
                    "ID", "Title", "Author", "ISBN", "Total", "Available");
                System.out.println("-".repeat(90));
                
                for (Book book : books) {
                    System.out.printf("%-5d %-30s %-20s %-15s %-10d %-10d%n",
                        book.getBookId(), book.getTitle(), book.getAuthor(), 
                        book.getIsbn(), book.getTotalCopies(), book.getAvailableCopies());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving books: " + e.getMessage());
        }
    }
    
    private void searchBooks() {
        System.out.println("\n=== Search Books ===");
        System.out.print("Enter search term (title, author, ISBN, or genre): ");
        String searchTerm = scanner.nextLine();
        
        try {
            List<Book> books = libraryService.searchBooks(searchTerm);
            if (books.isEmpty()) {
                System.out.println("No books found matching your search.");
            } else {
                System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s%n", 
                    "ID", "Title", "Author", "ISBN", "Total", "Available");
                System.out.println("-".repeat(90));
                
                for (Book book : books) {
                    System.out.printf("%-5d %-30s %-20s %-15s %-10d %-10d%n",
                        book.getBookId(), book.getTitle(), book.getAuthor(), 
                        book.getIsbn(), book.getTotalCopies(), book.getAvailableCopies());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching books: " + e.getMessage());
        }
    }
    
    private void viewAvailableBooks() {
        System.out.println("\n=== Available Books ===");
        try {
            List<Book> books = libraryService.getAvailableBooks();
            if (books.isEmpty()) {
                System.out.println("No books available at the moment.");
            } else {
                System.out.printf("%-5s %-30s %-20s %-15s %-10s %-10s%n", 
                    "ID", "Title", "Author", "ISBN", "Total", "Available");
                System.out.println("-".repeat(90));
                
                for (Book book : books) {
                    System.out.printf("%-5d %-30s %-20s %-15s %-10d %-10d%n",
                        book.getBookId(), book.getTitle(), book.getAuthor(), 
                        book.getIsbn(), book.getTotalCopies(), book.getAvailableCopies());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving available books: " + e.getMessage());
        }
    }
    
    private void issueBook() {
        System.out.println("\n=== Issue Book ===");
        try {
            System.out.print("Enter Book ID: ");
            int bookId = Integer.parseInt(scanner.nextLine());
            
            System.out.print("Enter User ID: ");
            int userId = Integer.parseInt(scanner.nextLine());
            
            if (libraryService.issueBook(bookId, userId, currentUser)) {
                System.out.println("Book issued successfully!");
            } else {
                System.out.println("Failed to issue book.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter valid IDs.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void returnBook() {
        System.out.println("\n=== Return Book ===");
        try {
            System.out.print("Enter Transaction ID: ");
            int transactionId = Integer.parseInt(scanner.nextLine());
            
            if (libraryService.returnBook(transactionId, currentUser)) {
                System.out.println("Book returned successfully!");
            } else {
                System.out.println("Failed to return book.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid Transaction ID.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void viewTransactions() {
        System.out.println("\n=== All Transactions ===");
        try {
            List<Transaction> transactions = libraryService.getAllTransactions();
            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
            } else {
                System.out.printf("%-10s %-8s %-8s %-12s %-12s %-12s %-10s%n", 
                    "Trans ID", "Book ID", "User ID", "Issue Date", "Due Date", "Return Date", "Status");
                System.out.println("-".repeat(80));
                
                for (Transaction transaction : transactions) {
                    System.out.printf("%-10d %-8d %-8d %-12s %-12s %-12s %-10s%n",
                        transaction.getTransactionId(), transaction.getBookId(), transaction.getUserId(),
                        transaction.getIssueDate(), transaction.getDueDate(), 
                        transaction.getReturnDate() != null ? transaction.getReturnDate() : "N/A",
                        transaction.getStatus());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transactions: " + e.getMessage());
        }
    }
    
    private void viewMyTransactions() {
        System.out.println("\n=== My Transactions ===");
        try {
            List<Transaction> transactions = libraryService.getUserTransactions(currentUser.getUserId());
            if (transactions.isEmpty()) {
                System.out.println("You have no transactions.");
            } else {
                System.out.printf("%-10s %-8s %-12s %-12s %-12s %-10s%n", 
                    "Trans ID", "Book ID", "Issue Date", "Due Date", "Return Date", "Status");
                System.out.println("-".repeat(70));
                
                for (Transaction transaction : transactions) {
                    System.out.printf("%-10d %-8d %-12s %-12s %-12s %-10s%n",
                        transaction.getTransactionId(), transaction.getBookId(),
                        transaction.getIssueDate(), transaction.getDueDate(), 
                        transaction.getReturnDate() != null ? transaction.getReturnDate() : "N/A",
                        transaction.getStatus());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving transactions: " + e.getMessage());
        }
    }
    
    private void viewOverdueBooks() {
        System.out.println("\n=== Overdue Books ===");
        try {
            List<Transaction> overdueTransactions = libraryService.getOverdueTransactions();
            if (overdueTransactions.isEmpty()) {
                System.out.println("No overdue books.");
            } else {
                System.out.printf("%-10s %-8s %-8s %-12s %-12s %-10s%n", 
                    "Trans ID", "Book ID", "User ID", "Issue Date", "Due Date", "Fine");
                System.out.println("-".repeat(70));
                
                for (Transaction transaction : overdueTransactions) {
                    System.out.printf("%-10d %-8d %-8d %-12s %-12s $%-8.2f%n",
                        transaction.getTransactionId(), transaction.getBookId(), transaction.getUserId(),
                        transaction.getIssueDate(), transaction.getDueDate(), transaction.getFineAmount());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving overdue books: " + e.getMessage());
        }
    }
    
    private void userManagement() {
        System.out.println("\n=== User Management ===");
        System.out.println("1. View All Users");
        System.out.println("2. Search Users");
        System.out.println("3. Update User");
        System.out.println("4. Delete User");
        System.out.println("0. Back");
        System.out.print("Enter your choice: ");
        
        try {
            int choice = Integer.parseInt(scanner.nextLine());
            
            switch (choice) {
                case 1:
                    viewAllUsers();
                    break;
                case 2:
                    searchUsers();
                    break;
                case 3:
                    updateUser();
                    break;
                case 4:
                    deleteUser();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    
    private void viewAllUsers() {
        System.out.println("\n=== All Users ===");
        try {
            List<User> users = libraryService.getAllUsers();
            if (users.isEmpty()) {
                System.out.println("No users found.");
            } else {
                System.out.printf("%-5s %-15s %-25s %-25s %-10s%n", 
                    "ID", "Username", "Full Name", "Email", "Type");
                System.out.println("-".repeat(85));
                
                for (User user : users) {
                    System.out.printf("%-5d %-15s %-25s %-25s %-10s%n",
                        user.getUserId(), user.getUsername(), user.getFullName(), 
                        user.getEmail(), user.getUserType());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving users: " + e.getMessage());
        }
    }
    
    private void searchUsers() {
        System.out.println("\n=== Search Users ===");
        System.out.print("Enter search term (name, username, or email): ");
        String searchTerm = scanner.nextLine();
        
        try {
            List<User> users = libraryService.searchUsers(searchTerm);
            if (users.isEmpty()) {
                System.out.println("No users found matching your search.");
            } else {
                System.out.printf("%-5s %-15s %-25s %-25s %-10s%n", 
                    "ID", "Username", "Full Name", "Email", "Type");
                System.out.println("-".repeat(85));
                
                for (User user : users) {
                    System.out.printf("%-5d %-15s %-25s %-25s %-10s%n",
                        user.getUserId(), user.getUsername(), user.getFullName(), 
                        user.getEmail(), user.getUserType());
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching users: " + e.getMessage());
        }
    }
    
    private void updateUser() {
        System.out.println("\n=== Update User ===");
        try {
            System.out.print("Enter User ID: ");
            int userId = Integer.parseInt(scanner.nextLine());
            
            List<User> allUsers = libraryService.getAllUsers();
            User user = allUsers.stream()
                .filter(u -> u.getUserId() == userId)
                .findFirst()
                .orElse(null);
            
            if (user == null) {
                System.out.println("User not found.");
                return;
            }
            
            System.out.println("Current User Details:");
            System.out.println(user);
            
            System.out.print("New Full Name (leave blank to keep current): ");
            String fullName = scanner.nextLine();
            if (!fullName.isEmpty()) user.setFullName(fullName);
            
            System.out.print("New Email (leave blank to keep current): ");
            String email = scanner.nextLine();
            if (!email.isEmpty()) user.setEmail(email);
            
            System.out.print("New Phone (leave blank to keep current): ");
            String phone = scanner.nextLine();
            if (!phone.isEmpty()) user.setPhone(phone);
            
            System.out.print("New Address (leave blank to keep current): ");
            String address = scanner.nextLine();
            if (!address.isEmpty()) user.setAddress(address);
            
            if (libraryService.updateUser(user, currentUser)) {
                System.out.println("User updated successfully!");
            } else {
                System.out.println("Failed to update user.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid User ID.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void deleteUser() {
        System.out.println("\n=== Delete User ===");
        try {
            System.out.print("Enter User ID: ");
            int userId = Integer.parseInt(scanner.nextLine());
            
            List<User> allUsers = libraryService.getAllUsers();
            User user = allUsers.stream()
                .filter(u -> u.getUserId() == userId)
                .findFirst()
                .orElse(null);
            
            if (user == null) {
                System.out.println("User not found.");
                return;
            }
            
            System.out.println("User to delete:");
            System.out.println(user);
            
            System.out.print("Are you sure you want to delete this user? (y/N): ");
            String confirm = scanner.nextLine();
            
            if (confirm.equalsIgnoreCase("y")) {
                if (libraryService.deleteUser(userId, currentUser)) {
                    System.out.println("User deleted successfully!");
                } else {
                    System.out.println("Failed to delete user.");
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid User ID.");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
    
    private void viewProfile() {
        System.out.println("\n=== My Profile ===");
        System.out.println("User ID: " + currentUser.getUserId());
        System.out.println("Username: " + currentUser.getUsername());
        System.out.println("Full Name: " + currentUser.getFullName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Phone: " + (currentUser.getPhone() != null ? currentUser.getPhone() : "Not provided"));
        System.out.println("Address: " + (currentUser.getAddress() != null ? currentUser.getAddress() : "Not provided"));
        System.out.println("User Type: " + currentUser.getUserType());
    }
    
    private void logout() {
        System.out.println("Logging out...");
        currentUser = null;
        System.out.println("Logged out successfully!");
    }
}
