import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StudentManager {
    private final ArrayList<Student> students = new ArrayList<>();

    public void addStudent(Student s) throws StudentException {
        if (s.getStudentId().isBlank() || s.getName().isBlank())
            throw new StudentException("ID and Name are required.");
        if (students.stream().anyMatch(st -> st.getStudentId().equals(s.getStudentId())))
            throw new StudentException("ID already exists: " + s.getStudentId());
        students.add(s);
    }

    public void updateStudent(Student updated) throws StudentException {
        int idx = students.stream().map(Student::getStudentId).collect(Collectors.toList()).indexOf(updated.getStudentId());
        if (idx == -1) throw new StudentException("Student not found: " + updated.getStudentId());
        students.set(idx, updated);
    }

    public void deleteStudent(String id) throws StudentException {
        if (!students.removeIf(s -> s.getStudentId().equals(id)))
            throw new StudentException("Student not found: " + id);
    }

    public List<Student> search(String query) {
        return students.stream().filter(s -> s.getStudentId().toLowerCase().contains(query.toLowerCase())
                || s.getName().toLowerCase().contains(query.toLowerCase())).collect(Collectors.toList());
    }

    public ArrayList<Student> getAllSorted() {
        ArrayList<Student> sorted = new ArrayList<>(students);
        sorted.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return sorted;
    }

    public void setAll(ArrayList<Student> list) { students.clear(); students.addAll(list); }
    public ArrayList<Student> getAll() { return new ArrayList<>(students); }
}