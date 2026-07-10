package attendance.ui;

import attendance.dao.AttendanceDAO;
import attendance.dao.DepartmentDAO;
import attendance.dao.FacultyDAO;
import attendance.dao.StudentDAO;
import attendance.model.Attendance;
import attendance.model.Department;
import attendance.model.Subject;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class AttendancePanel extends JPanel {
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final FacultyDAO facultyDAO = new FacultyDAO();

    // Selectors
    private final JComboBox<String> cmbDept = new JComboBox<>();
    private final JComboBox<Integer> cmbYear = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private final JComboBox<String> cmbSection = new JComboBox<>();
    private final JComboBox<Subject> cmbSubject = new JComboBox<>();
    private final JComboBox<String> cmbPeriod = new JComboBox<>(new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
    private final JTextField txtDate = new JTextField(10);
    
    private final RoundedButton btnLoad = new RoundedButton("Load Class");

    // Grid JTable
    private JTable tblAttendance;
    private DefaultTableModel tableModel;
    
    // Quick Actions & Submit
    private final RoundedButton btnMarkAllPresent = new RoundedButton("Mark All Present");
    private final RoundedButton btnMarkAllAbsent = new RoundedButton("Mark All Absent");
    private final RoundedButton btnSubmit = new RoundedButton("Submit Attendance");
    
    private List<Attendance> loadedAttendanceList = new ArrayList<>();
    private final String currentUsername;

    public AttendancePanel(String currentUsername) {
        this.currentUsername = currentUsername;
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initFilterPanel();
        initAttendanceGrid();
        initListeners();
        
        // Initial loaders
        loadDepartments();
        updateSectionsAndSubjects();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Take Class Attendance");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Filter class sections, retrieve student rosters, and log student presence");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(170, 175, 195));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initFilterPanel() {
        JPanel filterCard = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        filterCard.setOpaque(false);
        filterCard.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = new Color(200, 205, 220);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblDept = new JLabel("Department:");
        lblDept.setFont(labelFont);
        lblDept.setForeground(labelColor);
        filterCard.add(lblDept, gbc);
        gbc.gridx = 1;
        cmbDept.setPreferredSize(new Dimension(200, 28));
        filterCard.add(cmbDept, gbc);

        gbc.gridx = 2;
        JLabel lblYear = new JLabel("Year:");
        lblYear.setFont(labelFont);
        lblYear.setForeground(labelColor);
        filterCard.add(lblYear, gbc);
        gbc.gridx = 3;
        cmbYear.setPreferredSize(new Dimension(80, 28));
        filterCard.add(cmbYear, gbc);

        gbc.gridx = 4;
        JLabel lblSection = new JLabel("Section:");
        lblSection.setFont(labelFont);
        lblSection.setForeground(labelColor);
        filterCard.add(lblSection, gbc);
        gbc.gridx = 5;
        cmbSection.setPreferredSize(new Dimension(80, 28));
        filterCard.add(cmbSection, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblSubject = new JLabel("Subject:");
        lblSubject.setFont(labelFont);
        lblSubject.setForeground(labelColor);
        filterCard.add(lblSubject, gbc);
        gbc.gridx = 1;
        cmbSubject.setPreferredSize(new Dimension(200, 28));
        filterCard.add(cmbSubject, gbc);

        gbc.gridx = 2;
        JLabel lblPeriod = new JLabel("Period:");
        lblPeriod.setFont(labelFont);
        lblPeriod.setForeground(labelColor);
        filterCard.add(lblPeriod, gbc);
        gbc.gridx = 3;
        cmbPeriod.setPreferredSize(new Dimension(80, 28));
        filterCard.add(cmbPeriod, gbc);

        gbc.gridx = 4;
        JLabel lblDate = new JLabel("Date (yyyy-MM-dd):");
        lblDate.setFont(labelFont);
        lblDate.setForeground(labelColor);
        filterCard.add(lblDate, gbc);
        gbc.gridx = 5;
        txtDate.setText(new SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDate.setPreferredSize(new Dimension(100, 28));
        filterCard.add(txtDate, gbc);

        // Row 3 Button
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 6;
        gbc.insets = new Insets(10, 10, 5, 10);
        btnLoad.setColors(new Color(74, 144, 226), new Color(53, 122, 204));
        btnLoad.setPreferredSize(new Dimension(0, 30));
        filterCard.add(btnLoad, gbc);

        add(filterCard, BorderLayout.NORTH);
    }

    private void initAttendanceGrid() {
        JPanel gridPanel = new JPanel(new BorderLayout(0, 10));
        gridPanel.setOpaque(false);

        // Table Model Setup
        // Column 2 will be a JCheckBox (Boolean) for "Present" status
        String[] columns = {"ID", "Register Number", "Student Name", "Is Present?", "StatusText"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) {
                    return Boolean.class; // Renders as Checkbox
                }
                return String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Only the Checkbox column is editable
            }
        };

        tblAttendance = new JTable(tableModel);
        tblAttendance.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblAttendance.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblAttendance.setRowHeight(28);

        // Hide ID and StatusText column
        tblAttendance.getColumnModel().getColumn(0).setMinWidth(0);
        tblAttendance.getColumnModel().getColumn(0).setMaxWidth(0);
        tblAttendance.getColumnModel().getColumn(0).setPreferredWidth(0);
        tblAttendance.getColumnModel().getColumn(4).setMinWidth(0);
        tblAttendance.getColumnModel().getColumn(4).setMaxWidth(0);
        tblAttendance.getColumnModel().getColumn(4).setPreferredWidth(0);

        // Listen for checkbox state changes to update the hidden StatusText
        tableModel.addTableModelListener(e -> {
            int row = e.getFirstRow();
            int col = e.getColumn();
            if (col == 3 && row != -1) {
                Boolean isPresent = (Boolean) tableModel.getValueAt(row, 3);
                tableModel.setValueAt(isPresent ? "Present" : "Absent", row, 4);
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblAttendance);
        gridPanel.add(scrollPane, BorderLayout.CENTER);

        // Bottom Actions Panel
        JPanel footerBar = new JPanel(new BorderLayout());
        footerBar.setOpaque(false);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftActions.setOpaque(false);
        btnMarkAllPresent.setColors(new Color(39, 174, 96), new Color(30, 140, 70));
        btnMarkAllAbsent.setColors(new Color(192, 57, 43), new Color(150, 40, 30));
        leftActions.add(btnMarkAllPresent);
        leftActions.add(btnMarkAllAbsent);

        btnSubmit.setColors(new Color(142, 68, 173), new Color(110, 50, 140));
        btnSubmit.setPreferredSize(new Dimension(180, 32));

        footerBar.add(leftActions, BorderLayout.WEST);
        footerBar.add(btnSubmit, BorderLayout.EAST);

        gridPanel.add(footerBar, BorderLayout.SOUTH);

        add(gridPanel, BorderLayout.CENTER);
    }

    private void loadDepartments() {
        try {
            List<Department> list = departmentDAO.fetchAllDepartments();
            cmbDept.removeAllItems();
            for (Department d : list) {
                cmbDept.addItem(d.getDepartmentName());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateSectionsAndSubjects() {
        String dept = (String) cmbDept.getSelectedItem();
        Integer year = (Integer) cmbYear.getSelectedItem();

        if (dept == null || year == null) return;

        try {
            // Load Sections
            List<String> sections = departmentDAO.fetchSections(dept, year);
            cmbSection.removeAllItems();
            for (String sec : sections) {
                cmbSection.addItem(sec);
            }

            // Load Subjects
            List<Subject> subjects = departmentDAO.fetchSubjectsByFilter(dept, year);
            cmbSubject.removeAllItems();
            for (Subject s : subjects) {
                cmbSubject.addItem(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void initListeners() {
        cmbDept.addActionListener(e -> updateSectionsAndSubjects());
        cmbYear.addActionListener(e -> updateSectionsAndSubjects());

        btnLoad.addActionListener(e -> loadClassRoster());

        btnMarkAllPresent.addActionListener(e -> toggleAllAttendance(true));
        btnMarkAllAbsent.addActionListener(e -> toggleAllAttendance(false));

        btnSubmit.addActionListener(e -> submitAttendance());
    }

    private void loadClassRoster() {
        String dept = (String) cmbDept.getSelectedItem();
        Integer year = (Integer) cmbYear.getSelectedItem();
        String sec = (String) cmbSection.getSelectedItem();
        Subject sub = (Subject) cmbSubject.getSelectedItem();
        String period = (String) cmbPeriod.getSelectedItem();
        String dateStr = txtDate.getText().trim();

        if (dept == null || year == null || sec == null || sub == null || period == null || dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all selections first!", "Form Incomplete", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate Date format
        Date sqlDate;
        try {
            sqlDate = Date.valueOf(dateStr);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date format! Please use yyyy-MM-dd.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Fetch records from DB (if not yet marked, returns list with status "Absent" by default)
            loadedAttendanceList = attendanceDAO.fetchAttendanceByFilter(dept, year, sec, sub.getSubjectName(), sqlDate, period);
            
            tableModel.setRowCount(0);
            if (loadedAttendanceList.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No registered students found for " + dept + " - Year " + year + " Sec " + sec, "Roster Empty", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Check if attendance records were already marked or are completely new
            boolean alreadyLogged = false;
            for (Attendance a : loadedAttendanceList) {
                if (a.getAttendanceId() > 0) {
                    alreadyLogged = true;
                    break;
                }
            }

            for (Attendance a : loadedAttendanceList) {
                // If it is completely new (not logged yet), default them to True (Present) for convenience
                boolean isPresentVal = alreadyLogged ? "Present".equals(a.getStatus()) : true;
                
                tableModel.addRow(new Object[]{
                    a.getStudentId(),
                    a.getRegisterNo(),
                    a.getStudentName(),
                    isPresentVal,
                    isPresentVal ? "Present" : "Absent"
                });
            }

            if (alreadyLogged) {
                JOptionPane.showMessageDialog(this, "Loaded existing attendance records logged for this session.", "Records Found", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "No saved records found for this slot. Displaying roster (all default Present).", "New Session", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load class: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void toggleAllAttendance(boolean present) {
        int rows = tableModel.getRowCount();
        for (int i = 0; i < rows; i++) {
            tableModel.setValueAt(present, i, 3);
            tableModel.setValueAt(present ? "Present" : "Absent", i, 4);
        }
    }

    private void submitAttendance() {
        if (tableModel.getRowCount() == 0 || loadedAttendanceList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No class roster loaded! Load class before submitting.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dateStr = txtDate.getText().trim();
        Date sqlDate;
        try {
            sqlDate = Date.valueOf(dateStr);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date format!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Retrieve current Faculty user ID if possible
        int facultyId = -1;
        try {
            // Find faculty ID associated with this username
            attendance.model.Faculty f = facultyDAO.validateFaculty(currentUsername, ""); 
            // In our system, if they are admin, facultyId can remain -1, or we default to Faculty ID 1.
            if (f != null) {
                facultyId = f.getFacultyId();
            } else {
                // Default fallback if logged in as admin
                facultyId = 1;
            }
        } catch (Exception ex) {
            facultyId = 1;
        }

        List<Attendance> saveList = new ArrayList<>();
        int rows = tableModel.getRowCount();
        
        Subject sub = (Subject) cmbSubject.getSelectedItem();
        String period = (String) cmbPeriod.getSelectedItem();

        for (int i = 0; i < rows; i++) {
            int studentId = (int) tableModel.getValueAt(i, 0);
            boolean isPresent = (boolean) tableModel.getValueAt(i, 3);
            String statusText = isPresent ? "Present" : "Absent";

            Attendance att = new Attendance();
            att.setStudentId(studentId);
            att.setFacultyId(facultyId);
            att.setDate(sqlDate);
            att.setPeriod(period);
            att.setSubject(sub.getSubjectName());
            att.setStatus(statusText);
            
            saveList.add(att);
        }

        try {
            boolean success = attendanceDAO.saveOrUpdateAttendance(saveList);
            if (success) {
                JOptionPane.showMessageDialog(this, "Attendance logged and saved successfully in database!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save attendance records.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database operation failed:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
