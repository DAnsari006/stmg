import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        StudentManager sm = new StudentManager();
        try {
            sm.addStudent(new Student("CSE001", "Luffy",21,"luffy@uni.edu","CSE",3.99));
            sm.addStudent(new Student("CSE002", "Jubu",22,"jubu@uni.edu","CSE",3.77));
        } catch (StudentException e) { System.err.println(e.getMessage()); }

        SwingUtilities.invokeLater(MainGUI::new);
    }
}