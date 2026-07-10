package attendance.ui;

import attendance.service.AttendanceService;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {
    private final String username;
    private final String role;

    // Services
    private final AttendanceService attendanceService = new AttendanceService();

    // Layout
    private CardLayout cardLayout = new CardLayout();
    private JPanel contentContainer = new JPanel(cardLayout);

    // Sidebar Panels / Buttons
    private GradientPanel sidebar;
    private RoundedButton btnDashboard = new RoundedButton("Dashboard");
    private RoundedButton btnStudents = new RoundedButton("Student Management");
    private RoundedButton btnAttendance = new RoundedButton("Attendance Roster");
    private RoundedButton btnAnalytics = new RoundedButton("Analytics Insights");
    private RoundedButton btnReports = new RoundedButton("Reports Generator");
    private RoundedButton btnDepartments = new RoundedButton("Department Settings");
    private RoundedButton btnFaculty = new RoundedButton("Faculty Directory");
    private RoundedButton btnSubjects = new RoundedButton("Subject Catalog");
    private RoundedButton btnSettings = new RoundedButton("System Settings");
    private RoundedButton btnLogout = new RoundedButton("Logout");

    // Views
    private DashboardPanel dashboardPanel;
    private StudentPanel studentPanel;
    private AttendancePanel attendancePanel;
    private AnalyticsPanel analyticsPanel;
    private ReportsPanel reportsPanel;
    private DepartmentPanel departmentPanel;
    private FacultyPanel facultyPanel;
    private SubjectPanel subjectPanel;
    private SettingsPanel settingsPanel;

    public MainFrame(String username, String role) {
        super("College Attendance Monitoring & Analytics System - Dashboard");
        this.username = username;
        this.role = role;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        initComponents();
        setupListeners();
        
        // Add window close listener to prompt exit confirmation
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });
    }

    private void initComponents() {
        // Base Panel (Root layout: Sidebar on WEST, content container on CENTER)
        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(new Color(15, 18, 28)); // Deep dark grey

        // 1. Sidebar Panel
        sidebar = new GradientPanel(new Color(24, 28, 43), new Color(15, 18, 28));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(255, 255, 255, 15)));

        // Sidebar Header
        JPanel sidebarHeader = new JPanel(new GridLayout(2, 1));
        sidebarHeader.setOpaque(false);
        sidebarHeader.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        JLabel lblTitle = new JLabel("ATTENDANCE PRO");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblRole = new JLabel(username.toUpperCase() + " (" + role + ")");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblRole.setForeground(new Color(170, 175, 195));

        sidebarHeader.add(lblTitle);
        sidebarHeader.add(lblRole);
        sidebar.add(sidebarHeader, BorderLayout.NORTH);

        // Sidebar Buttons Navigation Pane
        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Dimension utilities
        Dimension btnDim = new Dimension(210, 38);
        
        // Styling Sidebar Nav Buttons (Using matching indigo/dark theme)
        Color sidebarBtnCol = new Color(255, 255, 255, 12);
        Color sidebarBtnHover = new Color(255, 255, 255, 25);
        int radius = 12;

        RoundedButton[] navButtons = {
            btnDashboard, btnStudents, btnAttendance, btnAnalytics, btnReports,
            btnDepartments, btnFaculty, btnSubjects, btnSettings
        };
        for (RoundedButton btn : navButtons) {
            btn.setColors(sidebarBtnCol, sidebarBtnHover, radius);
            btn.setMaximumSize(btnDim);
            btn.setPreferredSize(btnDim);
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
            btn.setForeground(new Color(220, 225, 240));
            navPanel.add(btn);
            navPanel.add(javax.swing.Box.createRigidArea(new Dimension(0, 10))); // Spacing
        }

        sidebar.add(navPanel, BorderLayout.CENTER);

        // Sidebar Logout Button at SOUTH
        JPanel logoutPanel = new JPanel(new BorderLayout());
        logoutPanel.setOpaque(false);
        logoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 20, 15));
        
        btnLogout.setColors(new Color(231, 76, 60, 150), new Color(192, 57, 43));
        btnLogout.setMaximumSize(btnDim);
        btnLogout.setPreferredSize(btnDim);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogout.setForeground(Color.WHITE);
        logoutPanel.add(btnLogout, BorderLayout.CENTER);
        
        sidebar.add(logoutPanel, BorderLayout.SOUTH);

        rootPanel.add(sidebar, BorderLayout.WEST);

        // 2. Content Container (CardLayout right pane)
        contentContainer.setOpaque(false);
        
        dashboardPanel = new DashboardPanel(attendanceService);
        studentPanel = new StudentPanel();
        attendancePanel = new AttendancePanel(username);
        analyticsPanel = new AnalyticsPanel(attendanceService);
        reportsPanel = new ReportsPanel(attendanceService);
        departmentPanel = new DepartmentPanel();
        facultyPanel = new FacultyPanel();
        subjectPanel = new SubjectPanel();
        settingsPanel = new SettingsPanel(this, username);

        contentContainer.add(dashboardPanel, "dashboard");
        contentContainer.add(studentPanel, "students");
        contentContainer.add(attendancePanel, "attendance");
        contentContainer.add(analyticsPanel, "analytics");
        contentContainer.add(reportsPanel, "reports");
        contentContainer.add(departmentPanel, "departments");
        contentContainer.add(facultyPanel, "faculty");
        contentContainer.add(subjectPanel, "subjects");
        contentContainer.add(settingsPanel, "settings");

        rootPanel.add(contentContainer, BorderLayout.CENTER);

        setContentPane(rootPanel);
    }

    private void setupListeners() {
        btnDashboard.addActionListener(e -> {
            dashboardPanel.refresh();
            cardLayout.show(contentContainer, "dashboard");
        });
        btnStudents.addActionListener(e -> {
            studentPanel.refresh();
            cardLayout.show(contentContainer, "students");
        });
        btnAttendance.addActionListener(e -> cardLayout.show(contentContainer, "attendance"));
        btnAnalytics.addActionListener(e -> {
            analyticsPanel.refresh();
            cardLayout.show(contentContainer, "analytics");
        });
        btnReports.addActionListener(e -> cardLayout.show(contentContainer, "reports"));
        btnDepartments.addActionListener(e -> cardLayout.show(contentContainer, "departments"));
        btnFaculty.addActionListener(e -> {
            facultyPanel.refresh();
            cardLayout.show(contentContainer, "faculty");
        });
        btnSubjects.addActionListener(e -> {
            subjectPanel.refresh();
            cardLayout.show(contentContainer, "subjects");
        });
        btnSettings.addActionListener(e -> cardLayout.show(contentContainer, "settings"));

        btnLogout.addActionListener(e -> logout());
    }

    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
                this.dispose();
            });
        }
    }

    private void confirmExit() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit the application?", "Confirm Exit", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
