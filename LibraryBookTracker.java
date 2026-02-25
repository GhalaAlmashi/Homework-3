import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class LibraryBookTracker {

    public static void main(String[] args) {
        try {
            if (args.length < 2) {
                throw new InsufficientArgumentsException("Insufficient arguments provided.");
            }

            String catalogFile = args[0];
            String operationArgument = args[1];

            if (!catalogFile.endsWith(".txt")) {
                throw new InvalidFileNameException("Invalid file name.");
            }

            File file = new File(catalogFile);
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                if (!file.getParentFile().exists()) {
                    file.getParentFile().mkdirs();
                }
                file.createNewFile();
            }

            List<Book> bookList = Collections.synchronizedList(new ArrayList<>());
            
            Thread fileThread = new Thread(new Thread1(bookList, catalogFile));
            Thread opThread = new Thread(new Thread2(bookList, operationArgument));

            fileThread.start();
            fileThread.join();

            opThread.start();
            opThread.join();

        } catch (InsufficientArgumentsException | InvalidFileNameException e) {
            System.out.println(e.getMessage());
        } catch (IOException | InterruptedException e) {
            System.out.println("An error occurred: " + e.getMessage());
        } finally {
            System.out.println("Thank you for using the Library Book Tracker.");
        }
    }

    public static void logError(String line, Exception e) {
        try {
            FileWriter fw = new FileWriter("errors.log", true);
            BufferedWriter bw = new BufferedWriter(fw);
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
            String logLine = "[" + now.format(formatter) + "] INVALID LINE: \"" + line + "\" - "
                    + e.getClass().getSimpleName() + ": " + e.getMessage();
            bw.write(logLine);
            bw.newLine();
            bw.close();
        } catch (IOException ex) {
            System.out.println("Error writing to log file.");
        }
    } // This method was implemented with AI assistance due to lack of clear sources
      // explaining the required syntax.

    public static int searchByTitle(List<Book> books, String keyword) {
        int count = 0;
        for (Book book : books) {
            if (book.title.toLowerCase().contains(keyword.toLowerCase())) {
                System.out.printf("%-30s %-20s %-15s %-5d%n",
                        book.title,
                        book.author,
                        book.isbn,
                        book.copies);
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No books found with title containing: " + keyword);
        }
        return count;
    }

    public static int searchByISBN(List<Book> books, String ISBN) {
        for (Book book : books) {
            if (book.isbn.equals(ISBN)) {
                System.out.printf("%-30s %-20s %-15s %-5d%n",
                        book.title,
                        book.author,
                        book.isbn,
                        book.copies);
                return 1;
            }
        }
        System.out.println("No book found with ISBN: " + ISBN);
        return 0;
    }

}