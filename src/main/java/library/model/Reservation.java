package library.model;

import java.time.LocalDateTime;

//This class covers both kinds of reservation:

public class Reservation {
    private static int counter = 1;

    private String reservationId;
    private String reservationType; // "BOOK" or "SEAT"
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;          // "ACTIVE" or "CANCELLED"
    private Member member;
    private Book book;
    private Seat seat;

    //create a book reservation
    public Reservation(Member member, Book book) {
        this.reservationId = "R" + counter++;
        this.reservationType = "BOOK";
        this.member = member;
        this.book = book;
        this.startTime = LocalDateTime.now();
        this.status = "ACTIVE";
    }
    //create a seat reservation
    public Reservation(Member member, Seat seat, LocalDateTime startTime, LocalDateTime endTime) {
        this.reservationId = "R" + counter++;
        this.reservationType = "SEAT";
        this.member = member;
        this.seat = seat;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = "ACTIVE";
    }

    // True if both are active seat bookings whose time windows overlap
    public boolean overlaps(Reservation other) {
        if (!isActive() || !other.isActive()
                || endTime == null || other.endTime == null) {
            return false;
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }

    public void cancel() {
        this.status = "CANCELLED";
    }

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getReservationType() {
        return reservationType;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }

    public Member getMember() {
        return member;
    }

    public Book getBook() {
        return book;
    }

    public Seat getSeat() {
        return seat;
    }

    @Override
    public String toString() {
        String what = "BOOK".equals(reservationType)
                ? "hold on \"" + book.getTitle() + "\""
                : seat + " " + startTime.toLocalTime() + "-" + endTime.toLocalTime();
        return reservationId + " " + member.getName() + ": " + what + " [" + status + "]";
    }
}
