
package utb.fai.soapservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.*;

import utb.fai.soapservice.Model.AuthorPersistent;
import utb.fai.soapservice.Model.BookPersistent;

import com.example.book_web_service.*;

@Endpoint
public class LibraryEndpoint {

    private static final String NAMESPACE_URI =
        "http://example.com/book-web-service";

    @Autowired
    private LibraryService libraryService;

    // Převod databázového autora na SOAP objekt.
    private Author toSoapAuthor(AuthorPersistent persistent) {

        Author author = new Author();

        author.setAuthorId(persistent.getAuthorId());
        author.setFirstName(persistent.getFirstName());
        author.setLastName(persistent.getLastName());

        return author;
    }

    // Převod databázové knihy na SOAP objekt.
    private Book toSoapBook(BookPersistent persistent) {

        Book book = new Book();

        book.setBookId(persistent.getBookId());
        book.setTitle(persistent.getTitle());
        book.setAuthorId(
            persistent.getAuthor().getAuthorId()
        );
        book.setAuthor(toSoapAuthor(persistent.getAuthor()));

        return book;
    }

    // Převod SOAP autora na databázovou entitu.
    private AuthorPersistent toPersistentAuthor(Author author) {

        AuthorPersistent persistent = new AuthorPersistent();

        persistent.setFirstName(author.getFirstName());
        persistent.setLastName(author.getLastName());

        return persistent;
    }

    // GET BOOK

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "getBookRequest"
    )
    @ResponsePayload
    public GetBookResponse getBook(
            @RequestPayload GetBookRequest request) {

        BookPersistent persistent =
            libraryService.getBook(request.getBookId());

        GetBookResponse response = new GetBookResponse();

        response.setBook(toSoapBook(persistent));

        return response;
    }

    // CREATE BOOK

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "createBookRequest"
    )
    @ResponsePayload
    public CreateBookResponse createBook(
            @RequestPayload CreateBookRequest request) {

        Book soapBook = request.getBook();

        BookPersistent persistent = new BookPersistent();

        persistent.setTitle(soapBook.getTitle());

        AuthorPersistent author = new AuthorPersistent();
        author.setAuthorId(soapBook.getAuthorId());

        persistent.setAuthor(author);

        BookPersistent saved =
            libraryService.createBook(persistent);

        CreateBookResponse response =
            new CreateBookResponse();

        response.setBook(toSoapBook(saved));

        return response;
    }

    // UPDATE BOOK

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "updateBookRequest"
    )
    @ResponsePayload
    public UpdateBookResponse updateBook(
            @RequestPayload UpdateBookRequest request) {

        Book soapBook = request.getBook();

        BookPersistent persistent = new BookPersistent();

        persistent.setTitle(soapBook.getTitle());

        AuthorPersistent author = new AuthorPersistent();
        author.setAuthorId(soapBook.getAuthorId());

        persistent.setAuthor(author);

        BookPersistent updated = libraryService.updateBook(
            request.getBookId(),
            persistent
        );

        UpdateBookResponse response =
            new UpdateBookResponse();

        response.setBook(toSoapBook(updated));

        return response;
    }

    // DELETE BOOK

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "deleteBookRequest"
    )
    @ResponsePayload
    public DeleteBookResponse deleteBook(
            @RequestPayload DeleteBookRequest request) {

        libraryService.deleteBook(request.getBookId());

        DeleteBookResponse response =
            new DeleteBookResponse();

        response.setMessage("Book successfully deleted");

        return response;
    }

    // GET AUTHOR

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "getAuthorRequest"
    )
    @ResponsePayload
    public GetAuthorResponse getAuthor(
            @RequestPayload GetAuthorRequest request) {

        AuthorPersistent persistent =
            libraryService.getAuthor(request.getAuthorId());

        GetAuthorResponse response =
            new GetAuthorResponse();

        response.setAuthor(toSoapAuthor(persistent));

        return response;
    }

    // CREATE AUTHOR

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "createAuthorRequest"
    )
    @ResponsePayload
    public CreateAuthorResponse createAuthor(
            @RequestPayload CreateAuthorRequest request) {

        AuthorPersistent persistent =
            toPersistentAuthor(request.getAuthor());

        AuthorPersistent saved =
            libraryService.createAuthor(persistent);

        CreateAuthorResponse response =
            new CreateAuthorResponse();

        response.setAuthor(toSoapAuthor(saved));

        return response;
    }

    // DELETE AUTHOR

    @PayloadRoot(
        namespace = NAMESPACE_URI,
        localPart = "deleteAuthorRequest"
    )
    @ResponsePayload
    public DeleteAuthorResponse deleteAuthor(
            @RequestPayload DeleteAuthorRequest request) {

        libraryService.deleteAuthor(request.getAuthorId());

        DeleteAuthorResponse response =
            new DeleteAuthorResponse();

        response.setMessage(
            "Author and associated books successfully deleted"
        );

        return response;
    }
}
