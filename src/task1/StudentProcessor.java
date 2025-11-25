package task1;

import java.util.*;
import java.util.stream.Collectors;

public class StudentProcessor {

    static class Student {
        private final String name;
        private final int course;
        private final double gpa;
        private final String specialty;

        public Student(String name, int course, double gpa, String specialty) {
            this.name = name;
            this.course = course;
            this.gpa = gpa;
            this.specialty = specialty;
        }

        public String getName() { return name; }
        public int getCourse() { return course; }
        public double getGpa() { return gpa; }
        public String getSpecialty() { return specialty; }

        @Override
        public String toString() {
            return name + " (Курс " + course + ", GPA: " + String.format("%.2f", gpa) + ")";
        }
    }

    public static List<Student> generateStudents() {

        List<Student> list = new ArrayList<>();

        list.add(new Student("Гульназ", 3, 3.95, "Компьютерная инженерия"));
        list.add(new Student("Алина", 3, 3.90, "Компьютерная инженерия"));
        list.add(new Student("Карина", 3, 3.87, "Компьютерная инженерия"));
        list.add(new Student("Снежана", 3, 3.92, "Компьютерная инженерия"));
        list.add(new Student("Даниил", 3, 3.10, "Компьютерная инженерия"));
        list.add(new Student("Карасай", 3, 2.95, "Компьютерная инженерия"));
        list.add(new Student("Мадияр", 3, 3.20, "Компьютерная инженерия"));
        list.add(new Student("Ерлан", 3, 2.85, "Компьютерная инженерия"));
        list.add(new Student("Адиль", 3, 3.05, "Компьютерная инженерия"));
        list.add(new Student("Искандер", 3, 2.70, "Компьютерная инженерия"));
        list.add(new Student("Александр", 3, 3.25, "Компьютерная инженерия"));
        list.add(new Student("Сундет", 3, 2.88, "Компьютерная инженерия"));

        // — Студенты других курсов (рандом)
        String[] names = {"Алиса","Дмитрий","Елена","Иван","Мария","Тимур","Павел","Жан","Олег","Омар","Руслан"};
        Random rnd = new Random();

        for (int i = 0; i < 15; i++) {
            list.add(new Student(
                    names[rnd.nextInt(names.length)],
                    1 + rnd.nextInt(4),
                    2.0 + rnd.nextDouble() * 2.0,
                    "IT"
            ));
        }

        return list;
    }

    public static void main(String[] args) {

        List<Student> students = generateStudents();

        System.out.println("=== Обработка данных студентов ===\n");

        // 1. Фильтрация
        List<Student> high = students.stream()
                .filter(s -> s.getGpa() > 3.5)
                .sorted(Comparator.comparingDouble(Student::getGpa).reversed())
                .collect(Collectors.toList());

        System.out.println("1. Студенты с GPA > 3.5:");
        high.forEach(s -> System.out.println("- " + s));
        System.out.println("Всего: " + high.size() + " студента\n");

        // 2. Сортировка по имени
        System.out.println("2. Студенты, отсортированные по имени:");
        students.stream()
                .sorted(Comparator.comparing(Student::getName))
                .limit(10) // для красоты как в примере
                .forEach(s -> System.out.println("- " + s));
        System.out.println();

        // 3. Имена студентов 3 курса
        System.out.println("3. Имена студентов 3-го курса:");
        System.out.println(students.stream()
                .filter(s -> s.getCourse() == 3)
                .map(Student::getName)
                .collect(Collectors.toList()));
        System.out.println();

        // 4. Средний GPA
        double avg = students.stream().mapToDouble(Student::getGpa).average().orElse(0);
        System.out.println("4. Средний GPA всех студентов: " + String.format("%.2f", avg));
        System.out.println();

        // 5. Лучший студент
        Student best = students.stream().max(Comparator.comparingDouble(Student::getGpa)).orElse(null);
        System.out.println("5. Студент с максимальным GPA:");
        System.out.println(best + "\n");

        // 6. Группировка по курсам
        System.out.println("6. Студенты по курсам:");
        Map<Integer, Long> grouped = students.stream()
                .collect(Collectors.groupingBy(Student::getCourse, Collectors.counting()));
        grouped.forEach((c, count) -> System.out.println("Курс " + c + ": " + count + " студентов"));
        System.out.println();

        // 7. Статистика курсов
        System.out.println("7. Количество студентов на каждом курсе:");
        System.out.println(grouped);
    }
}
