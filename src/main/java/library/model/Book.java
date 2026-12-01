package library.model;

//Abstract base class for everything in the catalogue.

public abstract class Book {
    private String bookId;
    private String title;
    private String author;
    private boolean available = true;

    public Book(String bookId, String title, String author) {
        this.bookId = requireText(bookId, "bookId");
        this.title = requireText(title, "title");
        this.author = requireText(author, "author");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be empty.");
        }
        return value.trim();
    }

    //getters and validated setters
    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = requireText(title, "title");
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = requireText(author, "author");
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }


    //Each subclass supplies its own loan period
    public abstract int getLoanPeriodDays();

    //Default rule
    public boolean canBeBorrowedBy(Member member) {
        return available && member.canBorrow();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s \"%s\" by %s (%d-day loan, %s)",
                bookId, getClass().getSimpleName(), title, author,
                getLoanPeriodDays(), available ? "available" : "on loan");
    }
}
