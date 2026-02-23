import java.io.*; //I used it to work with files, read and write in the file.
import java.util.*; // bec i can use List,ArrayList,Collections.
import java.time.LocalDateTime; // To return the actual time when i log the error
import java.time.format.DateTimeFormatter; // to format the time before save it 

public class LibraryBookTracker { // I create this class to represent all the program

    private static int validRecords = 0; // to record all succssful read in the files, and store here
    private static int errorCount = 0; // to record all error happend in the program, and store here
    private static int searchResults = 0; // to record all the search of files, and store here
    private static int booksAdded = 0; // when the user add a book must be recorded, and store here

    private static final String ERROR_FILE = "errors.log"; // the error file , its final bec this file are static and no change it 

    public static void main(String[] args) {

        try { // to aviod embegouis error 
            if (args.length < 2) { //checked the inputs bec the program require a file and a search or add operation to run 
                throw new InsufficientArgumentsException("You must enter file name and operation"); // if it true its must show an exception with a message to understand what happend
            }

            String fileName = args[0]; // to get the name of the file from the user
            if (!fileName.endsWith(".txt")) { // if its not end with .txt its must be show a exception 
                throw new InvalidFileNameException("File name must end with (.txt), try again"); // error message to inform the user whats is wrong
            }
            List<Book> inventory = readFile(fileName); // get the file and read it
            String operation = args[1]; // get the operation from the user - add or search -
    if (operation.contains(":") && operation.split(":").length == 4) { // if it in this format book:author:ISBN:Copies so add the book
                addNewBook(fileName, operation, inventory); // take the name and the operation and inventory 
            } else if (operation.matches("\\d{13}")) { // if it have 13 digit
                searchByIsbn(operation, inventory); // then go to ISBN and search for it
            } else { // if nor this , go and search by the title
                searchByTitle(operation, inventory);
            }
            System.out.println("Number of valid records: " + validRecords); // print the valid number
            System.out.println("Number of search results: " + searchResults);// print the search time 
            System.out.println("Number of books added: " + booksAdded); // print the total books are added in the program 
            System.out.println("Number of errors encountered: " + errorCount); // print the error count  

        } catch (BookCatalogException e) { // to handle the error 
            logError(args.length > 1 ? args[1] : "/", e.getClass().getSimpleName() + "; " + e.getMessage()); // Saves error details in log file with the message
            System.out.println("Error: " + e.getMessage()); // print the error to user 
            errorCount++; // add it in the counter every time it has filed
        } catch (Exception e) {  // if the error not in custom exception it must no fails the program
            System.err.println("Unexpected error: " + e.getMessage()); // prtint the error message from Exception
            errorCount++; // add it in the counter every time it has filed
        } finally { // must be run  always , even if has an error
            System.out.println("Thank you for using the Library Book Tracker");
        }
    }

