import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private final Map<String, LibraryItem> items;
    private final Map<String, Member> members;
    private final Map<String, Loan> loans;
    private final Map<String, List<String>> reservations;
    private int today;

    public Library() {
        items = new HashMap<>();
        members = new HashMap<>();
        loans = new HashMap<>();
        reservations = new HashMap<>();
        today = 0;
    }

    public int getToday() {
        return today;
    }

    public void addItem(LibraryItem item) {
        items.put(item.getID(), item);
    }

    public void addMember(Member member) {
        members.put(member.getID(), member);
    }

    public int borrow(String memberID, String itemID)
            throws MemberNotFoundException, ItemNotFoundException,
            ItemNotAvailableException, BorrowLimitExceededException {
        Member member = findMember(memberID);
        LibraryItem item = findItem(itemID);
        requireBorrowable(item);
        if (loans.containsKey(itemID)) {
            throw new ItemNotAvailableException(itemID + " is on loan");
        }
        if (countLoans(memberID) >= member.getMaxItems()) {
            throw new BorrowLimitExceededException(
                    memberID + " has reached the limit of " + member.getMaxItems());
        }
        return createLoan(member, item).getDueDay();
    }

    public ReturnResult returnItem(String itemID)
            throws ItemNotFoundException, ItemNotOnLoanException {
        LibraryItem item = findItem(itemID);
        Loan loan = loans.remove(itemID);
        if (loan == null) {
            throw new ItemNotOnLoanException(itemID + " is not on loan");
        }
        int fine = loan.fine(today);
        Loan nextLoan = issueToNextInQueue(item);
        return new ReturnResult(fine, nextLoan);
    }

    public void reserve(String memberID, String itemID)
            throws MemberNotFoundException, ItemNotFoundException,
            ItemNotAvailableException, ReservationNotAllowedException {
        Member member = findMember(memberID);
        LibraryItem item = findItem(itemID);
        requireBorrowable(item);
        Loan loan = loans.get(itemID);
        if (loan == null) {
            throw new ReservationNotAllowedException(itemID + " is available");
        }
        if (loan.getMember().getID().equals(memberID)) {
            throw new ReservationNotAllowedException(memberID + " already has " + itemID);
        }
        List<String> queue = reservations.computeIfAbsent(itemID, k -> new ArrayList<>());
        if (queue.contains(memberID)) {
            throw new ReservationNotAllowedException(memberID + " already reserved " + itemID);
        }
        queue.add(member.getID());
    }

    public void advance(int days) {
        today += days;
    }

    public List<LibraryItem> search(String text) {
        String needle = text.toLowerCase();
        List<LibraryItem> result = new ArrayList<>();
        for (LibraryItem item : items.values()) {
            if (item.getTitle().toLowerCase().contains(needle)) {
                result.add(item);
            }
        }
        result.sort(Comparator.comparing(LibraryItem::getTitle).thenComparing(LibraryItem::getID));
        return result;
    }

    public List<Loan> loansOf(String memberID) throws MemberNotFoundException {
        findMember(memberID);
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.values()) {
            if (loan.getMember().getID().equals(memberID)) {
                result.add(loan);
            }
        }
        result.sort(Comparator.comparingInt(Loan::getDueDay)
                .thenComparing(loan -> loan.getItem().getID()));
        return result;
    }

    public List<Loan> overdue() {
        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans.values()) {
            if (loan.daysLate(today) > 0) {
                result.add(loan);
            }
        }
        result.sort((a, b) -> {
            int byLate = Integer.compare(b.daysLate(today), a.daysLate(today));
            if (byLate != 0) {
                return byLate;
            }
            return a.getItem().getID().compareTo(b.getItem().getID());
        });
        return result;
    }

    public List<LibraryItem> inventory() {
        List<LibraryItem> result = new ArrayList<>(items.values());
        result.sort(Comparator.comparing(LibraryItem::getID));
        return result;
    }

    public int fineOf(Loan loan) {
        return loan.fine(today);
    }

    public int daysLateOf(Loan loan) {
        return loan.daysLate(today);
    }

    public String statusOf(LibraryItem item) {
        if (!(item instanceof Borrowable)) {
            return "NOT_BORROWABLE";
        }
        Loan loan = loans.get(item.getID());
        if (loan == null) {
            return "AVAILABLE";
        }
        return "ON_LOAN|" + loan.getMember().getID();
    }

    private Member findMember(String memberID) throws MemberNotFoundException {
        Member member = members.get(memberID);
        if (member == null) {
            throw new MemberNotFoundException("member " + memberID + " not found");
        }
        return member;
    }

    private LibraryItem findItem(String itemID) throws ItemNotFoundException {
        LibraryItem item = items.get(itemID);
        if (item == null) {
            throw new ItemNotFoundException("item " + itemID + " not found");
        }
        return item;
    }

    private void requireBorrowable(LibraryItem item) throws ItemNotAvailableException {
        if (!(item instanceof Borrowable)) {
            throw new ItemNotAvailableException(item.getID() + " cannot be borrowed");
        }
    }

    private Loan createLoan(Member member, LibraryItem item) {
        int dueDay = today + member.getLoanPeriod();
        int finePerDay = ((Borrowable) item).getFinePerDay();
        Loan loan = new Loan(item, member, today, dueDay, finePerDay);
        loans.put(item.getID(), loan);
        return loan;
    }

    private Loan issueToNextInQueue(LibraryItem item) {
        List<String> queue = reservations.get(item.getID());
        if (queue == null) {
            return null;
        }
        for (int i = 0; i < queue.size(); i++) {
            Member candidate = members.get(queue.get(i));
            if (countLoans(candidate.getID()) < candidate.getMaxItems()) {
                queue.remove(i);
                return createLoan(candidate, item);
            }
        }
        return null;
    }

    private int countLoans(String memberID) {
        int count = 0;
        for (Loan loan : loans.values()) {
            if (loan.getMember().getID().equals(memberID)) {
                count++;
            }
        }
        return count;
    }
}
