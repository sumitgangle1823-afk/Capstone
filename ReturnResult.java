public class ReturnResult {
    private final int fine;
    private final Loan nextLoan;

    public ReturnResult(int fine, Loan nextLoan) {
        this.fine = fine;
        this.nextLoan = nextLoan;
    }

    public int getFine() {
        return fine;
    }

    public Loan getNextLoan() {
        return nextLoan;
    }
}
