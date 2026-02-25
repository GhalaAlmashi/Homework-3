import java.util.*;

public class Thread2 implements Runnable {

    private List<Book> bookList; 
    private String operationArgument;

    public Thread2(List<Book> bookList, String operationArgument) {
        this.bookList = bookList;
        this.operationArgument = operationArgument;
    }
    @Override
    public void run() {
        if (operationArgument.matches("\\d{13}")) {
            LibraryBookTracker.searchByISBN(bookList, operationArgument);
        } else {
            LibraryBookTracker.searchByTitle(bookList, operationArgument);
        }
    }
}