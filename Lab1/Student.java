public class Student {
    private String lastName;
    private String firstName;
    private int grade;
    private int classroom;
    private int bus;
    private String teacherLastName;
    private String teacherFirstName;

    public Student(String lastName, String firstName, int grade, int classroom,
                   int bus, String teacherLastName, String teacherFirstName) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.grade = grade;
        this.classroom = classroom;
        this.bus = bus;
        this.teacherLastName = teacherLastName;
        this.teacherFirstName = teacherFirstName;
    }

    public String getLastName() { return lastName; }
    public String getFirstName() { return firstName; }
    public int getGrade() { return grade; }
    public int getClassroom() { return classroom; }
    public int getBus() { return bus; }
    public String getTeacherLastName() { return teacherLastName; }
    public String getTeacherFirstName() { return teacherFirstName; }

    public void setGrade(int grade) { this.grade = grade; }
    public void setClassroom(int classroom) { this.classroom = classroom; }
    public void setBus(int bus) { this.bus = bus; }

    public String toCsvLine() {
        return String.join(",", lastName, firstName,
                String.valueOf(grade), String.valueOf(classroom), String.valueOf(bus),
                teacherLastName, teacherFirstName);
    }
}