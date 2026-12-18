import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SchoolSearch {
    private static final String FILE_NAME = "students.txt";
    private final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        SchoolSearch app = new SchoolSearch();
        if (!app.loadData()) {
            System.out.println("Помилка: файл " + FILE_NAME + " недоступний / має некоректний формат.");
            return;
        }
        app.runInteractive();
    }

    // Зчитування даних із students.txt
    private boolean loadData() {
        Path path = Paths.get(FILE_NAME);
        if (!Files.exists(path)) return false;

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length != 7) return false;
                students.add(new Student(
                        parts[0].trim(), parts[1].trim(),
                        Integer.parseInt(parts[2].trim()),
                        Integer.parseInt(parts[3].trim()),
                        Integer.parseInt(parts[4].trim()),
                        parts[5].trim(), parts[6].trim()
                ));
            }
            return true;
        } catch (IOException | NumberFormatException e) {
            return false;
        }
    }

    // Збереження змін у students.txt
    private void saveData() {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(FILE_NAME), StandardCharsets.UTF_8)) {
            for (Student s : students) {
                bw.write(s.toCsvLine());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка збереження файлу.");
        }
    }

    private void runInteractive() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Завантажено записів: " + students.size());
        System.out.println("Команди: S[tudent]: <прізвище> [B[us]], T[eacher]: <прізвище>, " +
                "C[lassroom]: <номер>, B[us]: <номер>, G[rade]: <рівень>, " +
                "A[dd], U[pdate], D[elete], Q[uit]");

        while (true) {
            System.out.print("\n> ");
            if (!scanner.hasNextLine()) break;
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;

            if (input.equals("Q") || input.equals("Quit")) {
                System.out.println("Завершення роботи.");
                break;
            } else if (input.startsWith("S:") || input.startsWith("Student:")) {
                handleStudent(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("T:") || input.startsWith("Teacher:")) {
                handleTeacher(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("C:") || input.startsWith("Classroom:")) {
                handleClassroom(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("B:") || input.startsWith("Bus:")) {
                handleBus(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("G:") || input.startsWith("Grade:")) {
                handleGrade(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.equals("A") || input.equals("Add")) {
                handleAdd(scanner);
            } else if (input.equals("U") || input.equals("Update")) {
                handleUpdate(scanner);
            } else if (input.equals("D") || input.equals("Delete")) {
                handleDelete(scanner);
            } else {
                System.out.println("Невідома команда. Спробуйте ще раз.");
            }
        }
    }

    // R4 та R5: S[tudent]: <lastname> [B[us]]
    private void handleStudent(String args) {
        String[] parts = args.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return;
        String lastName = parts[0];
        boolean busOnly = parts.length > 1 && (parts[1].equals("B") || parts[1].equals("Bus"));

        long start = System.nanoTime();
        List<Student> found = new ArrayList<>();
        for (Student s : students) {
            if (s.getLastName().equals(lastName)) found.add(s);
        }
        long elapsedNs = System.nanoTime() - start;

        for (Student s : found) {
            if (busOnly) {
                System.out.printf("%s %s | Автобус: %d%n", s.getLastName(), s.getFirstName(), s.getBus());
            } else {
                System.out.printf("%s %s | Рівень: %d | Клас: %d | Викладач: %s %s%n",
                        s.getLastName(), s.getFirstName(), s.getGrade(), s.getClassroom(),
                        s.getTeacherLastName(), s.getTeacherFirstName());
            }
        }
        printTime(found.size(), elapsedNs);
    }

    // R6: T[eacher]: <lastname>
    private void handleTeacher(String lastName) {
        long start = System.nanoTime();
        List<Student> found = new ArrayList<>();
        for (Student s : students) {
            if (s.getTeacherLastName().equals(lastName)) found.add(s);
        }
        long elapsedNs = System.nanoTime() - start;

        for (Student s : found) {
            System.out.printf("%s %s%n", s.getLastName(), s.getFirstName());
        }
        printTime(found.size(), elapsedNs);
    }

    // R7: C[lassroom]: <number>
    private void handleClassroom(String arg) {
        int room;
        try { room = Integer.parseInt(arg); } catch (NumberFormatException e) { return; }

        long start = System.nanoTime();
        List<Student> found = new ArrayList<>();
        for (Student s : students) {
            if (s.getClassroom() == room) found.add(s);
        }
        long elapsedNs = System.nanoTime() - start;

        for (Student s : found) {
            System.out.printf("%s %s%n", s.getLastName(), s.getFirstName());
        }
        printTime(found.size(), elapsedNs);
    }

    // R8: B[us]: <number>
    private void handleBus(String arg) {
        int bus;
        try { bus = Integer.parseInt(arg); } catch (NumberFormatException e) { return; }

        long start = System.nanoTime();
        List<Student> found = new ArrayList<>();
        for (Student s : students) {
            if (s.getBus() == bus) found.add(s);
        }
        long elapsedNs = System.nanoTime() - start;

        for (Student s : found) {
            System.out.printf("%s %s | Рівень: %d | Клас: %d%n",
                    s.getLastName(), s.getFirstName(), s.getGrade(), s.getClassroom());
        }
        printTime(found.size(), elapsedNs);
    }

    // Пошук за рівнем класу (Grade) — пункт 5 таблиці порівняння
    private void handleGrade(String arg) {
        int grade;
        try { grade = Integer.parseInt(arg); } catch (NumberFormatException e) { return; }

        long start = System.nanoTime();
        List<Student> found = new ArrayList<>();
        for (Student s : students) {
            if (s.getGrade() == grade) found.add(s);
        }
        long elapsedNs = System.nanoTime() - start;

        for (Student s : found) {
            System.out.printf("%s %s | Клас: %d%n", s.getLastName(), s.getFirstName(), s.getClassroom());
        }
        printTime(found.size(), elapsedNs);
    }

    // CRUD: Додавання студента
    private void handleAdd(Scanner sc) {
        try {
            System.out.print("Введіть рядок (StLast,StFirst,Grade,Classroom,Bus,TLast,TFirst): ");
            String[] p = sc.nextLine().split(",");
            if (p.length != 7) { System.out.println("Некоректний формат."); return; }
            long start = System.nanoTime();
            students.add(new Student(p[0].trim(), p[1].trim(),
                    Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim()),
                    Integer.parseInt(p[4].trim()), p[5].trim(), p[6].trim()));
            saveData();
            long elapsedNs = System.nanoTime() - start;
            System.out.printf("Студента додано. Час операції: %.3f мс%n", elapsedNs / 1_000_000.0);
        } catch (Exception e) {
            System.out.println("Помилка введення даних.");
        }
    }

    // CRUD: Оновлення даних студента
    private void handleUpdate(Scanner sc) {
        try {
            System.out.print("Прізвище та ім'я студента для оновлення (через пробіл): ");
            String[] name = sc.nextLine().trim().split("\\s+");
            if (name.length < 2) return;
            System.out.print("Новий маршрут автобуса: ");
            int newBus = Integer.parseInt(sc.nextLine().trim());

            long start = System.nanoTime();
            int updated = 0;
            for (Student s : students) {
                if (s.getLastName().equals(name[0]) && s.getFirstName().equals(name[1])) {
                    s.setBus(newBus);
                    updated++;
                }
            }
            if (updated > 0) saveData();
            long elapsedNs = System.nanoTime() - start;
            System.out.printf("Оновлено записів: %d. Час операції: %.3f мс%n", updated, elapsedNs / 1_000_000.0);
        } catch (Exception e) {
            System.out.println("Помилка оновлення.");
        }
    }

    // CRUD: Видалення студента
    private void handleDelete(Scanner sc) {
        System.out.print("Прізвище та ім'я студента для видалення (через пробіл): ");
        String[] name = sc.nextLine().trim().split("\\s+");
        if (name.length < 2) return;

        long start = System.nanoTime();
        int before = students.size();
        students.removeIf(s -> s.getLastName().equals(name[0]) && s.getFirstName().equals(name[1]));
        int removed = before - students.size();
        if (removed > 0) saveData();
        long elapsedNs = System.nanoTime() - start;
        System.out.printf("Видалено записів: %d. Час операції: %.3f мс%n", removed, elapsedNs / 1_000_000.0);
    }

    private void printTime(int count, long elapsedNs) {
        System.out.printf("Знайдено: %d | Час пошуку: %.4f мс%n", count, elapsedNs / 1_000_000.0);
    }
}