package com.library.gui;

import com.library.model.Book;
import com.library.model.Transaction;
import com.library.model.User;
import com.library.service.LibraryService;
import com.library.util.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class LibraryGUI extends JFrame {
    private final LibraryService libraryService;
    private User currentUser;
    
    private JTabbedPane tabbedPane;
    private JLabel userLabel;
    
    public LibraryGUI() {
        this.libraryService = new LibraryService();
        initializeGUI();
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                if (!DatabaseConnection.testConnection()) {
                    JOptionPane.showMessageDialog(null, 
                        "Failed to connect to database. Please check your database configuration.",
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                LibraryGUI gui = new LibraryGUI();
                gui.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, 
                    "Application error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        });
    }
    
    private void initializeGUI() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        showLoginDialog();
    }
    
    private void showLoginDialog() {
        JDialog loginDialog = new JDialog(this, "Login", true);
        loginDialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JTextField usernameField = new JTextField(15);
        panel.add(usernameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField passwordField = new JPasswordField(15);
        panel.add(passwordField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        panel.add(buttonPanel, gbc);
        
        loginDialog.add(panel, BorderLayout.CENTER);
        
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            
            try {
                currentUser = libraryService.authenticateUser(username, password);
                loginDialog.dispose();
                setupMainGUI();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(loginDialog, 
                    "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(loginDialog, 
                    "Login failed: " + ex.getMessage(),
                    "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        registerButton.addActionListener(e -> showRegisterDialog(loginDialog));
        
        loginDialog.pack();
        loginDialog.setLocationRelativeTo(this);
        loginDialog.setVisible(true);
    }
    
    private void showRegisterDialog(JDialog parent) {
        JDialog registerDialog = new JDialog(parent, "Register", true);
        registerDialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        String[] labels = {"Username:", "Password:", "Full Name:", "Email:", "Phone:", "Address:"};
        JTextField[] fields = new JTextField[labels.length];
        
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i;
            panel.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1;
            
            if (i == 1) {
                fields[i] = new JPasswordField(15);
            } else {
                fields[i] = new JTextField(15);
            }
            panel.add(fields[i], gbc);
        }
        
        gbc.gridx = 0; gbc.gridy = labels.length; gbc.gridwidth = 2;
        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        registerDialog.add(panel, BorderLayout.CENTER);
        
        registerButton.addActionListener(e -> {
            try {
                User user = new User();
                user.setUsername(fields[0].getText());
                user.setPassword(new String(((JPasswordField) fields[1]).getPassword()));
                user.setFullName(fields[2].getText());
                user.setEmail(fields[3].getText());
                user.setPhone(fields[4].getText().isEmpty() ? null : fields[4].getText());
                user.setAddress(fields[5].getText().isEmpty() ? null : fields[5].getText());
                user.setUserType(User.UserType.MEMBER);
                
                if (libraryService.registerUser(user)) {
                    JOptionPane.showMessageDialog(registerDialog, 
                        "Registration successful! You can now login.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    registerDialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(registerDialog, 
                        "Registration failed. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(registerDialog, 
                    "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(registerDialog, 
                    "Registration failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> registerDialog.dispose());
        
        registerDialog.pack();
        registerDialog.setLocationRelativeTo(parent);
        registerDialog.setVisible(true);
    }
    
    private void setupMainGUI() {
        getContentPane().removeAll();
        
        userLabel = new JLabel("Logged in as: " + currentUser.getFullName() + " (" + currentUser.getUserType() + ")");
        userLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        
        tabbedPane = new JTabbedPane();
        
        if (currentUser.isAdmin() || currentUser.isLibrarian()) {
            tabbedPane.addTab("Books", createBooksPanel());
            tabbedPane.addTab("Users", createUsersPanel());
            tabbedPane.addTab("Transactions", createTransactionsPanel());
            tabbedPane.addTab("Issue/Return", createIssueReturnPanel());
        } else {
            tabbedPane.addTab("Search Books", createSearchBooksPanel());
            tabbedPane.addTab("My Transactions", createMyTransactionsPanel());
        }
        
        tabbedPane.addTab("Profile", createProfilePanel());
        
        setLayout(new BorderLayout());
        add(userLabel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        add(logoutButton, BorderLayout.SOUTH);
        
        revalidate();
        repaint();
    }
    
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update Book");
        JButton deleteButton = new JButton("Delete Book");
        JButton refreshButton = new JButton("Refresh");
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        String[] columns = {"ID", "Title", "Author", "ISBN", "Genre", "Year", "Total", "Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        
        loadBooks(model);
        
        addButton.addActionListener(e -> showAddBookDialog(model));
        updateButton.addActionListener(e -> showUpdateBookDialog(table, model));
        deleteButton.addActionListener(e -> deleteBook(table, model));
        refreshButton.addActionListener(e -> loadBooks(model));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel buttonPanel = new JPanel();
        JButton updateButton = new JButton("Update User");
        JButton deleteButton = new JButton("Delete User");
        JButton refreshButton = new JButton("Refresh");
        
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        String[] columns = {"ID", "Username", "Full Name", "Email", "Phone", "Type"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        
        loadUsers(model);
        
        updateButton.addActionListener(e -> showUpdateUserDialog(table, model));
        deleteButton.addActionListener(e -> deleteUser(table, model));
        refreshButton.addActionListener(e -> loadUsers(model));
        
        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Trans ID", "Book ID", "User ID", "Issue Date", "Due Date", "Return Date", "Status", "Fine"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        
        loadTransactions(model);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createIssueReturnPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 10));
        
        JPanel issuePanel = new JPanel(new BorderLayout());
        issuePanel.setBorder(BorderFactory.createTitledBorder("Issue Book"));
        
        JPanel issueForm = new JPanel(new GridLayout(3, 2, 5, 5));
        issueForm.add(new JLabel("Book ID:"));
        JTextField issueBookIdField = new JTextField();
        issueForm.add(issueBookIdField);
        issueForm.add(new JLabel("User ID:"));
        JTextField issueUserIdField = new JTextField();
        issueForm.add(issueUserIdField);
        
        JButton issueButton = new JButton("Issue Book");
        issueForm.add(issueButton);
        
        issuePanel.add(issueForm, BorderLayout.CENTER);
        
        JPanel returnPanel = new JPanel(new BorderLayout());
        returnPanel.setBorder(BorderFactory.createTitledBorder("Return Book"));
        
        JPanel returnForm = new JPanel(new GridLayout(2, 2, 5, 5));
        returnForm.add(new JLabel("Transaction ID:"));
        JTextField returnTransIdField = new JTextField();
        returnForm.add(returnTransIdField);
        
        JButton returnButton = new JButton("Return Book");
        returnForm.add(returnButton);
        
        returnPanel.add(returnForm, BorderLayout.CENTER);
        
        issueButton.addActionListener(e -> {
            try {
                int bookId = Integer.parseInt(issueBookIdField.getText());
                int userId = Integer.parseInt(issueUserIdField.getText());
                
                if (libraryService.issueBook(bookId, userId, currentUser)) {
                    JOptionPane.showMessageDialog(panel, "Book issued successfully!");
                    issueBookIdField.setText("");
                    issueUserIdField.setText("");
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to issue book.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please enter valid IDs.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        returnButton.addActionListener(e -> {
            try {
                int transactionId = Integer.parseInt(returnTransIdField.getText());
                
                if (libraryService.returnBook(transactionId, currentUser)) {
                    JOptionPane.showMessageDialog(panel, "Book returned successfully!");
                    returnTransIdField.setText("");
                } else {
                    JOptionPane.showMessageDialog(panel, "Failed to return book.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Please enter a valid Transaction ID.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(panel, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(issuePanel);
        panel.add(returnPanel);
        
        return panel;
    }
    
    private JPanel createSearchBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search:"));
        JTextField searchField = new JTextField(20);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("Search");
        searchPanel.add(searchButton);
        
        String[] columns = {"ID", "Title", "Author", "ISBN", "Genre", "Available"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        
        searchButton.addActionListener(e -> {
            String searchTerm = searchField.getText();
            try {
                List<Book> books = libraryService.searchBooks(searchTerm);
                populateBooksModel(books, model);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(panel, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMyTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Trans ID", "Book ID", "Issue Date", "Due Date", "Return Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        
        try {
            List<Transaction> transactions = libraryService.getUserTransactions(currentUser.getUserId());
            populateTransactionsModel(transactions, model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(panel, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        panel.add(new JLabel("User ID:"));
        panel.add(new JLabel(String.valueOf(currentUser.getUserId())));
        panel.add(new JLabel("Username:"));
        panel.add(new JLabel(currentUser.getUsername()));
        panel.add(new JLabel("Full Name:"));
        panel.add(new JLabel(currentUser.getFullName()));
        panel.add(new JLabel("Email:"));
        panel.add(new JLabel(currentUser.getEmail()));
        panel.add(new JLabel("Phone:"));
        panel.add(new JLabel(currentUser.getPhone() != null ? currentUser.getPhone() : "Not provided"));
        panel.add(new JLabel("Address:"));
        panel.add(new JLabel(currentUser.getAddress() != null ? currentUser.getAddress() : "Not provided"));
        panel.add(new JLabel("User Type:"));
        panel.add(new JLabel(currentUser.getUserType().toString()));
        
        return panel;
    }
    
    private void loadBooks(DefaultTableModel model) {
        try {
            List<Book> books = libraryService.getAllBooks();
            populateBooksModel(books, model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void populateBooksModel(List<Book> books, DefaultTableModel model) {
        model.setRowCount(0);
        for (Book book : books) {
            Object[] row = {
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getGenre(),
                book.getPublicationYear(),
                book.getTotalCopies(),
                book.getAvailableCopies()
            };
            model.addRow(row);
        }
    }
    
    private void loadUsers(DefaultTableModel model) {
        try {
            List<User> users = libraryService.getAllUsers();
            populateUsersModel(users, model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void populateUsersModel(List<User> users, DefaultTableModel model) {
        model.setRowCount(0);
        for (User user : users) {
            Object[] row = {
                user.getUserId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone() != null ? user.getPhone() : "N/A",
                user.getUserType()
            };
            model.addRow(row);
        }
    }
    
    private void loadTransactions(DefaultTableModel model) {
        try {
            List<Transaction> transactions = libraryService.getAllTransactions();
            populateTransactionsModel(transactions, model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void populateTransactionsModel(List<Transaction> transactions, DefaultTableModel model) {
        model.setRowCount(0);
        for (Transaction transaction : transactions) {
            Object[] row = {
                transaction.getTransactionId(),
                transaction.getBookId(),
                transaction.getUserId(),
                transaction.getIssueDate(),
                transaction.getDueDate(),
                transaction.getReturnDate() != null ? transaction.getReturnDate() : "N/A",
                transaction.getStatus(),
                "$" + transaction.getFineAmount()
            };
            model.addRow(row);
        }
    }
    
    private void showAddBookDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog(this, "Add Book", true);
        dialog.setLayout(new BorderLayout());
        
        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        String[] labels = {"Title:", "Author:", "ISBN:", "Genre:", "Publication Year:", "Total Copies:"};
        JTextField[] fields = new JTextField[labels.length];
        
        for (int i = 0; i < labels.length; i++) {
            panel.add(new JLabel(labels[i]));
            fields[i] = new JTextField(15);
            panel.add(fields[i]);
        }
        
        JButton addButton = new JButton("Add Book");
        JButton cancelButton = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(cancelButton);
        
        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        
        addButton.addActionListener(e -> {
            try {
                Book book = new Book();
                book.setTitle(fields[0].getText());
                book.setAuthor(fields[1].getText());
                book.setIsbn(fields[2].getText());
                book.setGenre(fields[3].getText());
                book.setPublicationYear(Integer.parseInt(fields[4].getText()));
                book.setTotalCopies(Integer.parseInt(fields[5].getText()));
                
                if (libraryService.addBook(book, currentUser)) {
                    JOptionPane.showMessageDialog(dialog, "Book added successfully!");
                    loadBooks(model);
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to add book.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numbers for year and copies.", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
    
    private void showUpdateBookDialog(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int bookId = (Integer) model.getValueAt(selectedRow, 0);
        try {
            Book book = libraryService.getBookById(bookId);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "Book not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            JDialog dialog = new JDialog(this, "Update Book", true);
            dialog.setLayout(new BorderLayout());
            
            JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            String[] labels = {"Title:", "Author:", "Genre:", "Publication Year:", "Total Copies:"};
            JTextField[] fields = new JTextField[labels.length];
            
            fields[0] = new JTextField(book.getTitle());
            fields[1] = new JTextField(book.getAuthor());
            fields[2] = new JTextField(book.getGenre() != null ? book.getGenre() : "");
            fields[3] = new JTextField(String.valueOf(book.getPublicationYear()));
            fields[4] = new JTextField(String.valueOf(book.getTotalCopies()));
            
            for (int i = 0; i < labels.length; i++) {
                panel.add(new JLabel(labels[i]));
                panel.add(fields[i]);
            }
            
            JButton updateButton = new JButton("Update Book");
            JButton cancelButton = new JButton("Cancel");
            
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(updateButton);
            buttonPanel.add(cancelButton);
            
            dialog.add(panel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            
            updateButton.addActionListener(e -> {
                try {
                    book.setTitle(fields[0].getText());
                    book.setAuthor(fields[1].getText());
                    book.setGenre(fields[2].getText().isEmpty() ? null : fields[2].getText());
                    book.setPublicationYear(Integer.parseInt(fields[3].getText()));
                    book.setTotalCopies(Integer.parseInt(fields[4].getText()));
                    
                    if (libraryService.updateBook(book, currentUser)) {
                        JOptionPane.showMessageDialog(dialog, "Book updated successfully!");
                        loadBooks(model);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to update book.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Please enter valid numbers.", "Error", JOptionPane.ERROR_MESSAGE);
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteBook(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int bookId = (Integer) model.getValueAt(selectedRow, 0);
        String bookTitle = (String) model.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete the book '" + bookTitle + "'?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (libraryService.deleteBook(bookId, currentUser)) {
                    JOptionPane.showMessageDialog(this, "Book deleted successfully!");
                    loadBooks(model);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete book.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showUpdateUserDialog(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int userId = (Integer) model.getValueAt(selectedRow, 0);
        try {
            List<User> users = libraryService.getAllUsers();
            User user = users.stream().filter(u -> u.getUserId() == userId).findFirst().orElse(null);
            
            if (user == null) {
                JOptionPane.showMessageDialog(this, "User not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            JDialog dialog = new JDialog(this, "Update User", true);
            dialog.setLayout(new BorderLayout());
            
            JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            String[] labels = {"Full Name:", "Email:", "Phone:", "Address:"};
            JTextField[] fields = new JTextField[labels.length];
            
            fields[0] = new JTextField(user.getFullName());
            fields[1] = new JTextField(user.getEmail());
            fields[2] = new JTextField(user.getPhone() != null ? user.getPhone() : "");
            fields[3] = new JTextField(user.getAddress() != null ? user.getAddress() : "");
            
            for (int i = 0; i < labels.length; i++) {
                panel.add(new JLabel(labels[i]));
                panel.add(fields[i]);
            }
            
            JButton updateButton = new JButton("Update User");
            JButton cancelButton = new JButton("Cancel");
            
            JPanel buttonPanel = new JPanel();
            buttonPanel.add(updateButton);
            buttonPanel.add(cancelButton);
            
            dialog.add(panel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            
            updateButton.addActionListener(e -> {
                try {
                    user.setFullName(fields[0].getText());
                    user.setEmail(fields[1].getText());
                    user.setPhone(fields[2].getText().isEmpty() ? null : fields[2].getText());
                    user.setAddress(fields[3].getText().isEmpty() ? null : fields[3].getText());
                    
                    if (libraryService.updateUser(user, currentUser)) {
                        JOptionPane.showMessageDialog(dialog, "User updated successfully!");
                        loadUsers(model);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to update user.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(dialog, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            cancelButton.addActionListener(e -> dialog.dispose());
            
            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteUser(JTable table, DefaultTableModel model) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int userId = (Integer) model.getValueAt(selectedRow, 0);
        String userName = (String) model.getValueAt(selectedRow, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete the user '" + userName + "'?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (libraryService.deleteUser(userId, currentUser)) {
                    JOptionPane.showMessageDialog(this, "User deleted successfully!");
                    loadUsers(model);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete user.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void logout() {
        currentUser = null;
        getContentPane().removeAll();
        showLoginDialog();
    }
}
