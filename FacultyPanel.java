package attendance.ui;

import attendance.dao.DepartmentDAO;
import attendance.dao.FacultyDAO;
import attendance.model.Department;
import attendance.model.Faculty;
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
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class FacultyPanel extends JPanel {
    private final FacultyDAO facultyDAO = new FacultyDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    
    private JTable tblFaculty;
    private DefaultTableModel tableModel;
    
    private JTextField txtSearch = new JTextField(15);
    private RoundedButton btnSearch = new RoundedButton("Search");
    private RoundedButton btnResetSearch = new RoundedButton("Clear");

    private JTextField txtFacultyName = new JTextField(15);
    private JComboBox<String> cmbDept = new JComboBox<>();
    private JTextField txtUsername = new JTextField(15);
    private JPasswordField txtPassword = new JPasswordField(15);

    private RoundedButton btnSave = new RoundedButton("Save");
    private RoundedButton btnUpdate = new RoundedButton("Update");
    private RoundedButton btnDelete = new RoundedButton("Delete");
    private RoundedButton btnClear = new RoundedButton("Clear Form");
    
    private int selectedFacultyId = -1;
    private String selectedFacultyUsername = "";

    public FacultyPanel() {
        setLayout(new BorderLayout(20, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initLeftTable();
        initRightForm();
        loadDepartments();
        loadFacultyTable();
        setupListeners();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Faculty Directory Management");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Register faculty members, manage roles, and assign departments");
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
        
        searchBar.add(new JLabel("Search Faculty:  "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);
        
        leftPanel.add(searchBar, BorderLayout.NORTH);

        // JTable Configuration
        String[] columns = {"ID", "Faculty Name", "Department", "Username", "Password"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblFaculty = new JTable(tableModel);
        tblFaculty.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblFaculty.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblFaculty.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblFaculty.setRowHeight(25);
        
        // Hide ID and Password columns
        tblFaculty.getColumnModel().getColumn(0).setMinWidth(0);
        tblFaculty.getColumnModel().getColumn(0).setMaxWidth(0);
        tblFaculty.getColumnModel().getColumn(0).setPreferredWidth(0);
        
        tblFaculty.getColumnModel().getColumn(4).setMinWidth(0);
        tblFaculty.getColumnModel().getColumn(4).setMaxWidth(0);
        tblFaculty.getColumnModel().getColumn(4).setPreferredWidth(0);

        JScrollPane scrollPane = new JScrollPane(tblFaculty);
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
        JLabel lblFormTitle = new JLabel("FACULTY INFORMATION");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFormTitle.setForeground(Color.WHITE);
        rightPanel.add(lblFormTitle, gbc);

        gbc.gridwidth = 1;
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = new Color(200, 205, 220);

        // Name
        gbc.gridy = 1;
        JLabel lblName = new JLabel("Faculty Name:");
        lblName.setFont(labelFont); lblName.setForeground(labelColor);
        rightPanel.add(lblName, gbc);
        gbc.gridy = 2;
        txtFacultyName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rightPanel.add(txtFacultyName, gbc);

        // Department
        gbc.gridy = 3;
        JLabel lblDept = new JLabel("Department:");
        lblDept.setFont(labelFont); lblDept.setForeground(labelColor);
        rightPanel.add(lblDept, gbc);
        gbc.gridy = 4;
        cmbDept.setPreferredSize(new Dimension(0, 28));
        rightPanel.add(cmbDept, gbc);

        // Username
        gbc.gridy = 5;
        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(labelFont); lblUser.setForeground(labelColor);
        rightPanel.add(lblUser, gbc);
        gbc.gridy = 6;
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rightPanel.add(txtUsername, gbc);

        // Password
        gbc.gridy = 7;
        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(labelFont); lblPass.setForeground(labelColor);
        rightPanel.add(lblPass, gbc);
        gbc.gridy = 8;
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rightPanel.add(txtPassword, gbc);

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

        gbc.gridy = 9;
        gbc.insets = new Insets(20, 5, 5, 5);
        rightPanel.add(btnPanel, gbc);

        // Spacer to push everything to top
        gbc.gridy = 10;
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

    private void loadFacultyTable() {
        tableModel.setRowCount(0);
        try {
            List<Faculty> list = facultyDAO.fetchAll();
            for (Faculty f : list) {
                tableModel.addRow(new Object[]{
                    f.getFacultyId(),
                    f.getFacultyName(),
                    f.getDepartment(),
                    f.getUsername(),
                    f.getPassword()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load faculty directory:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupListeners() {
        btnSave.addActionListener(e -> saveFaculty());
        btnUpdate.addActionListener(e -> updateFaculty());
        btnDelete.addActionListener(e -> deleteFaculty());
        btnClear.addActionListener(e -> clearForm());

        tblFaculty.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblFaculty.getSelectedRow();
                if (row != -1) {
                    selectedFacultyId = (int) tableModel.getValueAt(row, 0);
                    txtFacultyName.setText((String) tableModel.getValueAt(row, 1));
                    cmbDept.setSelectedItem(tableModel.getValueAt(row, 2));
                    
                    selectedFacultyUsername = (String) tableModel.getValueAt(row, 3);
                    txtUsername.setText(selectedFacultyUsername);
                    txtPassword.setText((String) tableModel.getValueAt(row, 4));
                }
            }
        });

        btnSearch.addActionListener(e -> performSearch());
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadFacultyTable();
        });
    }

    private void performSearch() {
        String query = txtSearch.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadFacultyTable();
            return;
        }

        tableModel.setRowCount(0);
        try {
            List<Faculty> list = facultyDAO.fetchAll();
            for (Faculty f : list) {
                if (f.getFacultyName().toLowerCase().contains(query) || f.getDepartment().toLowerCase().contains(query)) {
                    tableModel.addRow(new Object[]{
                        f.getFacultyId(),
                        f.getFacultyName(),
                        f.getDepartment(),
                        f.getUsername(),
                        f.getPassword()
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to search faculty directory:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveFaculty() {
        String name = txtFacultyName.getText().trim();
        String dept = (String) cmbDept.getSelectedItem();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || dept == null || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Faculty f = new Faculty(0, name, dept, user, pass);
        try {
            if (facultyDAO.registerFaculty(f)) {
                JOptionPane.showMessageDialog(this, "Faculty registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadFacultyTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error registering faculty:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateFaculty() {
        if (selectedFacultyId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a faculty member from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtFacultyName.getText().trim();
        String dept = (String) cmbDept.getSelectedItem();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (name.isEmpty() || dept == null || user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Faculty f = new Faculty(selectedFacultyId, name, dept, user, pass);
        try {
            if (facultyDAO.update(f, selectedFacultyUsername)) {
                JOptionPane.showMessageDialog(this, "Faculty profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadFacultyTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating faculty:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteFaculty() {
        if (selectedFacultyId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a faculty member from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this faculty member?\nTheir corresponding user login account will also be removed.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (facultyDAO.delete(selectedFacultyId, selectedFacultyUsername)) {
                    JOptionPane.showMessageDialog(this, "Faculty profile deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadFacultyTable();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting faculty:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedFacultyId = -1;
        selectedFacultyUsername = "";
        txtFacultyName.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        tblFaculty.clearSelection();
    }

    public void refresh() {
        loadDepartments();
        loadFacultyTable();
    }
}
