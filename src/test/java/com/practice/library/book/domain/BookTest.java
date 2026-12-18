package com.practice.library.book.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void hasAvailableCopies_returnsTrueWhenAvailableCopiesGreaterThanZero() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 10);
        book.setAvailableCopies(1);

        assertTrue(book.hasAvailableCopies());
    }

    @Test
    void hasAvailableCopies_returnsFalseWhenAvailableCopiesIsZero() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 10);
        book.setAvailableCopies(0);

        assertFalse(book.hasAvailableCopies());
    }

    @Test
    void canReturnCopy_returnsTrueWhenAvailableCopiesLessThanTotalCopies() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 5);
        book.setAvailableCopies(3);

        assertTrue(book.canReturnCopy());
    }

    @Test
    void canReturnCopy_returnsFalseWhenAvailableCopiesEqualsTotalCopies() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 5);
        book.setAvailableCopies(5);

        assertFalse(book.canReturnCopy());
    }

    @Test
    void returnCopy_incrementsAvailableCopies() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 5);
        book.setAvailableCopies(2);

        book.returnCopy();

        assertEquals(3, book.getAvailableCopies());
    }

    @Test
    void loanCopy_decrementsAvailableCopies() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 5);
        book.setAvailableCopies(2);

        book.loanCopy();

        assertEquals(1, book.getAvailableCopies());
    }

    @Test
    void updateAvailableCopies_recalculatesBasedOnNewTotal() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 10);
        book.setAvailableCopies(6);

        book.updateAvailableCopies(12);

        assertEquals(8, book.getAvailableCopies());
    }

    @Test
    void delete_setsDeletedFlagTrue() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 5);

        book.delete();

        assertTrue(book.isDeleted());
    }

    @Test
    void undelete_setsDeletedFlagFalse() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 5);
        book.delete();

        book.undelete();

        assertFalse(book.isDeleted());
    }

    @Test
    void getLoanedCopies_returnsTotalMinusAvailable() {
        Book book = new Book(1L, "Title", "Author", "ISBN", 10);
        book.setAvailableCopies(4);

        assertEquals(6, book.getLoanedCopies());
    }
}