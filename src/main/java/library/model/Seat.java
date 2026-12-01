package library.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Seat {
    private String seatId;
    private String location;
    private String type;

    private final List<Reservation> bookings = new ArrayList<>();

    public Seat(String seatId, String location, String type) {
        if (seatId == null || seatId.isBlank()) {
            throw new IllegalArgumentException("seatId must not be empty.");
        }
        this.seatId = seatId.trim();
        setLocation(location);
        setType(type);
    }

    public String getSeatId() {
        return seatId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("location must not be empty.");
        }
        this.location = location.trim();
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("type must not be empty.");
        }
        this.type = type.trim();
    }

    //Ckecking if the seat is free for the whole time selected
    public boolean isAvailable(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null || !start.isBefore(end)) {
            return false;
        }
        for (Reservation b : bookings) {
            if (b.isActive() && start.isBefore(b.getEndTime()) && b.getStartTime().isBefore(end)) {
                return false;
            }
        }
        return true;
    }

    public void addBooking(Reservation reservation) {
        bookings.add(reservation);
    }

    @Override
    public String toString() {
        return "Seat " + seatId + " (" + location + ", " + type + ")";
    }
}
