package task2;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class StreamPerformanceComparison {

    private static final int DATA_SIZE = 10_000_000;

    public static void main(String[] args) {

        System.out.println("=== Сравнение производительности потоков ===\n");
        System.out.println("Размер данных: " + String.format("%,d", DATA_SIZE));
        System.out.println("Количество процессоров: " +
                Runtime.getRuntime().availableProcessors() + "\n");

        // Генерация данных
        List<Integer> numbers = new Random().ints(DATA_SIZE, 1, 1_000_000)
                .boxed().collect(Collectors.toList());

        // Прогрев JVM
        warmUp(numbers);

        // Тесты
        testFiltering(numbers);
        testSquareAndSum(numbers);
        testPrimeNumbers();
    }

    // Прогрев JVM
    private static void warmUp(List<Integer> numbers) {
        numbers.stream().filter(n -> n % 2 == 0).count();
        numbers.parallelStream().filter(n -> n % 2 == 0).count();
    }

    // 1. Фильтрация четных чисел
    private static void testFiltering(List<Integer> numbers) {
        System.out.println("--- Операция 1: Фильтрация чётных чисел ---");

        long startSeq = System.currentTimeMillis();
        long resultSeq = numbers.stream().filter(n -> n % 2 == 0).count();
        long timeSeq = System.currentTimeMillis() - startSeq;

        long startPar = System.currentTimeMillis();
        long resultPar = numbers.parallelStream().filter(n -> n % 2 == 0).count();
        long timePar = System.currentTimeMillis() - startPar;

        printResults("Последовательный поток", resultSeq, timeSeq);
        printResults("Параллельный поток", resultPar, timePar);
        printSpeedup(timeSeq, timePar);
        System.out.println();
    }

    // 2. Возведение в квадрат и суммирование
    private static void testSquareAndSum(List<Integer> numbers) {
        System.out.println("--- Операция 2: Возведение в квадрат и суммирование ---");

        long startSeq = System.currentTimeMillis();
        long resultSeq = numbers.stream().mapToLong(n -> (long) n * n).sum();
        long timeSeq = System.currentTimeMillis() - startSeq;

        long startPar = System.currentTimeMillis();
        long resultPar = numbers.parallelStream().mapToLong(n -> (long) n * n).sum();
        long timePar = System.currentTimeMillis() - startPar;

        printResults("Последовательный поток", resultSeq, timeSeq);
        printResults("Параллельный поток", resultPar, timePar);
        printSpeedup(timeSeq, timePar);
        System.out.println();
    }

    // 3. Поиск простых чисел
    private static void testPrimeNumbers() {
        System.out.println("--- Операция 3: Поиск простых чисел (1–100,000) ---");

        int limit = 100_000;

        long startSeq = System.currentTimeMillis();
        long resultSeq = IntStream.rangeClosed(1, limit)
                .filter(StreamPerformanceComparison::isPrime)
                .count();
        long timeSeq = System.currentTimeMillis() - startSeq;

        long startPar = System.currentTimeMillis();
        long resultPar = IntStream.rangeClosed(1, limit)
                .parallel()
                .filter(StreamPerformanceComparison::isPrime)
                .count();
        long timePar = System.currentTimeMillis() - startPar;

        printResults("Последовательный поток", resultSeq, timeSeq);
        printResults("Параллельный поток", resultPar, timePar);
        printSpeedup(timeSeq, timePar);
        System.out.println();
    }

    // Вспомогательные методы
    private static boolean isPrime(int n) {
        if (n < 2) return false;
        return IntStream.rangeClosed(2, (int) Math.sqrt(n))
                .noneMatch(d -> n % d == 0);
    }

    private static void printResults(String label, long result, long time) {
        System.out.println(label + ":");
        System.out.println(" Результат: " + result);
        System.out.println(" Время: " + time + " мс");
    }

    private static void printSpeedup(long seq, long par) {
        double speedup = (double) seq / par;
        System.out.printf("Ускорение: %.2fx\n", speedup);
    }
}
