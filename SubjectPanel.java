package attendance.ui;

import attendance.dao.DepartmentDAO;
import attendance.dao.FacultyDAO;
import attendance.dao.SubjectDAO;
import attendance.model.Department;
import attendance.model.Faculty;
import attendance.model.Subject;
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
import java.util.ArrayList;
import java.util.List;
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

public class SubjectPanel extends JPanel {
    private final SubjectDAO subjectDAO = new SubjectDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final FacultyDAO facultyDAO = new FacultyDAO();
    
    private JTable tblSubjects;
    private DefaultTableModel tableModel;
    
    private JTextField txtSearch = new JTextField(15);
    private RoundedButton btnSearch = new RoundedButton("Search");
    private RoundedButton btnResetSearch = new RoundedButton("Clear");

    private JTextField txtSubjectName = new JTextField(15);
    private JComboBox<String> cmbDept = new JComboBox<>();
    private JComboBox<Integer> cmbYear = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private JComboBox<Integer> cmbSem = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8});
    private JComboBox<Object> cmbFaculty = new JComboBox<>();

    private RoundedButton btnSave = new RoundedButton("Save");
    private RoundedButton btnUpdate = new RoundedButton("Update");
    private RoundedButton btnDelete = new RoundedButton("Delete");
    private RoundedButton btnClear = new RoundedButton("Clear Form");
    
    private int selectedSubjectId = -1;

    public SubjectPanel() {
        setLayout(new BorderLayout(20, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initLeftTable();
        initRightForm();
        loadDepartments();
        loadFaculty();
        loadSubjectsTable();
        setupListeners();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Subject Catalog Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Add academic courses, configure year/semester settings, and assign teaching instructors");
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
        
        searchBar.add(new JLabel("Search Subjects:  "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);
        
        leftPanel.add(searchBar, BorderLayout.NORTH);

        // JTable Configuration
        String[] columns = {"ID", "Subject Name", "Department", "Year", "Semester", "Assigned Instructor"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblSubjects = new JTable(tableModel);
        tblSubjects.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblSubjects.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblSubjects.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblSubjects.setRowHeight(25);
        
        // Hide ID column
        tblSubjects.getColumnModel().getColumn(0).setMinWidth(0);
        tblSubjects.getColumnModel().getColumn(0).setMaxWidth(0);
        tblSubjects.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scrollPane = new JScrollPane(tblSubjects);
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
        rightPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        rightPanel.setPreferredSize(new Dimension(380, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Card Title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblFormTitle = new JLabel("SUBJECT SPECIFICATION");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFormTitle.setForeground(Color.WHITE);
        rightPanel.add(lblFormTitle, gbc);

        gbc.gridwidth = 1;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = new Color(200, 205, 220);

        // Subject Name
        gbc.gridy = 1;
        JLabel lblName = new JLabel("Subject Name:");
        lblName.setFont(labelFont); lblName.setForeground(labelColor);
        rightPanel.add(lblName, gbc);
        gbc.gridy = 2;
        txtSubjectName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rightPanel.add(txtSubjectName, gbc);

        // Department
        gbc.gridy = 3;
        JLabel lblDept = new JLabel("Department:");
        lblDept.setFont(labelFont); lblDept.setForeground(labelColor);
        rightPanel.add(lblDept, gbc);
        gbc.gridy = 4;
        cmbDept.setPreferredSize(new Dimension(0, 28));
        rightPanel.add(cmbDept, gbc);

        // Year & Semester (Side-by-side)
        JPanel gridYS = new JPanel(new GridLayout(2, 2, 10, 5));
        gridYS.setOpaque(false);
        JLabel lblY = new JLabel("Year:"); lblY.setFont(labelFont); lblY.setForeground(labelColor);
        JLabel lblS = new JLabel("Semester:"); lblS.setFont(labelFont); lblS.setForeground(labelColor);
        gridYS.add(lblY);
        gridYS.add(lblS);
        cmbYear.setPreferredSize(new Dimension(0, 28));
        cmbSem.setPreferredSize(new Dimension(0, 28));
        gridYS.add(cmbYear);
        gridYS.add(cmbSem);

        gbc.gridy = 5;
        rightPanel.add(gridYS, gbc);

        // Assigned Faculty Instructor
        gbc.gridy = 6;
        JLabel lblFac = new JLabel("Assign Instructor:");
        lblFac.setFont(labelFont); lblFac.setForeground(labelColor);
        rightPanel.add(lblFac, gbc);
        gbc.gridy = 7;
        cmbFaculty.setPreferredSize(new Dimension(0, 28));
        rightPanel.add(cmbFaculty, gbc);

        // Buttons Section
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnPanel.setOpaque(false);
        
        btnSave.setColors(new Color(46, 204, 113), new Color(39, 174, 96));
        btnUpdate.setColors(new Color(241, 196, 15), new Color(212, 172, 13));
        btnDelete.setColors(new Color(231, 76, 60), new Color(192, 57, 43));
        btnClear.setColors(new Color(149, 165, 166), new Color(127, 140, 141));

        btnPanel.add(btnSave);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridy = 8;
        gbc.insets = new Insets(20, 5, 5, 5);
        rightPanel.add(btnPanel, gbc);

        // Spacer to push everything to top
        gbc.gridy = 9;
        gbc.weighty = 1.0;
        rightPanel.add(new JLabel(""), gbc);

        add(rightPanel, BorderLayout.EAST);
    }

    private void loadDepartments() {
        cmbDept.removeAllItems();
        try {
            List<Department> depts = departmentDAO.fetchAllDepartments();
            for (Department d : depts) {
                cmbDept.addItem(d.getDepartmentName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadFaculty() {
        cmbFaculty.removeAllItems();
        cmbFaculty.addItem("None (Unassigned)");
        try {
            List<Faculty> list = facultyDAO.fetchAll();
            for (Faculty f : list) {
                cmbFaculty.addItem(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadSubjectsTable() {
        tableModel.setRowCount(0);
        try {
            List<Subject> subjects = subjectDAO.fetchAll();
            List<Faculty> facultyList = facultyDAO.fetchAll();
            
            for (Subject s : subjects) {
                // Find faculty name
                String facultyName = "Unassigned";
                if (s.getFacultyId() > 0) {
                    for (Faculty f : facultyList) {
                        if (f.getFacultyId() == s.getFacultyId()) {
                            facultyName = f.getFacultyName();
                            break;
                        }
                    }
                }
                
                tableModel.addRow(new Object[]{
                    s.getSubjectId(),
                    s.getSubjectName(),
                    s.getDepartment(),
                    s.getYear(),
                    s.getSemesterVal(),
                    facultyName
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load subjects catalog:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupListeners() {
        btnSave.addActionListener(e -> saveSubject());
        btnUpdate.addActionListener(e -> updateSubject());
        btnDelete.addActionListener(e -> deleteSubject());
        btnClear.addActionListener(e -> clearForm());

        tblSubjects.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblSubjects.getSelectedRow();
                if (row != -1) {
                    selectedSubjectId = (int) tableModel.getValueAt(row, 0);
                    txtSubjectName.setText((String) tableModel.getValueAt(row, 1));
                    cmbDept.setSelectedItem(tableModel.getValueAt(row, 2));
                    cmbYear.setSelectedItem(tableModel.getValueAt(row, 3));
                    cmbSem.setSelectedItem(tableModel.getValueAt(row, 4));

                    String facultyName = (String) tableModel.getValueAt(row, 5);
                    if ("Unassigned".equals(facultyName)) {
                        cmbFaculty.setSelectedIndex(0); // "None (Unassigned)"
                    } else {
                        for (int i = 1; i < cmbFaculty.getItemCount(); i++) {
                            Object item = cmbFaculty.getItemAt(i);
                            if (item instanceof Faculty && ((Faculty) item).getFacultyName().equals(facultyName)) {
                                cmbFaculty.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                }
            }
        });

        btnSearch.addActionListener(e -> performSearch());
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadSubjectsTable();
        });
    }

    private void performSearch() {
        String query = txtSearch.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadSubjectsTable();
            return;
        }

        tableModel.setRowCount(0);
        try {
            List<Subject> subjects = subjectDAO.fetchAll();
            List<Faculty> facultyList = facultyDAO.fetchAll();
            
            for (Subject s : subjects) {
                String facultyName = "Unassigned";
                if (s.getFacultyId() > 0) {
                    for (Faculty f : facultyList) {
                        if (f.getFacultyId() == s.getFacultyId()) {
                            facultyName = f.getFacultyName();
                            break;
                        }
                    }
                }

                if (s.getSubjectName().toLowerCase().contains(query) || 
                    s.getDepartment().toLowerCase().contains(query) || 
                    facultyName.toLowerCase().contains(query)) {
                    
                    tableModel.addRow(new Object[]{
                        s.getSubjectId(),
                        s.getSubjectName(),
                        s.getDepartment(),
                        s.getYear(),
                        s.getSemesterVal(),
                        facultyName
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to search subjects:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveSubject() {
        String name = txtSubjectName.getText().trim();
        String dept = (String) cmbDept.getSelectedItem();
        Integer year = (Integer) cmbYear.getSelectedItem();
        Integer sem = (Integer) cmbSem.getSelectedItem();
        Object facSelection = cmbFaculty.getSelectedItem();

        if (name.isEmpty() || dept == null || year == null || sem == null) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int facultyId = 0;
        if (facSelection instanceof Faculty) {
            facultyId = ((Faculty) facSelection).getFacultyId();
        }

        Subject s = new Subject(0, name, dept, year, sem, facultyId);
        try {
            if (subjectDAO.insert(s)) {
                JOptionPane.showMessageDialog(this, "Subject saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadSubjectsTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving subject:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSubject() {
        if (selectedSubjectId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a subject from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtSubjectName.getText().trim();
        String dept = (String) cmbDept.getSelectedItem();
        Integer year = (Integer) cmbYear.getSelectedItem();
        Integer sem = (Integer) cmbSem.getSelectedItem();
        Object facSelection = cmbFaculty.getSelectedItem();

        if (name.isEmpty() || dept == null || year == null || sem == null) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int facultyId = 0;
        if (facSelection instanceof Faculty) {
            facultyId = ((Faculty) facSelection).getFacultyId();
        }

        Subject s = new Subject(selectedSubjectId, name, dept, year, sem, facultyId);
        try {
            if (subjectDAO.update(s)) {
                JOptionPane.showMessageDialog(this, "Subject updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadSubjectsTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating subject:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSubject() {
        if (selectedSubjectId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a subject from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this subject?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (subjectDAO.delete(selectedSubjectId)) {
                    JOptionPane.showMessageDialog(this, "Subject deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadSubjectsTable();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting subject:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedSubjectId = -1;
        txtSubjectName.setText("");
        cmbYear.setSelectedIndex(0);
        cmbSem.setSelectedIndex(0);
        cmbFaculty.setSelectedIndex(0);
        tblSubjects.clearSelection();
    }
    
    // Add public load methods to allow refreshing when navigation is clicked or other panels update
    public void refresh() {
        loadDepartments();
        loadFaculty();
        loadSubjectsTable();
    }
}
