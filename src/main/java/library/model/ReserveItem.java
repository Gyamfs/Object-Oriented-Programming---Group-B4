package library.model;

public class ReserveItem extends Book {
    public static final int LOAN_DAYS = 1;

    private String courseCode;

    public ReserveItem(String bookId, String title, String author, String courseCode) {
        super(bookId, title, author);
        this.courseCode = courseCode;
    }

    public String getCourseCode() {
        return courseCode;
    }

    @Override
    public int getLoanPeriodDays() {
        return LOAN_DAYS;
    }

    //Course-reserve items go only to members holding at most one other loan, so that they can be returned quickly
    @Override
    public boolean canBeBorrowedBy(Member member) {
        return super.canBeBorrowedBy(member) && member.getActiveLoans() <= 1;
    }
}
