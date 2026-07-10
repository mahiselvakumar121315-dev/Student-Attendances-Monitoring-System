package attendance.ui;

import attendance.dao.DepartmentDAO;
import attendance.model.Department;
import attendance.service.AttendanceService;
import attendance.service.ExportService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ReportsPanel extends JPanel {
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final AttendanceService attendanceService;

    // Filters
    private final JComboBox<String> cmbDept = new JComboBox<>();
    private final JComboBox<Integer> cmbYear = new JComboBox<>(new Integer[]{1, 2, 3, 4});
    private final JComboBox<String> cmbSection = new JComboBox<>();
    private final JComboBox<String> cmbReportType = new JComboBox<>(new String[]{"Daily Report", "Weekly Report", "Monthly Report", "Semester Report"});
    
    private final RoundedButton btnGenerate = new RoundedButton("Generate Report");
    private final RoundedButton btnExportPDF = new RoundedButton("Export PDF");
    private final RoundedButton btnExportExcel = new RoundedButton("Export Excel");

    // Table
    private JTable tblReports;
    private DefaultTableModel tableModel;
    private List<Map<String, Object>> currentReportData = new ArrayList<>();

    public ReportsPanel(AttendanceService service) {
        this.attendanceService = service;
        setLayout(new BorderLayout(0, 15));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initFilterCard();
        initReportGrid();
        setupListeners();
        
        loadDepartments();
        updateSections();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Attendance Report Generator");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Generate class-wide summaries and export documentation in PDF or Excel formats");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(170, 175, 195));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initFilterCard() {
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
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = new Color(200, 205, 220);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblDept = new JLabel("Department:");
        lblDept.setFont(labelFont);
        lblDept.setForeground(labelColor);
        filterCard.add(lblDept, gbc);
        gbc.gridx = 1;
        cmbDept.setPreferredSize(new Dimension(180, 28));
        filterCard.add(cmbDept, gbc);

        gbc.gridx = 2;
        JLabel lblYear = new JLabel("Year:");
        lblYear.setFont(labelFont);
        lblYear.setForeground(labelColor);
        filterCard.add(lblYear, gbc);
        gbc.gridx = 3;
        cmbYear.setPreferredSize(new Dimension(60, 28));
        filterCard.add(cmbYear, gbc);

        gbc.gridx = 4;
        JLabel lblSec = new JLabel("Section:");
        lblSec.setFont(labelFont);
        lblSec.setForeground(labelColor);
        filterCard.add(lblSec, gbc);
        gbc.gridx = 5;
        cmbSection.setPreferredSize(new Dimension(60, 28));
        filterCard.add(cmbSection, gbc);

        gbc.gridx = 6;
        JLabel lblType = new JLabel("Report Type:");
        lblType.setFont(labelFont);
        lblType.setForeground(labelColor);
        filterCard.add(lblType, gbc);
        gbc.gridx = 7;
        cmbReportType.setPreferredSize(new Dimension(120, 28));
        filterCard.add(cmbReportType, gbc);

        // Generate Button
        gbc.gridx = 8;
        gbc.weightx = 1.0;
        btnGenerate.setColors(new Color(74, 144, 226), new Color(53, 122, 204));
        btnGenerate.setPreferredSize(new Dimension(130, 28));
        filterCard.add(btnGenerate, gbc);

        add(filterCard, BorderLayout.NORTH);
    }

    private void initReportGrid() {
        JPanel gridPanel = new JPanel(new BorderLayout(0, 10));
        gridPanel.setOpaque(false);

        String[] columns = {"Register Number", "Student Name", "Total Classes", "Classes Attended", "Percentage", "Eligibility Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblReports = new JTable(tableModel);
        tblReports.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblReports.setRowHeight(25);

        // Add a renderer to color-code Shortage (Red) and Eligible (Green)
        tblReports.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String val = (String) value;
                if ("SHORTAGE".equals(val)) {
                    setForeground(new Color(231, 76, 60)); // Crimson Red
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else if ("ELIGIBLE".equals(val)) {
                    setForeground(new Color(46, 204, 113)); // Emerald Green
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    setForeground(table.getForeground());
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblReports);
        gridPanel.add(scrollPane, BorderLayout.CENTER);

        // Export panel
        JPanel exportPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        exportPanel.setOpaque(false);
        
        btnExportPDF.setColors(new Color(231, 76, 60), new Color(192, 57, 43));
        btnExportExcel.setColors(new Color(39, 174, 96), new Color(30, 140, 70));
        
        btnExportPDF.setPreferredSize(new Dimension(140, 32));
        btnExportExcel.setPreferredSize(new Dimension(140, 32));
        
        exportPanel.add(btnExportPDF);
        exportPanel.add(btnExportExcel);

        gridPanel.add(exportPanel, BorderLayout.SOUTH);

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

    private void updateSections() {
        String dept = (String) cmbDept.getSelectedItem();
        Integer year = (Integer) cmbYear.getSelectedItem();
        if (dept == null || year == null) return;

        try {
            List<String> sections = departmentDAO.fetchSections(dept, year);
            cmbSection.removeAllItems();
            for (String sec : sections) {
                cmbSection.addItem(sec);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupListeners() {
        cmbDept.addActionListener(e -> updateSections());
        cmbYear.addActionListener(e -> updateSections());

        btnGenerate.addActionListener(e -> generateReport());
        btnExportPDF.addActionListener(e -> exportPDF());
        btnExportExcel.addActionListener(e -> exportExcel());
    }

    private void generateReport() {
        String dept = (String) cmbDept.getSelectedItem();
        Integer year = (Integer) cmbYear.getSelectedItem();
        String sec = (String) cmbSection.getSelectedItem();

        if (dept == null || year == null || sec == null) {
            JOptionPane.showMessageDialog(this, "Filters incomplete!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            currentReportData = attendanceService.getClassAttendanceReports(dept, year, sec);
            tableModel.setRowCount(0);
            
            if (currentReportData.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No records found matching this class.", "No Data", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            for (Map<String, Object> map : currentReportData) {
                double pct = (double) map.get("percentage");
                boolean shortage = (boolean) map.get("shortage");
                tableModel.addRow(new Object[]{
                    map.get("register_no"),
                    map.get("student_name"),
                    map.get("total_classes"),
                    map.get("attended_classes"),
                    String.format("%.1f%%", pct),
                    shortage ? "SHORTAGE" : "ELIGIBLE"
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to compile report:\n" + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void exportPDF() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Please generate a report first!", "No Data to Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        String dept = (String) cmbDept.getSelectedItem();
        String year = String.valueOf(cmbYear.getSelectedItem());
        String sec = (String) cmbSection.getSelectedItem();
        String type = ((String) cmbReportType.getSelectedItem()).replace(" ", "_");
        
        chooser.setSelectedFile(new File(String.format("Attendance_%s_Yr%s_Sec%s_%s.pdf", dept.replace(" & ", "_").replace(" ", "_"), year, sec, type)));
        
        int choice = chooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            
            String title = "Automated Attendance Monitoring System";
            String subtitle = String.format("Class: %s - Year %s - Section %s | Report Type: %s", dept, year, sec, cmbReportType.getSelectedItem());
            String[] headers = {"Reg Number", "Student Name", "Total Hrs", "Present Hrs", "Attendance %", "Eligibility"};
            
            List<String[]> data = new ArrayList<>();
            for (Map<String, Object> map : currentReportData) {
                double pct = (double) map.get("percentage");
                boolean shortage = (boolean) map.get("shortage");
                data.add(new String[]{
                    (String) map.get("register_no"),
                    (String) map.get("student_name"),
                    String.valueOf(map.get("total_classes")),
                    String.valueOf(map.get("attended_classes")),
                    String.format("%.1f%%", pct),
                    shortage ? "SHORTAGE" : "ELIGIBLE"
                });
            }

            boolean success = ExportService.exportToPDF(file, title, subtitle, headers, data);
            if (success) {
                JOptionPane.showMessageDialog(this, "Report exported to PDF successfully!", "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export PDF report.", "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportExcel() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Please generate a report first!", "No Data to Export", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        String dept = (String) cmbDept.getSelectedItem();
        String year = String.valueOf(cmbYear.getSelectedItem());
        String sec = (String) cmbSection.getSelectedItem();
        String type = ((String) cmbReportType.getSelectedItem()).replace(" ", "_");
        
        chooser.setSelectedFile(new File(String.format("Attendance_%s_Yr%s_Sec%s_%s.xlsx", dept.replace(" & ", "_").replace(" ", "_"), year, sec, type)));
        
        int choice = chooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            
            String title = String.format("%s - Year %s - Sec %s Attendance Summary (%s)", dept, year, sec, cmbReportType.getSelectedItem());
            String[] headers = {"Reg Number", "Student Name", "Total Hours", "Attended Hours", "Attendance Percentage", "Status"};
            
            List<String[]> data = new ArrayList<>();
            for (Map<String, Object> map : currentReportData) {
                double pct = (double) map.get("percentage");
                boolean shortage = (boolean) map.get("shortage");
                data.add(new String[]{
                    (String) map.get("register_no"),
                    (String) map.get("student_name"),
                    String.valueOf(map.get("total_classes")),
                    String.valueOf(map.get("attended_classes")),
                    String.format("%.2f", pct),
                    shortage ? "SHORTAGE" : "ELIGIBLE"
                });
            }

            boolean success = ExportService.exportToExcel(file, "Attendance", title, headers, data);
            if (success) {
                JOptionPane.showMessageDialog(this, "Report exported to Excel successfully!", "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to export Excel report.", "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
