import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SchoolSearch {
    private static final String LIST_FILE = "list.txt";
    private static final String TEACHERS_FILE = "teachers.txt";

    private final List<Student> students = new ArrayList<>();
    private final List<Teacher> teachers = new ArrayList<>();
    private final Map<Integer, List<Teacher>> teachersByRoom = new HashMap<>();

    public static void main(String[] args) {
        SchoolSearch app = new SchoolSearch();
        if (!app.loadData()) {
            System.out.println("Помилка: файли list.txt або teachers.txt недоступні чи мають некоректний формат.");
            return;
        }
        app.runInteractive();
    }

    private boolean loadData() {
        Path listPath = Paths.get(LIST_FILE);
        Path teachersPath = Paths.get(TEACHERS_FILE);
        if (!Files.exists(listPath) || !Files.exists(teachersPath)) return false;

        try (BufferedReader br = Files.newBufferedReader(listPath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length != 5) return false;
                students.add(new Student(
                        p[0].trim(), p[1].trim(),
                        Integer.parseInt(p[2].trim()),
                        Integer.parseInt(p[3].trim()),
                        Integer.parseInt(p[4].trim())
                ));
            }
        } catch (IOException | NumberFormatException e) {
            return false;
        }

        try (BufferedReader br = Files.newBufferedReader(teachersPath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split(",");
                if (p.length != 3) return false;
                Teacher t = new Teacher(p[0].trim(), p[1].trim(), Integer.parseInt(p[2].trim()));
                teachers.add(t);
                teachersByRoom.computeIfAbsent(t.getClassroom(), k -> new ArrayList<>()).add(t);
            }
        } catch (IOException | NumberFormatException e) {
            return false;
        }
        return true;
    }

    private void saveStudents() {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(LIST_FILE), StandardCharsets.UTF_8)) {
            for (Student s : students) {
                bw.write(s.toCsvLine());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Помилка збереження list.txt.");
        }
    }

    private void runInteractive() {
        Scanner sc = new Scanner(System.in);
        System.out.printf("Завантажено студентів: %d | викладачів: %d%n", students.size(), teachers.size());
        System.out.println("Команди: S: <прізвище> [B], T: <прізвище>, B: <номер>, G: <рівень> [T], C: <кабінет> [T], A, U, D, Q");

        while (true) {
            System.out.print("\n> ");
            if (!sc.hasNextLine()) break;
            String input = sc.nextLine().trim();
            if (input.isEmpty()) continue;

            if (input.equals("Q") || input.equals("Quit")) {
                System.out.println("До побачення!");
                break;
            } else if (input.startsWith("S:") || input.startsWith("Student:")) {
                handleStudent(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("T:") || input.startsWith("Teacher:")) {
                handleTeacher(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("B:") || input.startsWith("Bus:")) {
                handleBus(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("G:") || input.startsWith("Grade:")) {
                handleGrade(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.startsWith("C:") || input.startsWith("Classroom:")) {
                handleClassroom(input.substring(input.indexOf(':') + 1).trim());
            } else if (input.equals("A") || input.equals("Add")) {
                handleAdd(sc);
            } else if (input.equals("U") || input.equals("Update")) {
                handleUpdate(sc);
            } else if (input.equals("D") || input.equals("Delete")) {
                handleDelete(sc);
            } else {
                System.out.println("Невідома команда.");
            }
        }
    }

    // 1 та 2: S[tudent]: <lastname> [B[us]]
    private void handleStudent(String args) {
        String[] parts = args.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return;
        String lastName = parts[0];
        boolean busOnly = parts.length > 1 && (parts[1].equals("B") || parts[1].equals("Bus"));

        long start = System.nanoTime();
        List<String> out = new ArrayList<>();
        for (Student s : students) {
            if (s.getLastName().equals(lastName)) {
                if (busOnly) {
                    out.add(String.format("%s, %s, %d", s.getLastName(), s.getFirstName(), s.getBus()));
                } else {
                    List<Teacher> roomTeachers = teachersByRoom.getOrDefault(s.getClassroom(), Collections.emptyList());
                    if (roomTeachers.isEmpty()) {
                        out.add(String.format("%s, %s, %d, %d", s.getLastName(), s.getFirstName(), s.getGrade(), s.getClassroom()));
                    } else {
                        for (Teacher t : roomTeachers) {
                            out.add(String.format("%s, %s, %d, %d, %s, %s",
                                    s.getLastName(), s.getFirstName(), s.getGrade(), s.getClassroom(),
                                    t.getLastName(), t.getFirstName()));
                        }
                    }
                }
            }
        }
        long elapsedNs = System.nanoTime() - start;
        printPreviewAndTime(out, elapsedNs);
    }

    // 3: T[eacher]: <lastname>
    private void handleTeacher(String lastName) {
        long start = System.nanoTime();
        Set<Integer> rooms = new HashSet<>();
        for (Teacher t : teachers) {
            if (t.getLastName().equals(lastName)) rooms.add(t.getClassroom());
        }
        List<String> out = new ArrayList<>();
        for (Student s : students) {
            if (rooms.contains(s.getClassroom())) {
                out.add(String.format("%s, %s", s.getLastName(), s.getFirstName()));
            }
        }
        long elapsedNs = System.nanoTime() - start;
        printPreviewAndTime(out, elapsedNs);
    }

    // 4: B[us]: <number>
    private void handleBus(String arg) {
        int bus;
        try { bus = Integer.parseInt(arg); } catch (NumberFormatException e) { return; }

        long start = System.nanoTime();
        List<String> out = new ArrayList<>();
        for (Student s : students) {
            if (s.getBus() == bus) {
                out.add(String.format("%s, %s, %d, %d", s.getLastName(), s.getFirstName(), s.getGrade(), s.getClassroom()));
            }
        }
        long elapsedNs = System.nanoTime() - start;
        printPreviewAndTime(out, elapsedNs);
    }

    // 5 та 8: G[rade]: <number> [T[eacher]]
    private void handleGrade(String args) {
        String[] parts = args.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return;
        int grade;
        try { grade = Integer.parseInt(parts[0]); } catch (NumberFormatException e) { return; }
        boolean showTeachers = parts.length > 1 && (parts[1].equals("T") || parts[1].equals("Teacher"));

        long start = System.nanoTime();
        List<String> out = new ArrayList<>();
        if (showTeachers) {
            Set<Integer> rooms = new HashSet<>();
            for (Student s : students) {
                if (s.getGrade() == grade) rooms.add(s.getClassroom());
            }
            Set<String> uniqueTeachers = new LinkedHashSet<>();
            for (int r : rooms) {
                for (Teacher t : teachersByRoom.getOrDefault(r, Collections.emptyList())) {
                    uniqueTeachers.add(String.format("%s, %s (кабінет %d)", t.getLastName(), t.getFirstName(), t.getClassroom()));
                }
            }
            out.addAll(uniqueTeachers);
        } else {
            for (Student s : students) {
                if (s.getGrade() == grade) {
                    out.add(String.format("%s, %s, %d", s.getLastName(), s.getFirstName(), s.getClassroom()));
                }
            }
        }
        long elapsedNs = System.nanoTime() - start;
        printPreviewAndTime(out, elapsedNs);
    }

    // 6 та 7: C[lassroom]: <number> [T[eacher]]
    private void handleClassroom(String args) {
        String[] parts = args.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return;
        int room;
        try { room = Integer.parseInt(parts[0]); } catch (NumberFormatException e) { return; }
        boolean showTeachers = parts.length > 1 && (parts[1].equals("T") || parts[1].equals("Teacher"));

        long start = System.nanoTime();
        List<String> out = new ArrayList<>();
        if (showTeachers) {
            for (Teacher t : teachersByRoom.getOrDefault(room, Collections.emptyList())) {
                out.add(String.format("%s, %s", t.getLastName(), t.getFirstName()));
            }
        } else {
            for (Student s : students) {
                if (s.getClassroom() == room) {
                    out.add(String.format("%s, %s, %d", s.getLastName(), s.getFirstName(), s.getGrade()));
                }
            }
        }
        long elapsedNs = System.nanoTime() - start;
        printPreviewAndTime(out, elapsedNs);
    }

    // CRUD: Add, Update, Delete
    private void handleAdd(Scanner sc) {
        try {
            System.out.print("Введіть студента (StLast, StFirst, Grade, Classroom, Bus): ");
            String[] p = sc.nextLine().split(",");
            if (p.length != 5) { System.out.println("Некоректний формат."); return; }
            long start = System.nanoTime();
            students.add(new Student(p[0].trim(), p[1].trim(),
                    Integer.parseInt(p[2].trim()), Integer.parseInt(p[3].trim()), Integer.parseInt(p[4].trim())));
            saveStudents();
            long elapsedNs = System.nanoTime() - start;
            System.out.printf("Додано 1 запис. Час: %.4f мс%n", elapsedNs / 1_000_000.0);
        } catch (Exception e) {
            System.out.println("Помилка додавання.");
        }
    }

    private void handleUpdate(Scanner sc) {
        try {
            System.out.print("Прізвище та ім'я студента (через пробіл): ");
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
            if (updated > 0) saveStudents();
            long elapsedNs = System.nanoTime() - start;
            System.out.printf("Оновлено записів: %d. Час: %.4f мс%n", updated, elapsedNs / 1_000_000.0);
        } catch (Exception e) {
            System.out.println("Помилка оновлення.");
        }
    }

    private void handleDelete(Scanner sc) {
        System.out.print("Прізвище та ім'я студента для видалення (через пробіл): ");
        String[] name = sc.nextLine().trim().split("\\s+");
        if (name.length < 2) return;

        long start = System.nanoTime();
        int before = students.size();
        students.removeIf(s -> s.getLastName().equals(name[0]) && s.getFirstName().equals(name[1]));
        int removed = before - students.size();
        if (removed > 0) saveStudents();
        long elapsedNs = System.nanoTime() - start;
        System.out.printf("Видалено записів: %d. Час: %.4f мс%n", removed, elapsedNs / 1_000_000.0);
    }

    // Виводимо до 8 перших рядків, щоб консоль не переповнювалась, та точний час пошуку
    private void printPreviewAndTime(List<String> out, long elapsedNs) {
        int limit = Math.min(out.size(), 8);
        for (int i = 0; i < limit; i++) {
            System.out.println(out.get(i));
        }
        if (out.size() > limit) {
            System.out.printf("... (показано %d із %d)%n", limit, out.size());
        }
        System.out.printf("Знайдено: %d | Час пошуку: %.4f мс%n", out.size(), elapsedNs / 1_000_000.0);
    }
}