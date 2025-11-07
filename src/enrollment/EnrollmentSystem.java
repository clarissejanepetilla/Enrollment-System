package enrollment;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;
import java.sql.*;

public class EnrollmentSystem {
    private JFrame frame;
    private JTextField nameField, studentNumberField, addressField, sectionField;
    private JLabel checklistPathLabel, cogPathLabel;
    private String checklistPath, cogPath;
    private JRadioButton firstYearButton, secondYearButton, thirdYearButton, fourthYearButton;
    private ButtonGroup yearGroup;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new EnrollmentSystem().createAndShowGUI());
    }

    public void createAndShowGUI() {
        frame = new JFrame("Enrollment Form");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 550);
        frame.setLayout(new GridLayout(11, 2, 10, 10));

        // Form Fields
        frame.add(new JLabel("Full Name:"));
        nameField = new JTextField();
        frame.add(nameField);

        frame.add(new JLabel("Student Number:"));
        studentNumberField = new JTextField();
        frame.add(studentNumberField);

        frame.add(new JLabel("Address:"));
        addressField = new JTextField();
        frame.add(addressField);

        frame.add(new JLabel("Section:"));
        sectionField = new JTextField();
        frame.add(sectionField);

        // Year Selection with Radio Buttons
        frame.add(new JLabel("Year Level:"));
        JPanel yearPanel = new JPanel(new GridLayout(1, 4));

        firstYearButton = new JRadioButton("1st Year");
        secondYearButton = new JRadioButton("2nd Year");
        thirdYearButton = new JRadioButton("3rd Year");
        fourthYearButton = new JRadioButton("4th Year");

        yearGroup = new ButtonGroup();
        yearGroup.add(firstYearButton);
        yearGroup.add(secondYearButton);
        yearGroup.add(thirdYearButton);
        yearGroup.add(fourthYearButton);

        yearPanel.add(firstYearButton);
        yearPanel.add(secondYearButton);
        yearPanel.add(thirdYearButton);
        yearPanel.add(fourthYearButton);

        frame.add(yearPanel);

        // Checklist Upload
        frame.add(new JLabel("Upload your Checklist:"));
        checklistPathLabel = new JLabel("No file selected");
        frame.add(createFileUploadButton("checklist"));

        // COG Upload
        frame.add(new JLabel("Upload your COG:"));
        cogPathLabel = new JLabel("No file selected");
        frame.add(createFileUploadButton("cog"));

        frame.add(new JLabel()); // Placeholder for layout alignment
        frame.add(new JLabel()); // Placeholder for layout alignment

        // Enroll Button
        JButton enrollButton = new JButton("ENROLL");
        enrollButton.addActionListener(e -> enrollStudent());
        frame.add(enrollButton);

        frame.setVisible(true);
    }

    private JButton createFileUploadButton(String docType) {
        JButton uploadButton = new JButton("UPLOAD");
        uploadButton.addActionListener(e -> selectFile(docType));
        return uploadButton;
    }

    private void selectFile(String docType) {
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            if ("checklist".equals(docType)) {
                checklistPath = selectedFile.getAbsolutePath();
                checklistPathLabel.setText(selectedFile.getName());
            } else if ("cog".equals(docType)) {
                cogPath = selectedFile.getAbsolutePath();
                cogPathLabel.setText(selectedFile.getName());
            }
        }
    }

    private void enrollStudent() {
        String fullName = nameField.getText().trim();
        String studentNumber = studentNumberField.getText().trim();
        String address = addressField.getText().trim();
        String section = sectionField.getText().trim();

        if (fullName.isEmpty() || studentNumber.isEmpty() || address.isEmpty() || section.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (checklistPath == null || cogPath == null) {
            JOptionPane.showMessageDialog(frame, "Please upload both Checklist and COG!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String yearSelected = getSelectedYear();
        if (yearSelected == null) {
            JOptionPane.showMessageDialog(frame, "Please select a year level!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/enrollmentdb", "root", "")) {
            String sql = "INSERT INTO stud_info (fullName, studentNumber, address, year_and_program, section, checklist_path, cog_path) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, fullName);
            stmt.setString(2, studentNumber);
            stmt.setString(3, address);
            stmt.setString(4, yearSelected);
            stmt.setString(5, section);
            stmt.setString(6, checklistPath);
            stmt.setString(7, cogPath);

            int rowsInserted = stmt.executeUpdate();
            if (rowsInserted > 0) {
                displayConfirmationPopup(fullName, section, yearSelected);
                clearForm();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database error occurred. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String getSelectedYear() {
        if (firstYearButton.isSelected()) return "1st Year BSCS";
        if (secondYearButton.isSelected()) return "2nd Year BSCS";
        if (thirdYearButton.isSelected()) return "3rd Year BSCS";
        if (fourthYearButton.isSelected()) return "4th Year BSCS";
        return null;
    }

    private void displayConfirmationPopup(String fullName, String section, String yearSelected) {
        String courses = getCoursesByYear(yearSelected);
        String message = "CONGRATULATIONS! You are finally enrolled!\n\n" +
                "Please wait for the Campus Registrar's announcement for your class schedules.\n\n" +
                "NAME: " + fullName + "\n" +
                "SECTION: " + section + "\n" +
                "YEAR AND PROGRAM: " + yearSelected + "\n\n" +
                "Here are your list of courses:\n" + courses;

        JOptionPane.showMessageDialog(frame, message, "Enrollment Confirmation", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getCoursesByYear(String yearSelected) {
        switch (yearSelected) {
            case "1st Year BSCS":
                return "1st Semester:\n" +
                        "- GNED 02 (Ethics)\n" +
                        "- GNED 05 (Purposive Communication)\n" +
                        "- GNED 11 (Kontekstwalisadong Komunikasyon sa Filipino)\n" +
                        "- COSC 50 (Discrete Structures I)\n" +
                        "- DCIT 21 (Introduction to Computing)\n" +
                        "- DCIT 22 (Computer Programming I)\n" +
                        "- FITT 01 (Movement Enhancement)\n" +
                        "- NSTP 01 (National Service Training Program 1)\n" +
                        "- CVSU 101 (Institutional Orientation)\n\n" +
                        "2nd Semester:\n" +
                        "- GNED 01 (Art Appreciation)\n" +
                        "- GNED 03 (Mathematics in the Modern World)\n" +
                        "- GNED 06 (Science, Technology and Society)\n" +
                        "- GNED 12 (Dalumat Ng/Sa Filipino)\n" +
                        "- DCIT 23 (Computer Programming II)\n" +
                        "- ITEC 50 (Web Systems and Technologies)\n" +
                        "- FIIT 02 (Fitness Exercises)\n" +
                        "- NSTP 02 (National Service Training Program 2)\n";
            case "2nd Year BSCS":
                return "1st Semester Courses:\r\n" +
                		 "- GNED 04 (Mga Babasahin Hinggil sa Kasaysayan ng Pilipinas)\r\n" +
                		 "- MATH 1 (Analytical Geometry)\r\n"+ 
                		 "- COSC 55 (Discrete Structures II)\r\n" +
                		 "- COSC 60 (Digital Logic Design)\r\n" +
                		 "- DCIT 50 (Object Oriented Programming)\r\n"+ 
                		 "- DCIT 24 (Information Management)\r\n" + 
                		 "- INSY 50 (Fundamentals of Information Systems)\r\n" +
                		 "- FITT 03 (Physical Activities towards Health and Fitness 1)\r\n" +
                		 "\r\n" +
                		 "2nd Semester Courses:\r\n" + 
                		 "- GNED 08 (Understanding the Self)\r\n" + 
                		 "- GNED 14 (Panitikang Panlipunan)\r\n" + 
                		 "- MATH 2 (Calculus)\r\n" + 
                		 "- COSC 65 (Architecture and Organization)\r\n" + 
                		 "- COSC 75 (Software Engineering I)\r\n" + 
                		 "- DCIT 25 (Data Structures and Algorithms)\r\n" +
                		 "- DCIT 55 (Advanced Database Management System)\r\n" + 
                		 "- FITT 04 (Physical Activities towards Health and Fitness 2)\r\n"
                		+ "";
            case "3rd Year BSCS":
                return "1st Semester Courses:\r\n"
                		+ "- MATH 3 (Linear Algebra)\r\n"
                		+ "- COSC 75 (Software Engineering II)\r\n"
                		+ "- COSC 80 (Operating Systems)\r\n"
                		+ "- COSC 85 (Networks and Communications)\r\n"
                		+ "- COSC 101 (CS Elective 1: Computer Graphics and Visuals Computing)\r\n"
                		+ "- DCIT 26 (Applications Dev't and Emerging Technologies)\r\n"
                		+ "- DCIT 65 (Social and Professional Issues)\r\n"
                		+ "\r\n"
                		+ "2nd Semester Courses:\r\n"
                		+ "- GNED 09 (Life and Works of Rizal)\r\n"
                		+ "- MATH 4 (Experimental Statistics)\r\n"
                		+ "- COSC 90 (Design and Analysis and Algorithm)\r\n"
                		+ "- COSC 95 (Programming Languages)\r\n"
                		+ "- COSC 106 (CS Elective 2: Introduction to Game Development)\r\n"
                		+ "- DCIT 60 (Methods of Research)\r\n"
                		+ "- ITEC 85 (Information Assurance and Security)\r\n"
                		+ "\r\n"
                		+ "Midyear Course:\r\n"
                		+ "- COSC 199 (Practicum: 240 hours)\r\n"
                		+ "";
            case "4th Year BSCS":
                return "1st Semester Courses:\r\n"
                		+ "- ITEC 80 (Human Computer Interaction)\r\n"
                		+ "- COSC 100 (Automata Theory and Formal Languages)\r\n"
                		+ "- COSC 105 (Intelligent Systems)\r\n"
                		+ "- COSC 111 (CS Elective 3: Internet of Things)\r\n"
                		+ "- COSC 200A (Undergraduate Thesis I)\r\n"
                		+ "\r\n"
                		+ "2nd Semester Courses:\r\n"
                		+ "- GNED 07 (The Contemporary World)\r\n"
                		+ "- GNED 10 (Gender and Society)\r\n"
                		+ "- COSC 110 (Numerical and Symbolic Computation)\r\n"
                		+ "- COSC 200B (Undergraduate Thesis II)\r\n"
                		+ "";
            default:
                return "Unknown year program.";
        }
    }

    private void clearForm() {
        nameField.setText("");
        studentNumberField.setText("");
        addressField.setText("");
        sectionField.setText("");
        yearGroup.clearSelection();
        checklistPathLabel.setText("No file selected");
        cogPathLabel.setText("No file selected");
        checklistPath = null;
        cogPath = null;
    }
}
