package task3;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class SalesAnalyzer {

    static class Sale {
        private final String product;
        private final String category;
        private final double price;
        private final int quantity;
        private final LocalDate date;

        public Sale(String product, String category, double price, int quantity, LocalDate date) {
            this.product = product;
            this.category = category;
            this.price = price;
            this.quantity = quantity;
            this.date = date;
        }

        public String getProduct() { return product; }
        public String getCategory() { return category; }
        public double getPrice() { return price; }
        public int getQuantity() { return quantity; }
        public LocalDate getDate() { return date; }

        public double getTotalAmount() {
            return price * quantity;
        }

        @Override
        public String toString() {
            return String.format("%s (%s) - %,.2f₸ x %d = %,.2f₸",
                    product, category, price, quantity, getTotalAmount());
        }
    }

    public static void main(String[] args) {

        System.out.println("=== Анализ данных о продажах ===\n");

        List<Sale> sales = generateSales();

        System.out.println("Всего продаж: " + sales.size());

        // 1. Общая сумма продаж
        double total = sales.stream()
                .mapToDouble(Sale::getTotalAmount)
                .sum();
        System.out.printf("1. Общая сумма продаж: %,.2f₸\n\n", total);

        // 2. Продажи по категориям
        System.out.println("2. Продажи по категориям:");
        Map<String, Double> byCategory = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::getCategory,
                        Collectors.summingDouble(Sale::getTotalAmount)
                ));
        byCategory.forEach((cat, sum) ->
                System.out.printf("%s: %,.2f₸\n", cat, sum));
        System.out.println();

        // 3. Самый продаваемый товар
        System.out.println("3. Самый продаваемый товар:");
        Map<String, Integer> productCount = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::getProduct,
                        Collectors.summingInt(Sale::getQuantity)
                ));

        String mostSold = productCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .get().getKey();

        int count = productCount.get(mostSold);

        double avgPrice = sales.stream()
                .filter(s -> s.getProduct().equals(mostSold))
                .mapToDouble(Sale::getPrice)
                .average().orElse(0);

        System.out.printf("%s - %,.2f₸ x %d = %,.2f₸\n\n",
                mostSold, avgPrice, count, avgPrice * count);

        // 4. Средняя цена по категориям
        System.out.println("4. Средняя цена по категориям:");
        Map<String, Double> avgCategory = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::getCategory,
                        Collectors.averagingDouble(Sale::getPrice)
                ));

        avgCategory.forEach((cat, avg) ->
                System.out.printf("%s: %,.2f₸\n", cat, avg));
        System.out.println();

        // 5. Топ-5 продаж
        System.out.println("5. Топ-5 самых дорогих продаж:");
        sales.stream()
                .sorted(Comparator.comparingDouble(Sale::getTotalAmount).reversed())
                .limit(5)
                .forEach(s -> System.out.println(s));
        System.out.println();

        // 6. Количество продаж по категориям
        System.out.println("6. Количество продаж по категориям:");
        Map<String, Long> countByCat = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::getCategory,
                        Collectors.counting()
                ));
        countByCat.forEach((c, v) ->
                System.out.println(c + ": " + v + " продаж"));
        System.out.println();

        // 7. Статистика цен
        System.out.println("7. Статистика по ценам:");
        DoubleSummaryStatistics stats = sales.stream()
                .mapToDouble(Sale::getPrice)
                .summaryStatistics();

        System.out.printf("Минимальная цена: %,.2f₸\n", stats.getMin());
        System.out.printf("Максимальная цена: %,.2f₸\n", stats.getMax());
        System.out.printf("Средняя цена: %,.2f₸\n", stats.getAverage());
        System.out.println("Общее количество товаров: " + sales.size());
    }

    // Генератор данных
    private static List<Sale> generateSales() {
        List<Sale> list = new ArrayList<>();
        Random rnd = new Random();

        String[] categories = {"Электроника", "Одежда", "Продукты", "Книги"};
        String[][] products = {
                {"Ноутбук", "Телевизор", "Планшет", "Смартфон", "Наушники"},
                {"Куртка", "Футболка", "Джинсы", "Пальто", "Рубашка"},
                {"Хлеб", "Молоко", "Сыр", "Сок", "Мясо"},
                {"Комикс", "Учебник", "Роман", "Детектив", "Энциклопедия"}
        };

        double[][] priceRanges = {
                {85_000, 120_000},   // Электроника
                {3_000, 15_000},     // Одежда
                {350, 5_000},        // Продукты
                {1_500, 8_000}       // Книги
        };

        for (int i = 0; i < 150; i++) {
            int catIndex = rnd.nextInt(categories.length);
            String category = categories[catIndex];
            String product = products[catIndex][rnd.nextInt(products[catIndex].length)];

            double min = priceRanges[catIndex][0];
            double max = priceRanges[catIndex][1];
            double price = min + rnd.nextDouble() * (max - min);

            int quantity = 1 + rnd.nextInt(5);
            LocalDate date = LocalDate.now().minusDays(rnd.nextInt(30));

            list.add(new Sale(product, category, price, quantity, date));
        }
        return list;
    }
}
