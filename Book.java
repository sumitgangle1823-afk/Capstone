public class Book extends LibraryItem implements Borrowable {
    private final String author;

    public Book(String id, String title, String author) {
        super(id, title);
        this.author = author;
    }

    @Override
    public String getType() {
        return "BOOK";
    }

    @Override
    public int getFinePerDay() {
        return 2;
    }
}
