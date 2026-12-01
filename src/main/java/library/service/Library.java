package library.service;

import library.model.Book;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;
import library.model.Seat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {
    // Map = fast catalogue lookup by book ID
    private Map<String, Book> books = new HashMap<>();
    private List<Member> members = new ArrayList<>();
    private List<Seat> seats = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

    //Catalogue
    public void addBook(Book book) {
        if (books.containsKey(book.getBookId())) {
            throw new IllegalArgumentException("Duplicate book ID: " + book.getBookId());
        }
        books.put(book.getBookId(), book);
    }

    public void removeBook(String bookId) {
        Book book = books.get(bookId);
        if (book == null) {
            throw new IllegalArgumentException("No such book: " + bookId);
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("Cannot remove a book that is on loan.");
        }
        books.remove(bookId);
    }

    public List<Book> searchBooks(String keyword) {
        String k = keyword.toLowerCase();
        List<Book> results = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(k) || b.getAuthor().toLowerCase().contains(k)) {
                results.add(b);
            }
        }
        return results;
    }

    public boolean checkAvailability(String bookId) {
        Book book = books.get(bookId);
        return book != null && book.isAvailable();
    }

    //Members and seats
    public void addMember(Member member) {
        for (Member m : members) {
            if (m.getMemberId().equals(member.getMemberId())) {
                throw new IllegalArgumentException("Duplicate member ID: " + member.getMemberId());
            }
        }
        members.add(member);
    }

    public void addSeat(Seat seat) {
        for (Seat s : seats) {
            if (s.getSeatId().equals(seat.getSeatId())) {
                throw new IllegalArgumentException("Duplicate seat ID: " + seat.getSeatId());
            }
        }
        seats.add(seat);
    }

    //Loans
    public Loan borrowBook(Member member, Book book) {
        requireRegistered(member, book);
        // Polymorphism on Textbook, Journal and ReserveItem because they apply different rules
        if (!book.canBeBorrowedBy(member)) {
            throw new IllegalStateException(member.getName() + " cannot borrow \"" + book.getTitle() + "\" ("
                    + book.getClass().getSimpleName() + " rules"
                    + (book.isAvailable() ? "" : ", currently on loan") + ").");
        }
        Loan loan = new Loan(member, book, LocalDate.now());
        book.setAvailable(false);
        member.incrementLoans();
        loans.add(loan);
        return loan;
    }

    public void returnBook(Loan loan) {
        if (!loans.contains(loan)) {
            throw new IllegalArgumentException("Loan does not belong to this library.");
        }
        loan.markReturned(LocalDate.now());
        loan.getBook().setAvailable(true);
        loan.getMember().decrementLoans();
    }

    //Reservations

    // Place a hold on a book that is currently out.
    public Reservation reserveBook(Member member, Book book) {
        requireRegistered(member, book);
        if (book.isAvailable()) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" is on the shelf - borrow it instead.");
        }
        for (Reservation r : reservations) {
            if (r.isActive() && "BOOK".equals(r.getReservationType())
                    && r.getBook() == book && r.getMember() == member) {
                throw new IllegalStateException(member.getName() + " already has a hold on this book.");
            }
        }
        Reservation r = new Reservation(member, book);
        reservations.add(r);
        return r;
    }

    public Reservation reserveSeat(Member member, Seat seat, LocalDateTime start, LocalDateTime end) {
        if (!members.contains(member) || !seats.contains(seat)) {
            throw new IllegalArgumentException("Member or seat is not registered with this library.");
        }
        if (!seat.isAvailable(start, end)) {
            throw new IllegalStateException(seat + " is not available for that time (or the time range is invalid).");
        }
        Reservation candidate = new Reservation(member, seat, start, end);
        // A member cannot be in two places at once
        for (Reservation existing : reservations) {
            if (existing.getMember() == member && existing.overlaps(candidate)) {
                throw new IllegalStateException(member.getName() + " already has a seat booked at that time.");
            }
        }
        seat.addBooking(candidate);
        reservations.add(candidate);
        return candidate;
    }

    public void cancelReservation(Reservation reservation) {
        if (!reservations.contains(reservation)) {
            throw new IllegalArgumentException("Reservation does not belong to this library.");
        }
        if (!reservation.isActive()) {
            throw new IllegalStateException("Reservation is already cancelled.");
        }
        reservation.cancel();
    }

    public List<Reservation> getActiveReservations() {
        List<Reservation> active = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.isActive()) {
                active.add(r);
            }
        }
        return active;
    }

    //Helpers
    private void requireRegistered(Member member, Book book) {
        if (!members.contains(member)) {
            throw new IllegalArgumentException("Unknown member: " + member.getName());
        }
        if (books.get(book.getBookId()) != book) {
            throw new IllegalArgumentException("Book is not in the catalogue: " + book.getTitle());
        }
    }

    public void printCatalogue() {
        System.out.println("\nCatalogue");
        for (Book b : books.values()) {
            System.out.println(b);
        }
    }
}
