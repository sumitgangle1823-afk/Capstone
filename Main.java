import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        Library library = new Library();
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = in.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                execute(library, line.split("\\|"));
            } catch (ItemNotFoundException | MemberNotFoundException
                     | ItemNotAvailableException | BorrowLimitExceededException
                     | ItemNotOnLoanException | ReservationNotAllowedException e) {
                System.out.println("ERROR " + e.getMessage());
            }
        }
    }

    private static void execute(Library library, String[] p)
            throws ItemNotFoundException, MemberNotFoundException,
            ItemNotAvailableException, BorrowLimitExceededException,
            ItemNotOnLoanException, ReservationNotAllowedException {
        switch (p[0]) {
            case "ADD_BOOK":
                library.addItem(new Book(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "ADD_MAGAZINE":
                library.addItem(new Magazine(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "ADD_REFERENCE":
                library.addItem(new ReferenceBook(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "ADD_MEMBER":
                library.addMember(createMember(p[1], p[2], p[3]));
                System.out.println("OK");
                break;
            case "BORROW":
                System.out.println("OK due on day " + library.borrow(p[1], p[2]));
                break;
            case "RETURN":
                printReturn(library.returnItem(p[1]));
                break;
            case "RESERVE":
                library.reserve(p[1], p[2]);
                System.out.println("OK reserved");
                break;
            case "ADVANCE":
                library.advance(Integer.parseInt(p[1]));
                System.out.println("OK today is day " + library.getToday());
                break;
            case "SEARCH":
                printSearch(library.search(p[1]));
                break;
            case "LOANS":
                printLoans(library.loansOf(p[1]));
                break;
            case "OVERDUE":
                printOverdue(library, library.overdue());
                break;
            case "INVENTORY":
                printInventory(library, library.inventory());
                break;
            default:
                throw new IllegalArgumentException("unknown command " + p[0]);
        }
    }

    private static Member createMember(String id, String name, String type) {
        switch (type) {
            case "STUDENT":
                return new Student(id, name);
            case "STAFF":
                return new Staff(id, name);
            case "FACULTY":
                return new Faculty(id, name);
            default:
                throw new IllegalArgumentException("unknown member type " + type);
        }
    }

    private static void printReturn(ReturnResult result) {
        String message = "OK fine " + result.getFine();
        Loan next = result.getNextLoan();
        if (next != null) {
            message += ", issued to " + next.getMember().getID()
                    + " due on day " + next.getDueDay();
        }
        System.out.println(message);
    }

    private static void printSearch(List<LibraryItem> found) {
        if (found.isEmpty()) {
            System.out.println("NONE");
            return;
        }
        for (LibraryItem item : found) {
            System.out.println(item.getID() + "|" + item.getType() + "|" + item.getTitle());
        }
    }

    private static void printLoans(List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("NONE");
            return;
        }
        for (Loan loan : loans) {
            System.out.println(loan.getItem().getID() + "|" + loan.getItem().getTitle()
                    + "|" + loan.getDueDay());
        }
    }

    private static void printOverdue(Library library, List<Loan> loans) {
        if (loans.isEmpty()) {
            System.out.println("NONE");
            return;
        }
        for (Loan loan : loans) {
            System.out.println(loan.getItem().getID() + "|" + loan.getMember().getID()
                    + "|" + library.daysLateOf(loan) + "|" + library.fineOf(loan));
        }
    }

    private static void printInventory(Library library, List<LibraryItem> items) {
        if (items.isEmpty()) {
            System.out.println("NONE");
            return;
        }
        for (LibraryItem item : items) {
            System.out.println(item.getID() + "|" + item.getType() + "|" + library.statusOf(item));
        }
    }
}
