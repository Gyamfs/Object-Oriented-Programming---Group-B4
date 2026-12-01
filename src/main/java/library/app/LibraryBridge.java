package library.app;

import library.model.Book;
import library.model.Journal;
import library.model.Loan;
import library.model.Member;
import library.model.Reservation;
import library.model.ReserveItem;
import library.model.Seat;
import library.model.Textbook;
import library.service.Library;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** The small, local bridge between the HTML interface and the existing library model. */
public class LibraryBridge {
    private final Library library = new Library();
    private final List<Book> books = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();
    private final List<Seat> seats = new ArrayList<>();

    public String snapshot() {
        StringBuilder json = new StringBuilder("{\"books\":[");
        appendRows(json, books, this::bookJson);
        json.append("],\"members\":["); appendRows(json, members, this::memberJson);
        json.append("],\"loans\":[");
        boolean first = true;
        for (int i = 0; i < loans.size(); i++) {
            Loan loan = loans.get(i);
            if (loan.isReturned()) continue;
            if (!first) json.append(','); first = false;
            json.append("{\"index\":").append(i).append(",\"text\":").append(q(loan.toString()))
                    .append(",\"memberId\":").append(q(loan.getMember().getMemberId()))
                    .append(",\"bookId\":").append(q(loan.getBook().getBookId())).append('}');
        }
        json.append("],\"reservations\":["); appendRows(json, library.getActiveReservations(), this::reservationJson);
        json.append("],\"seats\":["); appendRows(json, seats, seat -> "{\"id\":" + q(seat.getSeatId()) + ",\"text\":" + q(seat.toString()) + "}");
        return json.append("]}").toString();
    }

    public String addBook(String type, String id, String title, String author, String detail) {
        try {
            Book book = switch (type == null ? "Textbook" : type) {
                case "Journal" -> new Journal(id, title, author, blank(detail) ? "Volume 1" : detail.trim());
                case "Course reserve" -> new ReserveItem(id, title, author, required(detail, "Course code"));
                default -> new Textbook(id, title, author);
            };
            library.addBook(book); books.add(book);
            return ok("Book added to the catalogue.");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    public String removeBook(String id) {
        try {
            Book book = findBook(id); if (book == null) throw new IllegalArgumentException("No book found with ID " + id + ".");
            library.removeBook(id); books.remove(book); return ok("Book removed from the catalogue.");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    public String searchBooks(String keyword) {
        List<Book> found = library.searchBooks(keyword == null ? "" : keyword.trim());
        StringBuilder json = new StringBuilder("["); appendRows(json, found, this::bookJson); return json.append(']').toString();
    }

    public String addMember(String id, String name, String limit) {
        try {
            int borrowLimit = Integer.parseInt(limit);
            Member member = new Member(id, name, borrowLimit); library.addMember(member); members.add(member);
            return ok("Member registered.");
        } catch (NumberFormatException ex) { return fail("Borrow limit must be a whole number."); }
        catch (RuntimeException ex) { return fail(ex); }
    }

    public String borrowBook(String memberId, String bookId) {
        try {
            Member member = findMember(memberId); Book book = findBook(bookId);
            if (member == null) throw new IllegalArgumentException("Select a registered member.");
            if (book == null) throw new IllegalArgumentException("Select a catalogue book.");
            Loan loan = library.borrowBook(member, book); loans.add(loan);
            return ok("Checked out. Due " + loan.getDueDate() + ".");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    public String returnLoan(String index) {
        try {
            Loan loan = loans.get(Integer.parseInt(index)); library.returnBook(loan); return ok("Book returned.");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    public String addSeat(String id, String location, String type) {
        try { Seat seat = new Seat(id, location, type); library.addSeat(seat); seats.add(seat); return ok("Seat added."); }
        catch (RuntimeException ex) { return fail(ex); }
    }

    public String reserveBook(String memberId, String bookId) {
        try {
            Member member = findMember(memberId); Book book = findBook(bookId);
            if (member == null || book == null) throw new IllegalArgumentException("Choose a member and a catalogue book.");
            Reservation reservation = library.reserveBook(member, book); return ok("Book hold placed: " + reservation.getReservationId() + ".");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    public String reserveSeat(String memberId, String seatId, String start, String end) {
        try {
            Member member = findMember(memberId); Seat seat = findSeat(seatId);
            if (member == null || seat == null) throw new IllegalArgumentException("Choose a registered member and seat.");
            LocalDateTime from = LocalDateTime.parse(start); LocalDateTime to = LocalDateTime.parse(end);
            Reservation reservation = library.reserveSeat(member, seat, from, to);
            return ok("Seat reserved: " + reservation.getReservationId() + ".");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    public String cancelReservation(String id) {
        try {
            for (Reservation reservation : library.getActiveReservations()) {
                if (reservation.getReservationId().equals(id)) {
                    library.cancelReservation(reservation); return ok("Reservation cancelled.");
                }
            }
            throw new IllegalArgumentException("Active reservation not found.");
        } catch (RuntimeException ex) { return fail(ex); }
    }

    private Book findBook(String id) { for (Book b : books) if (b.getBookId().equals(id)) return b; return null; }
    private Member findMember(String id) { for (Member m : members) if (m.getMemberId().equals(id)) return m; return null; }
    private Seat findSeat(String id) { for (Seat s : seats) if (s.getSeatId().equals(id)) return s; return null; }
    private String bookJson(Book b) {
        String detail = b instanceof Journal j ? j.getVolume() : b instanceof ReserveItem r ? r.getCourseCode() : "";
        return "{\"id\":" + q(b.getBookId()) + ",\"title\":" + q(b.getTitle()) + ",\"author\":" + q(b.getAuthor())
                + ",\"type\":" + q(b.getClass().getSimpleName()) + ",\"detail\":" + q(detail)
                + ",\"available\":" + b.isAvailable() + ",\"text\":" + q(b.toString()) + "}";
    }
    private String memberJson(Member m) { return "{\"id\":" + q(m.getMemberId()) + ",\"name\":" + q(m.getName()) + ",\"limit\":" + m.getBorrowLimit() + ",\"text\":" + q(m.toString()) + "}"; }
    private String reservationJson(Reservation r) { return "{\"id\":" + q(r.getReservationId()) + ",\"type\":" + q(r.getReservationType()) + ",\"text\":" + q(r.toString()) + "}"; }
    private interface JsonRow<T> { String toJson(T item); }
    private static <T> void appendRows(StringBuilder out, Iterable<T> rows, JsonRow<T> writer) {
        boolean first = true; for (T item : rows) { if (!first) out.append(','); first = false; out.append(writer.toJson(item)); }
    }
    private static String ok(String message) { return "{\"ok\":true,\"message\":" + q(message) + "}"; }
    private static String fail(RuntimeException ex) { return fail(ex.getMessage() == null ? "The action could not be completed." : ex.getMessage()); }
    private static String fail(String message) { return "{\"ok\":false,\"message\":" + q(message) + "}"; }
    private static boolean blank(String value) { return value == null || value.isBlank(); }
    private static String required(String value, String label) {
        if (blank(value)) throw new IllegalArgumentException(label + " is required.");
        return value.trim();
    }
    private static String q(String value) {
        if (value == null) return "null";
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\""); case '\\' -> out.append("\\\\"); case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r"); case '\t' -> out.append("\\t");
                default -> { if (c < 0x20) out.append(String.format("\\u%04x", (int)c)); else out.append(c); }
            }
        }
        return out.append('"').toString();
    }
}
