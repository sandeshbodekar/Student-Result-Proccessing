import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.List;

public class StudentResultProcessing extends JFrame {
    private static final String[] SUBJECTS = {
        "Java", "Python", "DBMS", "Computer Networks", "Mathematics"
    };
    private static final Path DATA_FILE = Paths.get("students.csv");
    private static final Path REPORT_DIR = Paths.get("reportcards");

    private final JTextField nameField = new JTextField(18);
    private final JTextField rollField = new JTextField(18);
    private final JTextField[] markFields = new JTextField[SUBJECTS.length];
    private final JTextArea resultArea = new JTextArea(11, 42);

    private int lastTotal = -1;
    private Student lastStudent;

    private static class Student {
        String name;
        String roll;
        int[] marks;
        int total;

        Student(String name, String roll, int[] marks) {
            this.name = name;
            this.roll = roll;
            this.marks = marks.clone();
            this.total = Arrays.stream(marks).sum();
        }

        double percentage() {
            return total / (double) marks.length;
        }

        String grade() {
            double p = percentage();
            if (p >= 90) return "A+";
            if (p >= 80) return "A";
            if (p >= 70) return "B";
            if (p >= 60) return "C";
            if (p >= 50) return "D";
            if (p >= 40) return "E";
            return "F";
        }

        double cgpa() {
            // Simple 10-point scale: percentage divided by 10.
            return percentage() / 10.0;
        }
    }

    public StudentResultProcessing() {
        setTitle("Student Result Processing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 650);
        setLocationRelativeTo(null);
        buildGui();
    }

    private void buildGui() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Enter Student Details"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 8, 6, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Student Name:", nameField);
        addRow(form, c, 1, "Roll Number:", rollField);

        for (int i = 0; i < SUBJECTS.length; i++) {
            markFields[i] = new JTextField(8);
            addRow(form, c, i + 2, SUBJECTS[i] + " (out of 100):", markFields[i]);
        }

        JButton calculateButton = new JButton("Calculate Result");
        JButton saveButton = new JButton("Save Report Card");
        JButton clearButton = new JButton("Clear");

        calculateButton.addActionListener(e -> calculateResult());
        saveButton.addActionListener(e -> saveReport());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.add(calculateButton);
        buttons.add(saveButton);
        buttons.add(clearButton);

        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        resultArea.setText("Enter student details and marks, then click Calculate Result.");
        JScrollPane scroll = new JScrollPane(resultArea);
        scroll.setBorder(BorderFactory.createTitledBorder("Result / Report Card"));

