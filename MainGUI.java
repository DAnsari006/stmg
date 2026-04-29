import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.JTableHeader;

public class MainGUI extends JFrame {
    private final StudentManager manager = new StudentManager();
    private final FileHandler fileHandler = new FileHandler();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final JTextField tfId = new JTextField(), tfName = new JTextField(), tfAge = new JTextField(),
            tfEmail = new JTextField(), tfDept = new JTextField(), tfGpa = new JTextField();
    private final String[] COLS = {"ID", "Name", "Age", "Email", "Department", "GPA"};
    private final DefaultTableModel tableModel = new DefaultTableModel(COLS, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField tfSearch = new JTextField(15);
    private final JLabel lblStatus = new JLabel(" Ready");

    public MainGUI() {
        setTitle("Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        cardPanel.add(buildInputPage(), "INPUT");
        cardPanel.add(buildTablePage(), "TABLE");

        lblStatus.setOpaque(true); lblStatus.setBackground(new Color(240,245,250));
        add(buildTopBar(), BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);

        loadData();
        showPage("INPUT");
        setVisible(true);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        bar.setBackground(new Color(40,50,90));
        JLabel title = new JLabel(" Student Management"); title.setForeground(Color.WHITE); title.setFont(new Font("SansSerif", Font.BOLD,14));
        JButton btnForm = new JButton("Form"), btnTable = new JButton("Records");
        btnForm.addActionListener(e -> showPage("INPUT")); btnTable.addActionListener(e -> { refreshTable(manager.getAllSorted()); showPage("TABLE"); });
        bar.add(title); bar.add(btnForm); bar.add(btnTable);
        return bar;
    }

    private JPanel buildInputPage() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints(); gc.insets = new Insets(5,5,5,5); gc.fill = GridBagConstraints.HORIZONTAL;
        addFormRow(form, gc, 0, "ID:", tfId); addFormRow(form, gc,1,"Name:",tfName); addFormRow(form,gc,2,"Age:",tfAge);
        addFormRow(form,gc,3,"Email:",tfEmail); addFormRow(form,gc,4,"Dept:",tfDept); addFormRow(form,gc,5,"GPA:",tfGpa);

        JPanel buttons = new JPanel();
        JButton add = new JButton("Add"), update = new JButton("Update"), delete = new JButton("Delete"), clear = new JButton("Clear");
        add.addActionListener(e -> addStudent()); update.addActionListener(e -> updateStudent()); delete.addActionListener(e -> deleteStudent()); clear.addActionListener(e -> clearForm());
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear);
        gc.gridx=0; gc.gridy=6; gc.gridwidth=2; form.add(buttons, gc);
        return form;
    }

    private void addFormRow(JPanel p, GridBagConstraints gc, int row, String label, JTextField tf) {
        gc.gridx=0; gc.gridy=row; p.add(new JLabel(label), gc);
        gc.gridx=1; tf.setPreferredSize(new Dimension(200,25)); p.add(tf, gc);
    }

    private JPanel buildTablePage() {
        JPanel panel = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(new JLabel("Search:")); top.add(tfSearch); JButton search = new JButton("Search"), reset = new JButton("Reset");
        search.addActionListener(e -> performSearch()); reset.addActionListener(e -> { tfSearch.setText(""); refreshTable(manager.getAllSorted()); });
        top.add(search); top.add(reset);

        table.setRowHeight(25); setupTableHeader();
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) populateFormFromTable(); });
        panel.add(top, BorderLayout.NORTH); panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void setupTableHeader() {
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t,v,s,f,r,c);
                setBackground(new Color(40,50,90)); setForeground(Color.WHITE); setFont(new Font("SansSerif", Font.BOLD,12));
                return this;
            }
        });
    }

    private void addStudent() {
        try {
            Student s = buildStudent();
            manager.addStudent(s); saveInBackground(); status("Added: " + s.getStudentId()); clearForm();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void updateStudent() {
        try {
            Student s = buildStudent();
            manager.updateStudent(s); saveInBackground(); status("Updated: " + s.getStudentId()); clearForm();
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void deleteStudent() {
        String id = tfId.getText().trim();
        if (id.isBlank()) { JOptionPane.showMessageDialog(this, "Enter ID to delete", "Error", JOptionPane.ERROR_MESSAGE); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { manager.deleteStudent(id); saveInBackground(); status("Deleted: " + id); clearForm(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
    }

    private void performSearch() {
        String q = tfSearch.getText().trim();
        if (q.isBlank()) { refreshTable(manager.getAllSorted()); return; }
        List<Student> results = manager.search(q); refreshTable(new ArrayList<>(results));
        status("Found " + results.size() + " results for: " + q);
    }

    private Student buildStudent() throws StudentException {
        String id = tfId.getText().trim(), name = tfName.getText().trim();
        if (id.isBlank() || name.isBlank()) throw new StudentException("ID and Name required");
        int age = tfAge.getText().isBlank() ? 0 : Integer.parseInt(tfAge.getText());
        double gpa = tfGpa.getText().isBlank() ? 0.0 : Double.parseDouble(tfGpa.getText());
        if (gpa <0 || gpa>4) throw new StudentException("GPA must be 0-4");
        return new Student(id, name, age, tfEmail.getText(), tfDept.getText(), gpa);
    }

    private void populateFormFromTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        tfId.setText(tableModel.getValueAt(row,0).toString()); tfName.setText(tableModel.getValueAt(row,1).toString());
        tfAge.setText(tableModel.getValueAt(row,2).toString()); tfEmail.setText(tableModel.getValueAt(row,3).toString());
        tfDept.setText(tableModel.getValueAt(row,4).toString()); tfGpa.setText(tableModel.getValueAt(row,5).toString());
        showPage("INPUT");
    }

    private void refreshTable(ArrayList<Student> list) {
        tableModel.setRowCount(0); list.forEach(s -> tableModel.addRow(new Object[]{s.getStudentId(), s.getName(), s.getAge(), s.getEmail(), s.getDepartment(), s.getGpa()}));
    }

    private void showPage(String page) { cardLayout.show(cardPanel, page); }
    private void clearForm() { tfId.setText(""); tfName.setText(""); tfAge.setText(""); tfEmail.setText(""); tfDept.setText(""); tfGpa.setText(""); }
    private void status(String msg) { lblStatus.setText(" " + msg); }

    private void saveInBackground() {
        ArrayList<Student> data = manager.getAll();
        new Thread(() -> { try { fileHandler.saveBinary(data); fileHandler.saveText(data); SwingUtilities.invokeLater(() -> status(lblStatus.getText() + " [Saved]")); }
            catch (Exception ex) { SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE)); }
        }).start();
    }

    private void loadData() {
        new Thread(() -> { try {
            ArrayList<Student> data = fileHandler.loadBinary();
            if (data.isEmpty()) data = fileHandler.loadText();
            manager.setAll(data);
            SwingUtilities.invokeLater(() -> refreshTable(manager.getAllSorted()));
        } catch (Exception ex) { SwingUtilities.invokeLater(() -> status("No saved data")); }
        }).start();
    }
}