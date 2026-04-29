package com.library;

import java.util.*;
import java.util.stream.Collectors;

public class Library {
    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private int nextId = 1;

    public Book add(String title, String author, int year) {
        boolean exists = books.values().stream().anyMatch(b ->
                b.getTitle().equalsIgnoreCase(title) && b.getAuthor().equalsIgnoreCase(author));
        if (exists) {
            throw new IllegalArgumentException("Книга \"" + title + "\" автора " + author + " уже есть в библиотеке");
        }
        Book book = new Book(nextId++, title, author, year);
        books.put(book.getId(), book);
        return book;
    }

    public Book remove(int id) {
        Book book = books.remove(id);
        if (book == null) {
            throw new IllegalArgumentException("Книга с ID " + id + " не найдена");
        }
        return book;
    }

    public List<Book> list(String sort) {
        List<Book> result = new ArrayList<>(books.values());
        switch (sort) {
            case "title"  -> result.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
            case "author" -> result.sort((a, b) -> a.getAuthor().compareToIgnoreCase(b.getAuthor()));
            case "year"   -> result.sort(Comparator.comparingInt(Book::getYear));
            case ""       -> {}
            default       -> throw new IllegalArgumentException("Неизвестный параметр сортировки: " + sort + ". Допустимые значения: title, author, year");
        }
        return result;
    }

    public List<Book> find(String query) {
        String q = query.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q)
                          || b.getAuthor().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public String stats() {
        if (books.isEmpty()) {
            return "Всего книг: 0";
        }

        Book oldest = Collections.min(books.values(), Comparator.comparingInt(Book::getYear));
        Book newest = Collections.max(books.values(), Comparator.comparingInt(Book::getYear));

        Map<String, List<Book>> byAuthor = books.values().stream()
                .collect(Collectors.groupingBy(b -> b.getAuthor().toLowerCase()));

        String top3 = byAuthor.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().size(), a.getValue().size()))
                .limit(3)
                .map(e -> "  " + e.getValue().get(0).getAuthor() + " — " + e.getValue().size() + " кн.")
                .collect(Collectors.joining("\n"));

        return String.format(
                "Всего книг: %d\nСамая старая: %s\nСамая новая: %s\nТоп-3 авторов:\n%s",
                books.size(), oldest, newest, top3);
    }

    public int size() {
        return books.size();
    }
}
