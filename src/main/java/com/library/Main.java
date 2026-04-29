package com.library;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        CommandHandler handler = new CommandHandler();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Библиотека запущена. Доступные команды: ADD, REMOVE, LIST, FIND, STATS, EXIT");

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String result = handler.handle(line);
            if (result == null) {
                System.out.println("До свидания!");
                break;
            }
            if (!result.isEmpty()) {
                System.out.println(result);
            }
        }
    }
}