        setLayout(new BorderLayout(10, 10));
        JPanel north = new JPanel(new BorderLayout());
        north.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        JLabel heading = new JLabel("STUDENT RESULT PROCESSING", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        north.add(heading, BorderLayout.NORTH);
        north.add(form, BorderLayout.CENTER);

        add(north, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        south.add(scroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row,
                        String label, JTextField field) {
        c.gridy = row;
        c.gridx = 0;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }

    private Student readStudentFromForm() {
        String name = nameField.getText().trim();
        String roll = rollField.getText().trim();

        if (name.isEmpty() || roll.isEmpty()) {
            throw new IllegalArgumentException("Please enter both student name and roll number.");
        }
        if (name.contains(",") || roll.contains(",")
                || name.contains("\n") || roll.contains("\n")) {
            throw new IllegalArgumentException("Name and roll number cannot contain commas or new lines.");
        }

        int[] marks = new int[SUBJECTS.length];
        for (int i = 0; i < markFields.length; i++) {
            String value = markFields[i].getText().trim();
            if (value.isEmpty()) {
                throw new IllegalArgumentException("Please enter marks for " + SUBJECTS[i] + ".");
            }
            try {
                marks[i] = Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Marks for " + SUBJECTS[i] + " must be a whole number.");
            }
            if (marks[i] < 0 || marks[i] > 100) {
                throw new IllegalArgumentException(SUBJECTS[i] + " marks must be between 0 and 100.");
            }
        }
        return new Student(name, roll, marks);
    }

    private void calculateResult() {
        try {
            Student student = readStudentFromForm();
            lastStudent = student;
            lastTotal = student.total;
            int rank = calculateRank(student, loadStudents());
            resultArea.setText(formatReport(student, rank));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            showFileError(ex);
        }
    }

    private void saveReport() {
        try {
            Student student = readStudentFromForm();
            List<Student> students = loadStudents();

            // A roll number identifies a student; saving it again updates that record.
            students.removeIf(s -> s.roll.equalsIgnoreCase(student.roll));
            students.add(student);
            students.sort(Comparator.comparing(s -> s.roll.toLowerCase(Locale.ROOT)));
            writeStudents(students);

            int rank = calculateRank(student, students);
            String report = formatReport(student, rank);
            Files.createDirectories(REPORT_DIR);
            Path reportPath = REPORT_DIR.resolve(safeFileName(student.roll) + "_report.txt");
            Files.write(reportPath, report.getBytes(StandardCharsets.UTF_8));

            lastStudent = student;
            lastTotal = student.total;
            resultArea.setText(report + "\n\nSaved to: " + reportPath.toString());
            JOptionPane.showMessageDialog(this,
                    "Student record and report card saved successfully.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Input", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            showFileError(ex);
        }
    }

    private List<Student> loadStudents() throws IOException {
        List<Student> students = new ArrayList<>();
        if (!Files.exists(DATA_FILE)) return students;

        List<String> lines = Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.trim().isEmpty() || line.startsWith("roll,")) continue;
            String[] parts = line.split(",", -1);
            if (parts.length != 2 + SUBJECTS.length) continue;
            try {
                int[] marks = new int[SUBJECTS.length];
                for (int i = 0; i < marks.length; i++) {
                    marks[i] = Integer.parseInt(parts[i + 2]);
                }
                students.add(new Student(parts[1], parts[0], marks));
            } catch (NumberFormatException ignored) {
                // Ignore malformed rows rather than stopping the entire application.
            }
        }
        return students;
    }

    private void writeStudents(List<Student> students) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("roll,name," + String.join(",", SUBJECTS));
        for (Student s : students) {
            StringBuilder line = new StringBuilder();
            line.append(s.roll).append(",").append(s.name);
            for (int mark : s.marks) line.append(",").append(mark);
            lines.add(line.toString());
        }
        Files.write(DATA_FILE, lines, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    private int calculateRank(Student target, List<Student> students) {
        int rank = 1;
        for (Student s : students) {
            if (!s.roll.equalsIgnoreCase(target.roll) && s.total > target.total) {
                rank++;
            }
        }
        return rank; // Equal totals receive the same rank.
    }

    private String formatReport(Student s, int rank) {
        StringBuilder report = new StringBuilder();
        report.append("          STUDENT REPORT CARD\n");
        report.append("---------------------------------------------\n");
        report.append("Name       : ").append(s.name).append("\n");
        report.append("Roll Number: ").append(s.roll).append("\n");
        report.append("---------------------------------------------\n");
        for (int i = 0; i < SUBJECTS.length; i++) {
            report.append(String.format(Locale.ROOT, "%-20s : %3d / 100%n",
                    SUBJECTS[i], s.marks[i]));
        }
        report.append("---------------------------------------------\n");
        report.append("Total Marks: ").append(s.total).append(" / ")
                .append(SUBJECTS.length * 100).append("\n");
        report.append(String.format(Locale.ROOT, "Percentage : %.2f%%%n", s.percentage()));
        report.append("Grade      : ").append(s.grade()).append("\n");
        report.append(String.format(Locale.ROOT, "CGPA       : %.2f / 10.00%n", s.cgpa()));
        report.append("Class Rank : ").append(rank).append("\n");
        report.append("---------------------------------------------\n");
        report.append("Note: Rank is based on records saved in students.csv.\n");
        report.append("CGPA uses the simple percentage / 10 conversion.");
        return report.toString();
    }

    private String safeFileName(String value) {
        return value.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    private void showFileError(IOException ex) {
        JOptionPane.showMessageDialog(this,
                "Could not read or write the result files:\n" + ex.getMessage(),
                "File Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearForm() {
        nameField.setText("");
        rollField.setText("");
        for (JTextField field : markFields) field.setText("");
        resultArea.setText("Enter student details and marks, then click Calculate Result.");
        lastStudent = null;
        lastTotal = -1;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentResultProcessing().setVisible(true));
    }
}
