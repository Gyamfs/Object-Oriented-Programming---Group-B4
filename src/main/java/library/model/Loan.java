package library.model;

import java.time.LocalDate;

public class Loan {
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private boolean returned;
    private Member member;
    private Book book;

    public Loan(Member member, Book book, LocalDate checkoutDate) {
        this.member = member;
        this.book = book;
        this.checkoutDate = checkoutDate;
        // Polymorphism - the due date depends on the kind of book
        this.dueDate = checkoutDate.plusDays(book.getLoanPeriodDays());
        this.returned = false;
    }

    // Returned late, or still out past its due date.
    public boolean isOverdue() {
        LocalDate compareTo = returned ? returnDate : LocalDate.now();
        return compareTo.isAfter(dueDate);
    }

    public void markReturned(LocalDate returnDate) {
        if (returned) {
            throw new IllegalStateException("Loan already returned.");
        }
        this.returnDate = returnDate;
        this.returned = true;
    }

    public boolean isReturned() {
        return returned;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    @Override
    public String toString() {
        return member.getName() + " -> \"" + book.getTitle() + "\" out " + checkoutDate
                + ", due " + dueDate
                + (returned ? ", returned " + returnDate : ", not returned")
                + (isOverdue() ? " [OVERDUE]" : "");
    }
}
