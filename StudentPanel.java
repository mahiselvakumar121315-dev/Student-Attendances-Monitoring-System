package attendance.ui;

import attendance.dao.DepartmentDAO;
import attendance.dao.StudentDAO;
import attendance.model.Department;
import attendance.model.Student;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class StudentPanel extends JPanel {
    private final StudentDAO studentDAO = new StudentDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    
    private JTable tblStudents;
    private DefaultTableModel tableModel;
    
    private JTextField txtSearch = new JTextField(15);
    private RoundedButton btnSearch = new RoundedButton("Search");
    private RoundedButton btnResetSearch = new RoundedButton("Clear");

    private JTextField txtRegNo = new JTextField(15);
    private JTextField txtName = new JTextField(15);
    private JComboBox<String> cmbDept = new JComboBox<>();
    private JComboBox<Integer> cmbYear = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private JComboBox<String> cmbSection = new JComboBox<>(new String[]{"A", "B", "C", "D"});
    private JTextField txtEmail = new JTextField(15);
    private JTextField txtPhone = new JTextField(15);

    private RoundedButton btnSave = new RoundedButton("Save");
    private RoundedButton btnUpdate = new RoundedButton("Update");
    private RoundedButton btnDelete = new RoundedButton("Delete");
    private RoundedButton btnClear = new RoundedButton("Clear Form");
    
    private int selectedStudentId = -1;

    public StudentPanel() {
        setLayout(new BorderLayout(20, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initLeftTable();
        initRightForm();
        loadDepartments();
        loadStudentsTable();
        setupListeners();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Student Database Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Enroll new students, search registered profiles, or update information records");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(170, 175, 195));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initLeftTable() {
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setOpaque(false);

        // Search Bar Panel
        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnSearch.setColors(new Color(60, 100, 180), new Color(40, 80, 160));
        btnResetSearch.setColors(new Color(90, 95, 110), new Color(70, 75, 90));
        
        JPanel searchBtns = new JPanel(new BorderLayout(5, 0));
        searchBtns.setOpaque(false);
        searchBtns.add(btnSearch, BorderLayout.WEST);
        searchBtns.add(btnResetSearch, BorderLayout.EAST);
        
        searchBar.add(new JLabel("Search Reg No / Name:  "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);
        
        leftPanel.add(searchBar, BorderLayout.NORTH);

        // JTable Configuration
        String[] columns = {"ID", "Register Number", "Student Name", "Department", "Year", "Section", "Email", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblStudents = new JTable(tableModel);
        tblStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblStudents.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblStudents.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblStudents.setRowHeight(25);
        
        // Hide ID column
        tblStudents.getColumnModel().getColumn(0).setMinWidth(0);
        tblStudents.getColumnModel().getColumn(0).setMaxWidth(0);
        tblStudents.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scrollPane = new JScrollPane(tblStudents);
        scrollPane.setPreferredSize(new Dimension(500, 0));
        leftPanel.add(scrollPane, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.CENTER);
    }

    private void initRightForm() {
        JPanel rightPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 10)); // translucent card
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(255, 255, 255, 20));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(340, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblFormTitle = new JLabel("STUDENT PROFILE FORM");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFormTitle.setForeground(Color.WHITE);
        lblFormTitle.setHorizontalAlignment(JLabel.CENTER);
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(lblFormTitle, gbc);

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = new Color(200, 205, 220);

        // Fields Setup
        String[] labels = {"Register No:", "Full Name:", "Department:", "Year:", "Section:", "Email ID:", "Phone No:"};
        Object[] fields = {txtRegNo, txtName, cmbDept, cmbYear, cmbSection, txtEmail, txtPhone};

        gbc.gridwidth = 1;
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setFont(labelFont);
            lbl.setForeground(labelColor);
            rightPanel.add(lbl, gbc);

            gbc.gridx = 1;
            rightPanel.add((javax.swing.JComponent) fields[i], gbc);
        }

        // Action Buttons Setup
        btnSave.setColors(new Color(46, 204, 113), new Color(39, 174, 96));
        btnUpdate.setColors(new Color(241, 196, 15), new Color(211, 84, 0));
        btnDelete.setColors(new Color(231, 76, 60), new Color(192, 57, 43));
        btnClear.setColors(new Color(127, 140, 141), new Color(108, 117, 125));

        JPanel actionsGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        actionsGrid.setOpaque(false);
        actionsGrid.add(btnSave);
        actionsGrid.add(btnUpdate);
        actionsGrid.add(btnDelete);
        actionsGrid.add(btnClear);

        gbc.gridx = 0; gbc.gridy = labels.length + 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        rightPanel.add(actionsGrid, gbc);

        add(rightPanel, BorderLayout.EAST);
    }

    private void loadDepartments() {
        try {
            List<Department> depts = departmentDAO.fetchAllDepartments();
            cmbDept.removeAllItems();
            for (Department d : depts) {
                cmbDept.addItem(d.getDepartmentName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadStudentsTable() {
        try {
            List<Student> list = studentDAO.fetchAll();
            populateTable(list);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void populateTable(List<Student> list) {
        tableModel.setRowCount(0);
        for (Student s : list) {
            tableModel.addRow(new Object[]{
                s.getStudentId(),
                s.getRegisterNo(),
                s.getStudentName(),
                s.getDepartment(),
                s.getYear(),
                s.getSection(),
                s.getEmail(),
                s.getPhone()
            });
        }
    }

    private void setupListeners() {
        // Table row click selection listener
        tblStudents.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblStudents.getSelectedRow();
                if (row != -1) {
                    selectedStudentId = (int) tblStudents.getValueAt(row, 0);
                    txtRegNo.setText((String) tblStudents.getValueAt(row, 1));
                    txtName.setText((String) tblStudents.getValueAt(row, 2));
                    cmbDept.setSelectedItem((String) tblStudents.getValueAt(row, 3));
                    cmbYear.setSelectedItem((Integer) tblStudents.getValueAt(row, 4));
                    cmbSection.setSelectedItem((String) tblStudents.getValueAt(row, 5));
                    txtEmail.setText((String) tblStudents.getValueAt(row, 6));
                    txtPhone.setText((String) tblStudents.getValueAt(row, 7));
                }
            }
        });

        // Save Click
        btnSave.addActionListener(e -> {
            if (validateForm()) {
                Student s = extractStudent();
                try {
                    boolean success = studentDAO.insert(s);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Student registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadStudentsTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to register student.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Update Click
        btnUpdate.addActionListener(e -> {
            if (selectedStudentId == -1) {
                JOptionPane.showMessageDialog(this, "Select a student from the table first!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (validateForm()) {
                Student s = extractStudent();
                s.setStudentId(selectedStudentId);
                try {
                    boolean success = studentDAO.update(s);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Student record updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadStudentsTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to update record.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Delete Click
        btnDelete.addActionListener(e -> {
            if (selectedStudentId == -1) {
                JOptionPane.showMessageDialog(this, "Select a student from the table first!", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int choice = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete student: " + txtName.getText() + "?\nAll associated attendance records will be removed.", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (choice == JOptionPane.YES_OPTION) {
                try {
                    boolean success = studentDAO.delete(selectedStudentId);
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Student record deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        clearForm();
                        loadStudentsTable();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete student.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Database error:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Clear Form Click
        btnClear.addActionListener(e -> clearForm());

        // Search Click
        btnSearch.addActionListener(e -> performSearch());
        txtSearch.addActionListener(e -> performSearch());

        // Reset Search Click
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadStudentsTable();
        });
    }

    private void performSearch() {
        String query = txtSearch.getText().trim();
        if (query.isEmpty()) {
            loadStudentsTable();
            return;
        }
        try {
            // Find student by exact register no first
            Student s = studentDAO.search(query);
            if (s != null) {
                populateTable(List.of(s));
            } else {
                // Otherwise do a pattern-based filter on the full student list loaded in memory for names
                List<Student> all = studentDAO.fetchAll();
                List<Student> filtered = all.stream().filter(std -> 
                    std.getStudentName().toLowerCase().contains(query.toLowerCase()) || 
                    std.getRegisterNo().toLowerCase().contains(query.toLowerCase())
                ).toList();
                populateTable(filtered);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private boolean validateForm() {
        String regNo = txtRegNo.getText().trim();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();

        if (regNo.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Register Number and Name are required fields!", "Validation Warning", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (cmbDept.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select/add a department first!", "Validation Warning", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Email validation pattern
        if (!email.isEmpty()) {
            String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
            if (!Pattern.compile(emailRegex).matcher(email).matches()) {
                JOptionPane.showMessageDialog(this, "Invalid Email ID format!", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }

        // Phone validation (numeric check)
        if (!phone.isEmpty() && !phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be a 10-digit number!", "Validation Warning", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    private Student extractStudent() {
        return new Student(
            txtRegNo.getText().trim(),
            txtName.getText().trim(),
            (String) cmbDept.getSelectedItem(),
            (Integer) cmbYear.getSelectedItem(),
            (String) cmbSection.getSelectedItem(),
            txtEmail.getText().trim(),
            txtPhone.getText().trim()
        );
    }

    private void clearForm() {
        selectedStudentId = -1;
        txtRegNo.setText("");
        txtName.setText("");
        if (cmbDept.getItemCount() > 0) cmbDept.setSelectedIndex(0);
        cmbYear.setSelectedIndex(0);
        cmbSection.setSelectedIndex(0);
        txtEmail.setText("");
        txtPhone.setText("");
        tblStudents.clearSelection();
    }

    public void refresh() {
        loadDepartments();
        loadStudentsTable();
    }
}
