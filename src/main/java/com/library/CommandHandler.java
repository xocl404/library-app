package com.library;

import java.util.List;

public class CommandHandler {
    private final Library library = new Library();

    public String handle(String input) {
        String line = input.strip();
        if (line.isEmpty()) return "";

        int space = line.indexOf(' ');
        String cmd  = space == -1 ? line : line.substring(0, space);
        String args = space == -1 ? "" : line.substring(space + 1).strip();

        return switch (cmd.toUpperCase()) {
            case "ADD"    -> handleAdd(args);
            case "REMOVE" -> handleRemove(args);
            case "LIST"   -> handleList(args);
            case "FIND"   -> handleFind(args);
            case "STATS"  -> args.isEmpty() ? library.stats() : "Ошибка: команда STATS не принимает аргументов";
            case "EXIT"   -> args.isEmpty() ? null : "Ошибка: команда EXIT не принимает аргументов";
            default       -> "Неизвестная команда: " + cmd;
        };
    }

    private String handleAdd(String args) {
        String[] parts = args.split(";", -1);
        if (parts.length != 3 || parts[0].isBlank() || parts[1].isBlank() || parts[2].isBlank()) {
            return "Ошибка: формат — ADD <название>;<автор>;<год>";
        }
        String title  = parts[0].strip();
        String author = parts[1].strip();
        int year;
        try {
            year = Integer.parseInt(parts[2].strip());
        } catch (NumberFormatException e) {
            return "Ошибка: год должен быть числом";
        }
        try {
            return "Добавлено: " + library.add(title, author, year);
        } catch (IllegalArgumentException e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    private String handleRemove(String args) {
        if (args.isBlank()) {
            return "Ошибка: формат - REMOVE <id>";
        }
        int id;
        try {
            id = Integer.parseInt(args);
        } catch (NumberFormatException e) {
            return "Ошибка: ID должен быть числом";
        }
        try {
            return "Удалено: " + library.remove(id);
        } catch (IllegalArgumentException e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    private String handleList(String args) {
        try {
            List<Book> result = library.list(args.toLowerCase());
            if (result.isEmpty()) return "Список книг пуст";
            StringBuilder sb = new StringBuilder();
            for (Book b : result) sb.append(b).append('\n');
            return sb.toString().stripTrailing();
        } catch (IllegalArgumentException e) {
            return "Ошибка: " + e.getMessage();
        }
    }

    private String handleFind(String args) {
        if (args.isBlank()) {
            return "Ошибка: формат - FIND <запрос>";
        }
        List<Book> result = library.find(args);
        if (result.isEmpty()) return "Ничего не найдено по запросу: \"" + args + "\"";
        StringBuilder sb = new StringBuilder();
        for (Book b : result) sb.append(b).append('\n');
        return sb.toString().stripTrailing();
    }
}
