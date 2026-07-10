package attendance.ui;

import attendance.dao.DepartmentDAO;
import attendance.model.Department;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class DepartmentPanel extends JPanel {
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    
    private JTable tblDepts;
    private DefaultTableModel tableModel;
    
    private JTextField txtSearch = new JTextField(15);
    private RoundedButton btnSearch = new RoundedButton("Search");
    private RoundedButton btnResetSearch = new RoundedButton("Clear");

    private JTextField txtDeptName = new JTextField(18);

    private RoundedButton btnSave = new RoundedButton("Save");
    private RoundedButton btnUpdate = new RoundedButton("Update");
    private RoundedButton btnDelete = new RoundedButton("Delete");
    private RoundedButton btnClear = new RoundedButton("Clear Form");
    
    private int selectedDeptId = -1;

    public DepartmentPanel() {
        setLayout(new BorderLayout(20, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initLeftTable();
        initRightForm();
        loadDepartmentsTable();
        setupListeners();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Department Settings");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Configure academic departments and branches within the college directory");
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
        
        searchBar.add(new JLabel("Search Department:  "), BorderLayout.WEST);
        searchBar.add(txtSearch, BorderLayout.CENTER);
        searchBar.add(searchBtns, BorderLayout.EAST);
        
        leftPanel.add(searchBar, BorderLayout.NORTH);

        // JTable Configuration
        String[] columns = {"ID", "Department Name"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblDepts = new JTable(tableModel);
        tblDepts.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblDepts.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblDepts.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblDepts.setRowHeight(25);
        
        // Hide ID column
        tblDepts.getColumnModel().getColumn(0).setMinWidth(0);
        tblDepts.getColumnModel().getColumn(0).setMaxWidth(0);
        tblDepts.getColumnModel().getColumn(0).setPreferredWidth(0);

        JScrollPane scrollPane = new JScrollPane(tblDepts);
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
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Card Title
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel lblFormTitle = new JLabel("DEPARTMENT DETAILS");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblFormTitle.setForeground(Color.WHITE);
        rightPanel.add(lblFormTitle, gbc);

        gbc.gridwidth = 1;
        
        // Department Name Field
        gbc.gridy = 1;
        JLabel lblDept = new JLabel("Department Name:");
        lblDept.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDept.setForeground(new Color(200, 205, 220));
        rightPanel.add(lblDept, gbc);
        
        gbc.gridy = 2;
        txtDeptName.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rightPanel.add(txtDeptName, gbc);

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

        gbc.gridy = 3;
        gbc.insets = new Insets(25, 5, 5, 5);
        rightPanel.add(btnPanel, gbc);

        // Spacer to push everything to top
        gbc.gridy = 4;
        gbc.weighty = 1.0;
        rightPanel.add(new JLabel(""), gbc);

        add(rightPanel, BorderLayout.EAST);
    }

    private void loadDepartmentsTable() {
        tableModel.setRowCount(0);
        try {
            List<Department> depts = departmentDAO.fetchAllDepartments();
            for (Department d : depts) {
                tableModel.addRow(new Object[]{
                    d.getDepartmentId(),
                    d.getDepartmentName()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load departments:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupListeners() {
        btnSave.addActionListener(e -> saveDepartment());
        btnUpdate.addActionListener(e -> updateDepartment());
        btnDelete.addActionListener(e -> deleteDepartment());
        btnClear.addActionListener(e -> clearForm());

        tblDepts.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblDepts.getSelectedRow();
                if (row != -1) {
                    selectedDeptId = (int) tableModel.getValueAt(row, 0);
                    txtDeptName.setText((String) tableModel.getValueAt(row, 1));
                }
            }
        });

        btnSearch.addActionListener(e -> performSearch());
        btnResetSearch.addActionListener(e -> {
            txtSearch.setText("");
            loadDepartmentsTable();
        });
    }

    private void performSearch() {
        String query = txtSearch.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            loadDepartmentsTable();
            return;
        }

        tableModel.setRowCount(0);
        try {
            List<Department> depts = departmentDAO.fetchAllDepartments();
            for (Department d : depts) {
                if (d.getDepartmentName().toLowerCase().contains(query)) {
                    tableModel.addRow(new Object[]{
                        d.getDepartmentId(),
                        d.getDepartmentName()
                    });
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to search departments:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveDepartment() {
        String name = txtDeptName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department Name cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Department d = new Department(0, name);
        try {
            if (departmentDAO.insert(d)) {
                JOptionPane.showMessageDialog(this, "Department saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadDepartmentsTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error saving department:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateDepartment() {
        if (selectedDeptId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = txtDeptName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department Name cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Department d = new Department(selectedDeptId, name);
        try {
            if (departmentDAO.update(d)) {
                JOptionPane.showMessageDialog(this, "Department updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearForm();
                loadDepartmentsTable();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error updating department:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteDepartment() {
        if (selectedDeptId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this department?\nNote: This might affect students, faculty, or subjects associated with it.", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                if (departmentDAO.delete(selectedDeptId)) {
                    JOptionPane.showMessageDialog(this, "Department deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    clearForm();
                    loadDepartmentsTable();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting department:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        selectedDeptId = -1;
        txtDeptName.setText("");
        tblDepts.clearSelection();
    }
}
