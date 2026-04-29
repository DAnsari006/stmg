public class Student extends Person {
    private static final long serialVersionUID = 2L;
    private String studentId, department;
    private double gpa;

    public Student(String studentId, String name, int age, String email, String department, double gpa) {
        super(name, age, email);
        this.studentId = studentId; this.department = department; this.gpa = gpa;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }

    @Override
    public String getInfo() {
        return String.format("ID: %s | Name: %s | Age: %d | Email: %s | Dept: %s | GPA: %.2f",
                studentId, getName(), getAge(), getEmail(), department, gpa);
    }

    public String toCsv() {
        return studentId + "," + getName() + "," + getAge() + "," + getEmail() + "," + department + "," + gpa;
    }

    public static Student fromCsv(String csv) {
        String[] p = csv.split(",");
        return new Student(p[0], p[1], Integer.parseInt(p[2]), p[3], p[4], Double.parseDouble(p[5]));
    }

    @Override
    public String toString() { return getInfo(); }
}