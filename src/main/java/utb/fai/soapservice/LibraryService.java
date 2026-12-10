
package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;
import utb.fai.soapservice.Repository.AuthorRepository;
import utb.fai.soapservice.Repository.BookRepository;

@Service
@Transactional
public class LibraryService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    // Validace neprázdného řetězce.
    private void validateString(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                field + " must not be empty"
            );
        }
    }

    // Jméno a příjmení musí obsahovat právě jedno slovo.
    private void validateName(String value, String field) {
        validateString(value, field);

        if (!value.trim().matches("\\S+")) {
            throw new IllegalArgumentException(
                field + " must contain exactly one word"
            );
        }
    }

    public AuthorPersistent getAuthor(long authorId) {
        return authorRepository.findById(authorId)
            .orElseThrow(() ->
                new RuntimeException("Author not found: " + authorId)
            );
    }

    public BookPersistent getBook(long bookId) {
        return bookRepository.findById(bookId)
            .orElseThrow(() ->
                new RuntimeException("Book not found: " + bookId)
            );
    }

    public BookPersistent createBook(BookPersistent book) {

        validateString(book.getTitle(), "Title");

        if (book.getAuthor() == null ||
            book.getAuthor().getAuthorId() == null) {
            throw new IllegalArgumentException(
                "Author ID must not be empty"
            );
        }

        AuthorPersistent author = getAuthor(
            book.getAuthor().getAuthorId()
        );

        book.setBookId(null);
        book.setAuthor(author);

        return bookRepository.save(book);
    }

    public BookPersistent updateBook(
            long bookId,
            BookPersistent updatedBook) {

        validateString(updatedBook.getTitle(), "Title");

        if (updatedBook.getAuthor() == null ||
            updatedBook.getAuthor().getAuthorId() == null) {
            throw new IllegalArgumentException(
                "Author ID must not be empty"
            );
        }

        BookPersistent existingBook = getBook(bookId);

        AuthorPersistent author = getAuthor(
            updatedBook.getAuthor().getAuthorId()
        );

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(author);

        return bookRepository.save(existingBook);
    }

    public void deleteBook(long bookId) {
        BookPersistent book = getBook(bookId);
        bookRepository.delete(book);
    }

    public AuthorPersistent createAuthor(
            AuthorPersistent author) {

        validateName(author.getFirstName(), "First name");
        validateName(author.getLastName(), "Last name");

        author.setAuthorId(null);

        return authorRepository.save(author);
    }

    public void deleteAuthor(long authorId) {
        AuthorPersistent author = getAuthor(authorId);

        // Knihy se odstraní automaticky díky CascadeType.ALL.
        authorRepository.delete(author);
    }
}
