// Class that represents a single book in the library
public class Book {

   private String Title; // define book title
   private String Author; // define book author
   private String ISBN; // define book ISBN
   private int Copies; // define number of copies

   public Book(String Title, String Author, String ISBN, int Copies) throws BookCatalogException {
      // Assign values to object fields
      this.Title = Title;
      this.Author = Author;
      this.ISBN = ISBN;
      this.Copies = Copies;

      if (Title == null || Title.trim().isEmpty()) // check title is not null or empty
         throw new MalformedBookEntryException("Title empty"); // must show an error message

      if (Author == null || Author.trim().isEmpty()) // cheack author is not null or empty
         throw new MalformedBookEntryException("Author empty"); // must show an error message

      if (!ISBN.matches("\\d{13}")) // ISBN contains exactly 13 digits
         throw new InvalidISBNException("ISBN must be 13 digits"); // must show an error message

   }

   public String getTitle() { // to return book title
      return Title;
   }

   public String getISBN() { // to return book ISBN
      return ISBN;
   }

   public String getAuthor() { // to return book author
      return Author;
   }

   public int getCopies() { // to return book copies
      return Copies;
   }

   /*
    * print information of the book in this format
    * Format: Title:Author:ISBN:Copies
    */
   @Override
   public String toString() {
      return Title + ":" + Author + ":" + ISBN + ":" + Copies;
   }
}