    private static List<Book> readFile(String fileName) { // the method that read the files
        List<Book> books = new ArrayList<>(); // array list to store the books
        File file = new File(fileName); // the file path to read it
        if (!file.exists()) { // before read must ensure that the file exsists
            try {
                if (file.getParentFile() != null) file.getParentFile().mkdirs(); // if the folder is not exsists , i will create it
        file.createNewFile(); // create empty file
            } catch (IOException e) {  // if dont work correctly its must be run the exception
                System.out.println("Could not create file");// to inform the user what happend
            }
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) { // to read every line in the file
            String line; // like a pointer to read line by line 
            while ((line = reader.readLine()) != null) { // cheak that is not null 
                if (line.trim().isEmpty()) // if null 
                    continue; // skip it and move to another line
                try {
                    String[] parts = line.split(":"); // to spilt the string into fields
                    if (parts.length != 4) // cheak that is not 4 
                        throw new MalformedBookEntryException("Error fields"); // if it true then show an error exception
                        // create an obj from the book
                    Book book = new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(),Integer.parseInt(parts[3].trim()));
                    books.add(book); // Store it in the list
                    validRecords++; // bec its run correctly this must increase the number of valid time
                } catch (Exception e) { // if any line has error this must show an exception 
                    logError(line, e.getClass().getSimpleName() + "; " + e.getMessage()); // record and store the line with the error
                    errorCount++; // add it in the counter every time it has filed
                }
            }

        } catch (IOException e) { //if has fail in the read its must show an exception
            System.err.println("Fail when reading file :" + e.getMessage()); // to inform the user what happend
        }
        return books;
    }

    // method to allow the user to search for the book by the Title
    private static void searchByTitle(String keyword, List<Book> inventory) {
        printHeader(); // call this method tp disply table of column

        for (Book b : inventory) { // for loop move to every element in the inventory
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) { // this sure that is dont make any error bec the case
                printBook(b); // print all the book that match the book b
                searchResults++; // increase the total of search result
            }
        }
    }

    // method to allow the user to search for the book by the ISBN
    private static void searchByIsbn(String ISBN, List<Book> inventory) throws DuplicateISBNException { 
        List<Book> results = new ArrayList<>(); // another array list to store all match books that have the same ISBN
        for (Book b : inventory) { // for loop move to every element in the inventory
            if (b.getISBN().equals(ISBN)) { // if the given ISBN equal with the ISBN int the inventory
                results.add(b); // if its equal add it in the array list
            }
        }

        if (results.size() > 1) { // if there is more than 1 books have the same ISBN its must show exception 
            throw new DuplicateISBNException("More than one book with ISBN: " + ISBN); // bec its uniqe number
        }
        printHeader();

        if (!results.isEmpty()) {  // cheak it that is not empty 
            printBook(results.get(0)); //print result if found
            searchResults = 1;
        }
    }

    // method to allow the user to add a book 
    private static void addNewBook(String fileName, String record, List<Book> inventory) {
        try {
            String[] parts = record.split(":"); // here Parses the input 
            Book B = new Book(parts[0].trim(), parts[1].trim(), parts[2].trim(),Integer.parseInt(parts[3].trim()));
            inventory.add(B); // add the book to the array list
            Collections.sort(inventory, (b1, b2) -> b1.getTitle().compareToIgnoreCase(b2.getTitle())); // compere the book and sort it by the title

            try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) { // open the file to write inside it 
                for (Book b : inventory) { // for loop move to every element in the inventory
                    out.println(b.toString()); // call the method to represent in the same structure
                }
            }
            booksAdded = 1;

            System.out.println("Book added sorted"); // after sort i print a message to inform the user
            printHeader();
            printBook(B);

        } catch (Exception e) { //if has fail when added its must show an exception
            logError(record, e.getClass().getSimpleName() + "; " + e.getMessage());// record and store the error with the error message
            errorCount++; // add it in the counter every time it has filed
        }
    }

    private static void printHeader() { // Prints formatted table column names with the 4 element
        System.out.printf("%-30s %-20s %-15s %5s\n", "Title", "Author", "ISBN", "Copies");
        System.out.println("__________________________________________________________________________");
    }

    private static void printBook(Book b) { // Prints formatted details of one book with the 4 element 
        System.out.printf("%-30s %-20s %-15s %5d%n", b.getTitle(), b.getAuthor(), b.getISBN(), b.getCopies());
    }

    private static void logError(String endingText, String errorMs) {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");//Defines timestamp format.
        String timestamp = LocalDateTime.now().format(dtf);// gets current time.
        try (PrintWriter out = new PrintWriter(new FileWriter(ERROR_FILE, true))) {//Opens log file in append mode.
            out.println("" + timestamp + " INVALID: \"" + endingText + "\"" + errorMs); //Writes error with timestamp.

        } catch (IOException e) {//if has fail must show an exception
            System.out.println("Logging failed." + e.getMessage());
        }
    }
}