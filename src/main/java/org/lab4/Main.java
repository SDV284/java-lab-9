package org.lab4;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.Comparator;

public class Main {
    private static Store myStore = new Store();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        myStore.setInventory(FileService.loadFromFile());
        System.out.println("Базу даних завантажено. Товарів у списку: " + myStore.getInventory().size());

        boolean exit = false;
        while (!exit) {
            System.out.println("\n=== МЕНЮ ===");
            System.out.println("1. Пошук | 2. Додати | 3. Змінити | 4. Видалити | 5. Весь склад | 6. Відсортований список | 7. Вихід");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> searchMenu();
                case "2" -> createDeviceMenu();
                case "3" -> updateMenu();
                case "4" -> deleteMenu();
                case "5" -> showInventory(myStore.getInventory());
                case "6" -> sortingSubMenu();
                case "7" -> {
                    FileService.saveToFile(myStore.getInventory());
                    exit = true;
                }
                default -> System.out.println("Невірний вибір.");
            }
        }
    }

    private static void createDeviceMenu() {
        System.out.println("\n--- Оберіть тип пристрою ---");
        System.out.println("1. SmartPhone | 2. KeypadPhone | 3. RuggedPhone | 4. FoldableSmartphone");
        String typeChoice = scanner.nextLine();

        try {
            System.out.print("Бренд: "); String b = scanner.nextLine();
            System.out.print("Модель: "); String m = scanner.nextLine();
            System.out.print("Ціна: "); double p = Double.parseDouble(scanner.nextLine());

            System.out.print("Кількість одиниць: ");
            int q = Integer.parseInt(scanner.nextLine());

            Phone phone = null;
            switch (typeChoice) {
                case "1" -> {
                    System.out.print("Екран: "); double s = Double.parseDouble(scanner.nextLine());
                    System.out.print("ОС: "); String os = scanner.nextLine();
                    phone = new SmartPhone(b, m, p, s, os);
                }
                case "2" -> {
                    System.out.print("Ліхтарик (true/false): "); boolean f = Boolean.parseBoolean(scanner.nextLine());
                    phone = new KeypadPhone(b, m, p, f);
                }
                case "3" -> {
                    System.out.print("IP Рейтинг (число): "); int ip = Integer.parseInt(scanner.nextLine());
                    phone = new RuggedPhone(b, m, p, ip);
                }
                case "4" -> {
                    System.out.print("Екран: "); double s = Double.parseDouble(scanner.nextLine());
                    System.out.print("ОС: "); String os = scanner.nextLine();
                    System.out.print("Цикли згинання: "); int c = Integer.parseInt(scanner.nextLine());
                    phone = new FoldableSmartPhone(b, m, p, s, os, c);
                }
                default -> System.out.println("Невірний тип пристрою.");
            }

            if (phone != null) {
                myStore.addNewPhone(phone, q);
                System.out.println("Товар успішно додано/оновлено на складі.");
            }
        } catch (Exception e) {
            System.out.println("Помилка: Некоректний формат даних. Спробуйте ще раз.");
        }
    }

    private static void deleteMenu() {
        System.out.print("Введіть UUID об'єкта для видалення: ");
        String uuidStr = scanner.nextLine();
        StoreItem item = myStore.findByUuid(uuidStr);

        if (item != null) {
            System.out.print("Ви впевнені, що хочете видалити " + item.getPhone().getModel() + "? (y/n): ");
            if (scanner.nextLine().equalsIgnoreCase("y")) {
                if (myStore.delete(item.getPhone())) {
                    System.out.println("Об'єкт успішно видалено.");
                }
            } else {
                System.out.println("Видалення скасовано.");
            }
        } else {
            System.out.println("Помилка: Об'єкт не знайдено.");
        }
    }

    private static void updateMenu() {
        System.out.print("Введіть UUID об'єкта для модифікації: ");
        String uuidStr = scanner.nextLine();
        StoreItem item = myStore.findByUuid(uuidStr);

        if (item == null) {
            System.out.println("Об'єкт не знайдено.");
            return;
        }

        Phone oldPhone = item.getPhone();

        System.out.println("Що змінити? 1.Бренд 2.Модель 3.Ціна");
        String attr = scanner.nextLine();

        try {
            switch (attr) {
                case "1" -> {
                    System.out.print("Новий бренд: ");
                    oldPhone.setBrand(scanner.nextLine());
                }
                case "2" -> {
                    System.out.print("Нова модель: ");
                    oldPhone.setModel(scanner.nextLine());
                }
                case "3" -> {
                    System.out.print("Нова ціна: ");
                    oldPhone.setPrice(Double.parseDouble(scanner.nextLine()));
                }
            }
            System.out.println("Дані успішно оновлено через сетери об'єкта.");
        } catch (Exception e) {
            System.out.println("Помилка при оновленні: " + e.getMessage());
        }
    }

    private static void showInventory(ArrayList<StoreItem> items) {
        if (items.isEmpty()) {
            System.out.println("Список об'єктів порожній.");
        } else {
            System.out.println("\n--- Вміст списку ---");
            for (StoreItem item : items) {
                System.out.println(item);
            }
        }
    }

    private static void sortingSubMenu() {
        System.out.println("\nОберіть критерій сортування:");
        System.out.println("1. За ціною (від дешевих)");
        System.out.println("2. За назвою моделі (А-Я)");
        System.out.println("3. За кількістю на складі (від більшого)");
        System.out.println("0. Повернутися");

        String choice = scanner.nextLine();
        ArrayList<StoreItem> result = null;

        switch (choice) {
            case "1" -> result = myStore.getSortedInventory((o1, o2) ->
                    Double.compare(o1.getPhone().getPrice(), o2.getPhone().getPrice()));

            case "2" -> result = myStore.getSortedInventory((o1, o2) ->
                    o1.getPhone().getModel().compareToIgnoreCase(o2.getPhone().getModel()));

            case "3" -> result = myStore.getSortedInventory((o1, o2) ->
                    Integer.compare(o2.getQuantity(), o1.getQuantity()));

            case "0" -> { return; }
            default -> System.out.println("Невірний вибір.");
        }
        if (result != null) showInventory(result);
    }

    private static void searchMenu() {
        System.out.println("1. За брендом | 2. За ціною");
        String choice = scanner.nextLine();
        if (choice.equals("1")) {
            System.out.print("Бренд: ");
            String brand = scanner.nextLine();
            ArrayList<StoreItem> results = myStore.findByBrand(brand);
            for (StoreItem res : results) System.out.println(res);
        }
        if (choice.equals("2")) {
            System.out.print("Мінімальна ціна: ");
            double min = Double.parseDouble(scanner.nextLine());
            System.out.print("Максимальна ціна: ");
            double max = Double.parseDouble(scanner.nextLine());
            ArrayList<StoreItem> results = myStore.findByPriceRange(min, max);
            for (StoreItem res : results) System.out.println(res);
        }
    }
}