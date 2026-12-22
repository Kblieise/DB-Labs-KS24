public class Student {
    private String lastName;
    private String firstName;
    private int grade;
    private int classroom;
    private int bus;

    public Student(String lastName, String firstName, int grade, int classroom, int bus) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.grade = grade;
        this.classroom = classroom;
        this.bus = bus;
    }

    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public int getGrade() { return grade; }
    public int getClassroom() { return classroom; }
    public int getBus() { return bus; }

    public void setBus(int bus) { this.bus = bus; }

    public String toCsvLine() {
        return String.join(", ", lastName, firstName,
                String.valueOf(grade), String.valueOf(classroom), String.valueOf(bus));
    }
}