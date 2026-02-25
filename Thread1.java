import java.io.*;
import java.util.*;

public class Thread1 implements Runnable {

    public List<Book> bookList;
    public String fileName;    

    public Thread1(List<Book> bookList, String fileName) {
        this.bookList = bookList;
        this.fileName = fileName;
    }
    @Override
    public void run() {
        try {
            Scanner scanner = new Scanner(new File(fileName));
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                try {
                    String[] parts = line.split(":");
                    if (parts.length != 4) {
                        throw new MalformedBookEntryException("Line does not have 4 fields.");
                    }

                    String title = parts[0];
                    String author = parts[1];
                    String ISBN = parts[2];
                    String copiesStr = parts[3];

                    if (title.isEmpty() || author.isEmpty()) {
                        throw new MalformedBookEntryException("Title or Author is empty.");
                    }
                    if (!ISBN.matches("\\d{13}")) {
                        throw new InvalidISBNException("ISBN is invalid.");
                    }
                    if (!copiesStr.matches("\\d+") || Integer.parseInt(copiesStr) <= 0) {
                        throw new MalformedBookEntryException("Copies is invalid.");
                    }

                    boolean duplicate = false;
                    for (Book b : bookList) {
                        if (b.isbn.equals(ISBN)) {
                            duplicate = true;
                            break;
                        }
                    }
                    if (duplicate) {
                        throw new DuplicateISBNException("Duplicate ISBN detected.");
                    }

                    int copies = Integer.parseInt(copiesStr);
                    Book book = new Book(title, author, ISBN, copies);
                    bookList.add(book);

                } catch (BookCatalogException e) {
                    LibraryBookTracker.logError(line, e);
                }
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("Catalog file not found: " + fileName);
        }
    }
}