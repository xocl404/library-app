package com.library;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {
    private Library library;

    @BeforeEach
    void setUp() {
        library = new Library();
    }

    @Test
    void add_duplicateRejected() {
        library.add("Мастер и Маргарита", "Булгаков", 1967);

        assertThrows(IllegalArgumentException.class,
                () -> library.add("Мастер и Маргарита", "Булгаков", 1967));

        assertThrows(IllegalArgumentException.class,
                () -> library.add("мастер и маргарита", "БУЛГАКОВ", 1967));

        assertDoesNotThrow(() -> library.add("Мастер и Маргарита", "Другой Автор", 2000));

        assertEquals(2, library.size());
    }

    @Test
    void remove_existingAndMissing() {
        Book book = library.add("1984", "Оруэлл", 1949);

        Book removed = library.remove(book.getId());
        assertEquals(book.getId(), removed.getId());
        assertEquals("1984", removed.getTitle());
        assertEquals(0, library.size());

        assertThrows(IllegalArgumentException.class, () -> library.remove(book.getId()));
        assertThrows(IllegalArgumentException.class, () -> library.remove(999));
    }

    @Test
    void find_partialCaseInsensitive() {
        library.add("Мастер и Маргарита", "Булгаков", 1967);
        library.add("Собачье сердце", "Булгаков", 1925);
        library.add("1984", "Оруэлл", 1949);

        List<Book> byAuthor = library.find("булгаков");
        assertEquals(2, byAuthor.size());

        List<Book> byTitle = library.find("МАСТЕР");
        assertEquals(1, byTitle.size());
        assertEquals("Мастер и Маргарита", byTitle.get(0).getTitle());

        assertTrue(library.find("Достоевский").isEmpty());
    }

    @Test
    void list_sortOrders() {
        library.add("1984", "Оруэлл", 1949);
        library.add("Мастер и Маргарита", "Булгаков", 1967);
        library.add("Собачье сердце", "Булгаков", 1925);

        List<Book> byYear = library.list("year");
        assertEquals(1925, byYear.get(0).getYear());
        assertEquals(1949, byYear.get(1).getYear());
        assertEquals(1967, byYear.get(2).getYear());

        List<Book> byTitle = library.list("title");
        assertEquals("1984", byTitle.get(0).getTitle());
        assertEquals("Мастер и Маргарита", byTitle.get(1).getTitle());
        assertEquals("Собачье сердце", byTitle.get(2).getTitle());

        List<Book> insertion = library.list("");
        assertEquals("1984", insertion.get(0).getTitle());
        assertEquals("Мастер и Маргарита", insertion.get(1).getTitle());
        assertEquals("Собачье сердце", insertion.get(2).getTitle());

        assertThrows(IllegalArgumentException.class, () -> library.list("unknown"));
    }

    @Test
    void stats_emptyAndFilled() {
        assertEquals("Всего книг: 0", library.stats());

        library.add("Мастер и Маргарита", "Булгаков", 1967);
        library.add("Собачье сердце", "Булгаков", 1925);
        library.add("1984", "Оруэлл", 1949);

        String result = library.stats();
        assertTrue(result.contains("Всего книг: 3"));
        assertTrue(result.contains("Собачье сердце"));
        assertTrue(result.contains("Мастер и Маргарита"));
        assertTrue(result.contains("Булгаков"));
    }

    @Test
    void commandHandler_invalidFormats() {
        CommandHandler handler = new CommandHandler();

        assertTrue(handler.handle("ADD").contains("Ошибка"));
        assertTrue(handler.handle("ADD ;Автор;2000").contains("Ошибка"));
        assertTrue(handler.handle("ADD Название;Автор;abc").contains("Ошибка"));
        assertTrue(handler.handle("REMOVE").contains("Ошибка"));
        assertTrue(handler.handle("REMOVE abc").contains("Ошибка"));
        assertTrue(handler.handle("FIND").contains("Ошибка"));
        assertTrue(handler.handle("UNKNOWN").contains("Неизвестная команда"));
        assertTrue(handler.handle("STATS foo").contains("Ошибка"));
        assertTrue(handler.handle("EXIT foo").contains("Ошибка"));

        assertNull(handler.handle("EXIT"));
    }
}
