package library.model;

public class Member {
    private String memberId;
    private String name;
    private int borrowLimit;
    private int activeLoans;

    public Member(String memberId, String name, int borrowLimit) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("memberId must not be empty.");
        }
        this.memberId = memberId.trim();
        setName(name);
        setBorrowLimit(borrowLimit);
        this.activeLoans = 0;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be empty.");
        }
        this.name = name.trim();
    }

    public int getBorrowLimit() {
        return borrowLimit;
    }

    public void setBorrowLimit(int borrowLimit) {
        if (borrowLimit < 1) {
            throw new IllegalArgumentException("borrowLimit must be at least 1.");
        }
        this.borrowLimit = borrowLimit;
    }

    public int getActiveLoans() {
        return activeLoans;
    }

    public boolean canBorrow() {
        return activeLoans < borrowLimit;
    }

    public void incrementLoans() {
        activeLoans++;
    }

    public void decrementLoans() {
        if (activeLoans > 0) {
            activeLoans--;
        }
    }

    @Override
    public String toString() {
        return name + " [" + memberId + ", loans " + activeLoans + "/" + borrowLimit + "]";
    }
}
