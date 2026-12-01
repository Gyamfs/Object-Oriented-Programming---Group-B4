package library.model;



public class Journal extends Book {
    public static final int LOAN_DAYS = 7;

    private String volume;

    public Journal(String bookId, String title, String author, String volume) {
        super(bookId, title, author);
        this.volume = volume;
    }

    public String getVolume() {
        return volume;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_DAYS;
    }

    // Journals are not allowed to use a member's last loan slot
    @Override
    public boolean canBeBorrowedBy(Member member) {
        return super.canBeBorrowedBy(member)
                && member.getActiveLoans() < member.getBorrowLimit() - 1;
    }
}
