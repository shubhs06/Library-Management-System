package com.library.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {
    private int transactionId;
    private int bookId;
    private int userId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private TransactionStatus status;
    private BigDecimal fineAmount;
    private LocalDate createdAt;
    private LocalDate updatedAt;

    public enum TransactionStatus {
        ISSUED, RETURNED, OVERDUE
    }

    public Transaction() {}

    public Transaction(int bookId, int userId, LocalDate issueDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.userId = userId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.status = TransactionStatus.ISSUED;
        this.fineAmount = BigDecimal.ZERO;
    }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }

    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }

    public LocalDate getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDate createdAt) { this.createdAt = createdAt; }

    public LocalDate getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDate updatedAt) { this.updatedAt = updatedAt; }

    public boolean isIssued() { return status == TransactionStatus.ISSUED; }
    public boolean isReturned() { return status == TransactionStatus.RETURNED; }
    public boolean isOverdue() { return status == TransactionStatus.OVERDUE; }

    public boolean isOverdue(LocalDate currentDate) {
        return isIssued() && currentDate.isAfter(dueDate);
    }

    @Override
    public String toString() {
        return String.format("Transaction[ID: %d, BookID: %d, UserID: %d, Issue: %s, Due: %s, Status: %s, Fine: %.2f]",
                transactionId, bookId, userId, issueDate, dueDate, status, fineAmount);
    }
}
