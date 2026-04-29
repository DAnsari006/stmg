import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String BINARY_FILE = "students.dat";
    private static final String TEXT_FILE = "students.txt";

    public void saveBinary(ArrayList<Student> students) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BINARY_FILE))) {
            oos.writeObject(students);
        }
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Student> loadBinary() throws IOException, ClassNotFoundException {
        File f = new File(BINARY_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (ArrayList<Student>) ois.readObject();
        }
    }

    public void saveText(ArrayList<Student> students) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(Path.of(TEXT_FILE))) {
            bw.write("ID,Name,Age,Email,Department,GPA"); bw.newLine();
            for (Student s : students) { bw.write(s.toCsv()); bw.newLine(); }
        }
    }

    public ArrayList<Student> loadText() throws IOException {
        ArrayList<Student> list = new ArrayList<>();
        File f = new File(TEXT_FILE);
        if (!f.exists()) return list;
        List<String> lines = Files.readAllLines(Path.of(TEXT_FILE));
        for (int i = 1; i < lines.size(); i++) list.add(Student.fromCsv(lines.get(i)));
        return list;
    }
}