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



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class LibraryApp {
    public static void main(String[] args) {
        Library library = new Library();

        Book textbook1 = new Textbook("B001", "Java: The Complete Reference", "Herbert Schildt");
        Book textbook2 = new Textbook("B002", "Data Structures in Java", "Robert Lafore");
        Book journal = new Journal("J001", "Journal of Software Engineering", "ACM Editorial Board", "Vol. 12");
        Book reserve = new ReserveItem("R001", "Intro to OOP (Course Reserve)", "Dr. Mensah", "CS101");
        Book reserve2 = new ReserveItem("R002", "Algorithms (Course Reserve)", "Dr. Owusu", "CS201");
        library.addBook(textbook1);
        library.addBook(textbook2);
        library.addBook(journal);
        library.addBook(reserve);
        library.addBook(reserve2);

        Member ama = new Member("M001", "Ama", 3);
        Member kwame = new Member("M002", "Kwame", 6);
        library.addMember(ama);
        library.addMember(kwame);

        Seat s1 = new Seat("S01", "Quiet Floor", "Single desk");
        Seat s2 = new Seat("S02", "Group Study Room", "Table");
        library.addSeat(s1);
        library.addSeat(s2);

        library.printCatalogue();

        //Loan rules(Polymorphism)
        System.out.println("\nBorrowing: same call, different rules per book type");
        Loan l1 = library.borrowBook(ama, textbook1);
        Loan l2 = library.borrowBook(ama, journal);
        System.out.println(l1);
        System.out.println(l2);
        tryBorrow(library, ama, reserve);    // blocked: Ama already has 2 loans (ReserveItem rule)
        tryBorrow(library, kwame, journal);  // blocked: journal already on loan
        tryBorrow(library, kwame, reserve);  // allowed: Kwame has 0 loans

        System.out.println("\nDue dates differ by Book subclass");
        for (Book b : new Book[]{textbook2, journal, reserve}) {
            System.out.println(b.getClass().getSimpleName() + ": " + b.getLoanPeriodDays() + " day(s)");
        }

        //Holds
        System.out.println("\nBook holds");
        System.out.println("Is J001 available? " + library.checkAvailability("J001"));
        Reservation hold = library.reserveBook(kwame, journal);
        System.out.println(hold);
        try {
            library.reserveBook(kwame, textbook2); // on the shelf
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        //Returns
        System.out.println("\nReturning");
        library.returnBook(l2);
        System.out.println(l2);
        System.out.println("Ama: " + ama);
        System.out.println("Is J001 available? " + library.checkAvailability("J001"));

        //Overdue 
        System.out.println("\nOverdue check");
        Loan old = new Loan(kwame, textbook2, LocalDate.now().minusDays(20));
        System.out.println(old);
        old.markReturned(LocalDate.now());
        System.out.println("Returned: " + old.isReturned() + ", overdue: " + old.isOverdue());

        //Seat reservations
        System.out.println("\nSeat reservations");
        LocalDateTime nine = LocalDateTime.of(2026, 12, 1, 9, 0);
        Reservation a = library.reserveSeat(ama, s1, nine, nine.plusHours(2));
        System.out.println(a);
        tryReserveSeat(library, kwame, s1, nine.plusHours(1), nine.plusHours(3)); // overlaps Ama
        tryReserveSeat(library, ama, s2, nine.plusHours(1), nine.plusHours(2));   // Ama double-booked
        tryReserveSeat(library, kwame, s1, nine.plusHours(2), nine.plusHours(4)); // back-to-back: OK
        library.cancelReservation(a);
        System.out.println("After cancelling Ama's booking: " + a);
        tryReserveSeat(library, kwame, s2, nine, nine.plusHours(1));

        System.out.println("\nActive reservations:");
        for (Reservation r : library.getActiveReservations()) {
            System.out.println("  " + r);
        }

        //Search and remove
        System.out.println("\nSearch and remove");
        List<Book> found = library.searchBooks("java");
        System.out.println("Search 'java' -> " + found.size() + " result(s):");
        for (Book b : found) {
            System.out.println("  " + b);
        }
        library.removeBook("B002");
        System.out.println("Removed B002. Still available? " + library.checkAvailability("B002"));
    }

    private static void tryBorrow(Library library, Member m, Book b) {
        try {
            System.out.println("OK:      " + library.borrowBook(m, b));
        } catch (RuntimeException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
    }

    private static void tryReserveSeat(Library library, Member m, Seat s, LocalDateTime start, LocalDateTime end) {
        try {
            System.out.println("OK:      " + library.reserveSeat(m, s, start, end));
        } catch (RuntimeException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
    }
}
