package com.practice.library.book.dto;

import com.practice.library.book.domain.Book;
import com.practice.library.support.BookMother;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BookMapperTest {

    private final BookMapper mapper = new BookMapper();

    @Test
    void toEntity_trimsFieldsAndSetsAvailableCopiesEqualToTotal() {
        CreateBookRequest request = new CreateBookRequest("  Title  ", "  Author  ", "  ISBN  ", 10);

        Book book = mapper.toEntity(request);

        assertEquals("Title", book.getTitle());
        assertEquals("Author", book.getAuthor());
        assertEquals("ISBN", book.getIsbn());
        assertEquals(10, book.getTotalCopies());
        assertEquals(10, book.getAvailableCopies());
    }

    @Test
    void toResponse_mapsAllFields() {
        Book book = BookMother.aBook();

        BookResponse response = mapper.toResponse(book);

        assertEquals(book.getId(), response.id());
        assertEquals(book.getTitle(), response.title());
        assertEquals(book.getAuthor(), response.author());
        assertEquals(book.getIsbn(), response.isbn());
        assertEquals(book.getTotalCopies(), response.totalCopies());
        assertEquals(book.getAvailableCopies(), response.availableCopies());
        assertEquals(book.isDeleted(), response.deleted());
    }

    @Test
    void toListResponse_mapsEachBook() {
        List<Book> books = BookMother.aBookList();

        List<BookResponse> responses = mapper.toListResponse(books);

        assertEquals(books.size(), responses.size());
        assertEquals(books.get(0).getTitle(), responses.get(0).title());
        assertEquals(books.get(1).getTitle(), responses.get(1).title());
    }

    @Test
    void updateBook_trimsFieldsAndRecalculatesAvailableCopies() {
        Book book = new Book(1L, "Old", "Old", "OLD-ISBN", 10);
        book.setAvailableCopies(6);
        UpdateBookRequest request = new UpdateBookRequest("  New Title  ", "  New Author  ", "  NEW-ISBN  ", 12);

        mapper.updateBook(book, request);

        assertEquals("New Title", book.getTitle());
        assertEquals("New Author", book.getAuthor());
        assertEquals("NEW-ISBN", book.getIsbn());
        assertEquals(12, book.getTotalCopies());
        assertEquals(8, book.getAvailableCopies());
    }
}