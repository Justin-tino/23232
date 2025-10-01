import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * StudentInfoSystem.java
 * Single-file Swing application to manage student records.
 * Features:
 * - Add / Edit / Delete students (in-memory)
 * - Search by name, ID, major
 * - Date of Admission using date spinner (converted to java.time.LocalDate)
 * - Per-row "Edit" action to open the student editor quickly
 *
 * Run: javac StudentInfoSystem.java && java StudentInfoSystem
 */
public class StudentInfoSystem extends JFrame {
    private DefaultTableModel tableModel;
    private JTable studentsTable;
    private List<Student> students = new ArrayList<>();
    private int nextStudentId = 1;

    private JTextArea statusArea;

    public StudentInfoSystem() {
        setTitle("Student Information System");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initUI();
        // sample data
        seedSampleStudents();
        refreshTable();

        setVisible(true);
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        Color BG = new Color(250, 252, 254);
        Color ACCENT = new Color(56, 142, 60);
        Color MUTED = new Color(245, 245, 245);
        Color TEXT = Color.BLACK;
        getContentPane().setBackground(BG);

        // Top toolbar
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.setBackground(BG);

        JButton addBtn = new JButton("Add Student");
        JButton refreshBtn = new JButton("Refresh");
        JTextField searchField = new JTextField(24);
        final String searchPlaceholder = "Search by name, ID or major";
        searchField.setForeground(Color.GRAY);
        searchField.setText(searchPlaceholder);
        searchField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchField.getText().equals(searchPlaceholder)) {
                    searchField.setText("");
                    searchField.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchField.getText().trim().isEmpty()) {
                    searchField.setForeground(Color.GRAY);
                    searchField.setText(searchPlaceholder);
                }
            }
        });

        Font btnFont = new Font("SansSerif", Font.PLAIN, 12);
        addBtn.setBackground(ACCENT);
        addBtn.setForeground(Color.WHITE);
        addBtn.setFont(btnFont.deriveFont(Font.BOLD));
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.setOpaque(true);

        for (JButton b : new JButton[] { refreshBtn }) {
            b.setBackground(MUTED);
            b.setForeground(TEXT);
            b.setFont(btnFont);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setOpaque(true);
        }

        top.add(addBtn);
        top.add(refreshBtn);
        top.add(Box.createHorizontalStrut(20));
        top.add(new JLabel("Search:"));
        top.add(searchField);
        add(top, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Name", "Date of Admission", "Major", "Year", "Email", "Phone", "Address", "GPA",
                "Status", "Action" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentsTable = new JTable(tableModel);
        studentsTable.setRowHeight(30);
        studentsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        studentsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // center align ID column and set widths
        javax.swing.table.DefaultTableCellRenderer centerRenderer = new javax.swing.table.DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        studentsTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        studentsTable.getColumnModel().getColumn(0).setPreferredWidth(60);

        studentsTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected)
                    return c;
                c.setBackground((row % 2 == 0) ? Color.WHITE : new Color(249, 250, 252));
                c.setForeground(TEXT);
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(studentsTable);
        add(scroll, BorderLayout.CENTER);

        // Action column renderer/editor (set after model created)
        int actionCol = studentsTable.getColumnCount() - 1;
        studentsTable.getColumnModel().getColumn(actionCol).setCellRenderer(new ButtonRenderer());
        studentsTable.getColumnModel().getColumn(actionCol).setCellEditor(new ButtonEditor(new JCheckBox()));
        studentsTable.getColumnModel().getColumn(actionCol).setPreferredWidth(100);

        // Status area
        statusArea = new JTextArea(3, 40);
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)), "Status"));
        add(new JScrollPane(statusArea), BorderLayout.SOUTH);

        // Wire actions
        addBtn.addActionListener(e -> showNewStudentDialog(statusArea));
        refreshBtn.addActionListener(e -> refreshTable());
        Runnable doSearch = () -> {
            String q = searchField.getText();
            if (q == null)
                q = "";
            q = q.trim();
            if (q.equals(searchPlaceholder) || q.isEmpty())
                refreshTable();
            else
                searchStudents(q);
        };
        searchField.addActionListener(e -> doSearch.run());

    }

    private void seedSampleStudents() {
        students.add(new Student(nextStudentId++, "Vincent Malabon", LocalDate.of(2025, 3, 15), "Computer Science", 1,
                "vincent@example.com", "09171234567", "123 Main St", 3.8, "Active"));
        students.add(new Student(nextStudentId++, "Kris Dulos", LocalDate.of(2025, 7, 2), "Information Technology", 2,
                "kris@example.com", "09179876543", "45 Oak Ave", 3.5, "Active"));
        students.add(new Student(nextStudentId++, "Lawrenz Manicdao", LocalDate.of(2025, 11, 21),
                "Software Engineering", 3, "lawrenz@example.com", "09177654321", "78 Pine Rd", 3.9, "Active"));
    }

    private void showNewStudentDialog(JTextArea status) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JComboBox<String> majorBox = new JComboBox<>(
                new String[] { "Computer Science", "Information Technology", "Software Engineering", "Cybersecurity",
                        "Data Science", "Computer Engineering" });
        JTextField gpaField = new JTextField(6);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(12);
        JTextField addressField = new JTextField(20);
        JComboBox<Integer> yearBox = new JComboBox<>(new Integer[] { 1, 2, 3, 4 });
        JComboBox<String> statusBox = new JComboBox<>(new String[] { "Active", "Inactive", "Alumni" });

        SpinnerDateModel sd = new SpinnerDateModel();
        JSpinner dobSpinner = new JSpinner(sd);
        dobSpinner.setEditor(new JSpinner.DateEditor(dobSpinner, "yyyy-MM-dd"));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Full name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Date of Admission:"), gbc);
        gbc.gridx = 1;
        panel.add(dobSpinner, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Major:"), gbc);
        gbc.gridx = 1;
        panel.add(majorBox, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Year level:"), gbc);
        gbc.gridx = 1;
        panel.add(yearBox, gbc);
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(emailField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        panel.add(addressField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("GPA:"), gbc);
        gbc.gridx = 1;
        panel.add(gpaField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 8;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusBox, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Add Student", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION)
            return;

        String name = nameField.getText().trim();
        String major = (String) majorBox.getSelectedItem();
        Integer yearLevel = (Integer) yearBox.getSelectedItem();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String gpaText = gpaField.getText().trim();
        String studentStatus = (String) statusBox.getSelectedItem();
        Date dobDate = (Date) dobSpinner.getValue();
        LocalDate dob = dobDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (name.isEmpty()) {
            status.setText("Please enter student name.");
            return;
        }
        double gpa = 0.0;
        try {
            if (!gpaText.isEmpty())
                gpa = Double.parseDouble(gpaText);
            if (gpa < 0.0 || gpa > 4.0) {
                status.setText("GPA must be between 0.0 and 4.0.");
                return;
            }
        } catch (NumberFormatException ex) {
            status.setText("Invalid GPA value.");
            return;
        }

        Student s = new Student(nextStudentId++, name, dob, major, yearLevel, email, phone, address, gpa,
                studentStatus);
        students.add(s);
        status.setText("Student added. ID: " + s.id);
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(
                    new Object[] { s.id, s.name, s.dob.toString(), s.major, s.yearLevel, s.email, s.phone, s.address,
                            String.format("%.2f", s.gpa), s.status, "Edit" });
        }
    }

    private void searchStudents(String q) {
        tableModel.setRowCount(0);
        String L = q.toLowerCase();
        for (Student s : students) {
            String hay = ("" + s.id + " " + s.name + " " + s.major).toLowerCase();
            if (hay.contains(L))
                tableModel.addRow(
                        new Object[] { s.id, s.name, s.dob.toString(), s.major, s.yearLevel, s.email, s.phone,
                                s.address, String.format("%.2f", s.gpa), s.status, "Edit" });
        }
    }

    private Student findStudentById(int id) {
        for (Student s : students)
            if (s.id == id)
                return s;
        return null;
    }

    private void editStudent(Student s) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(s.name, 20);
        JComboBox<String> majorBox = new JComboBox<>(
                new String[] { "Computer Science", "Information Technology", "Software Engineering", "Cybersecurity",
                        "Data Science", "Computer Engineering" });
        majorBox.setSelectedItem(s.major);
        JTextField gpaField = new JTextField(String.valueOf(s.gpa), 6);
        JTextField emailField = new JTextField(s.email, 20);
        JTextField phoneField = new JTextField(s.phone, 12);
        JTextField addressField = new JTextField(s.address, 20);
        JComboBox<Integer> yearBox = new JComboBox<>(new Integer[] { 1, 2, 3, 4 });
        yearBox.setSelectedItem(s.yearLevel);
        JComboBox<String> statusBox = new JComboBox<>(new String[] { "Active", "Inactive", "Alumni" });
        statusBox.setSelectedItem(s.status);

        SpinnerDateModel sd = new SpinnerDateModel(Date.from(s.dob.atStartOfDay(ZoneId.systemDefault()).toInstant()),
                null, null, java.util.Calendar.DAY_OF_MONTH);
        JSpinner dobSpinner = new JSpinner(sd);
        dobSpinner.setEditor(new JSpinner.DateEditor(dobSpinner, "yyyy-MM-dd"));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Full name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Date of Admission:"), gbc);
        gbc.gridx = 1;
        panel.add(dobSpinner, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Major:"), gbc);
        gbc.gridx = 1;
        panel.add(majorBox, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Year level:"), gbc);
        gbc.gridx = 1;
        panel.add(yearBox, gbc);
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        panel.add(emailField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        panel.add(addressField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("GPA:"), gbc);
        gbc.gridx = 1;
        panel.add(gpaField, gbc);
        gbc.gridx = 0;
        gbc.gridy = 8;
        panel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        panel.add(statusBox, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Edit Student", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION)
            return;

        String name = nameField.getText().trim();
        String major = (String) majorBox.getSelectedItem();
        Integer yearLevel = (Integer) yearBox.getSelectedItem();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String gpaText = gpaField.getText().trim();
        String studentStatus = (String) statusBox.getSelectedItem();
        Date dobDate = (Date) dobSpinner.getValue();
        LocalDate dob = dobDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        if (name.isEmpty()) {
            statusArea.setText("Please enter student name.");
            return;
        }
        double gpa = 0.0;
        try {
            if (!gpaText.isEmpty())
                gpa = Double.parseDouble(gpaText);
            if (gpa < 0.0 || gpa > 4.0) {
                statusArea.setText("GPA must be between 0.0 and 4.0.");
                return;
            }
        } catch (NumberFormatException ex) {
            statusArea.setText("Invalid GPA value.");
            return;
        }

        s.name = name;
        s.major = major;
        s.yearLevel = yearLevel;
        s.email = email;
        s.phone = phone;
        s.address = address;
        s.gpa = gpa;
        s.dob = dob;
        s.status = studentStatus;
        statusArea.setText("Student updated. ID: " + s.id);
        refreshTable();
    }

    private void deleteStudent(Student s) {
        int choice = JOptionPane.showConfirmDialog(this, "Delete student " + s.name + " (ID: " + s.id + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            students.remove(s);
            statusArea.setText("Deleted student ID: " + s.id);
            refreshTable();
        } else {
            statusArea.setText("Delete cancelled.");
        }
    }

    // Inner model
    private static class Student {
        int id;
        String name;
        LocalDate dob; // date of admission
        String major;
        int yearLevel;
        String email;
        String phone;
        String address;
        double gpa;
        String status;

        Student(int id, String name, LocalDate dob, String major, int yearLevel, String email, String phone,
                String address, double gpa, String status) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.major = major;
            this.yearLevel = yearLevel;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.gpa = gpa;
            this.status = status;
        }
    }

    // Button renderer/editor for Action column
    private static class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            setText(value == null ? "" : value.toString());
            return this;
        }
    }

    private class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed) {
                int row = studentsTable.getSelectedRow();
                if (row >= 0) {
                    int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    Student s = findStudentById(id);
                    if (s != null) {
                        editStudent(s);
                    }
                }
            }
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        @Override
        protected void fireEditingStopped() {
            super.fireEditingStopped();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentInfoSystem::new);
    }
}
