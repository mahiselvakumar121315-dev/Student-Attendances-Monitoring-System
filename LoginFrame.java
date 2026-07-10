package attendance.ui;

import attendance.dao.FacultyDAO;
import attendance.database.DBConnection;
import attendance.database.DatabaseInitializer;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {
    private static final String REMEMBER_FILE = "remember.properties";
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JCheckBox chkShowPassword = new JCheckBox("Show Password");
    private final JCheckBox chkRemember = new JCheckBox("Remember Login");
    private final RoundedButton btnLogin = new RoundedButton("Login");
    private final RoundedButton btnExit = new RoundedButton("Exit");
    private final FacultyDAO facultyDAO = new FacultyDAO();

    public LoginFrame() {
        super("Automated Attendance Monitoring System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        // Verify and Initialize Database
        verifyDatabaseConnection();

        initComponents();
        loadRememberedUser();
        setupListeners();
    }

    private void verifyDatabaseConnection() {
        boolean connected = false;
        while (!connected) {
            try (Connection conn = DBConnection.getConnection()) {
                // Connection works. Initialize schema.
                DatabaseInitializer.initializeDatabase();
                connected = true;
            } catch (SQLException e) {
                // Show connection configuration dialog
                int response = JOptionPane.showConfirmDialog(
                    null,
                    "Database connection failed!\nError: " + e.getMessage() + "\n\nWould you like to open the database setup wizard?",
                    "Database Connection Error",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.ERROR_MESSAGE
                );
                
                if (response == JOptionPane.YES_OPTION) {
                    DbConfigDialog dialog = new DbConfigDialog(null);
                    dialog.setVisible(true);
                    if (dialog.isConfigSaved()) {
                        DBConnection.loadConfig(); // Reload properties
                    } else {
                        System.exit(0);
                    }
                } else {
                    System.exit(0);
                }
            }
        }
    }

    private void initComponents() {
        GradientPanel bgPanel = new GradientPanel(new Color(24, 28, 43), new Color(44, 52, 79));
        bgPanel.setLayout(new GridBagLayout());
        bgPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Glassmorphism login card
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.setColor(new Color(255, 255, 255, 25));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title text in Card
        JLabel lblTitle = new JLabel("COLLEGE ATTENDANCE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel lblSubtitle = new JLabel("System Login");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(170, 175, 195));
        lblSubtitle.setHorizontalAlignment(JLabel.CENTER);

        // Fields config
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkShowPassword.setForeground(new Color(200, 205, 220));
        chkShowPassword.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkShowPassword.setOpaque(false);
        
        chkRemember.setForeground(new Color(200, 205, 220));
        chkRemember.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        chkRemember.setOpaque(false);

        // Add to card layout
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(lblTitle, gbc);

        gbc.gridy = 1;
        card.add(lblSubtitle, gbc);

        gbc.gridy = 2;
        gbc.gridwidth = 1;
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(200, 205, 220));
        card.add(lblUser, gbc);

        gbc.gridy = 3;
        gbc.gridwidth = 2;
        card.add(txtUsername, gbc);

        gbc.gridy = 4;
        gbc.gridwidth = 1;
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(200, 205, 220));
        card.add(lblPass, gbc);

        gbc.gridy = 5;
        gbc.gridwidth = 2;
        card.add(txtPassword, gbc);

        // Show password & Remember me checkboxes
        JPanel chkPanel = new JPanel(new java.awt.GridLayout(1, 2));
        chkPanel.setOpaque(false);
        chkPanel.add(chkShowPassword);
        chkPanel.add(chkRemember);
        
        gbc.gridy = 6;
        card.add(chkPanel, gbc);

        // Buttons
        btnLogin.setColors(new Color(74, 144, 226), new Color(53, 122, 204));
        btnExit.setColors(new Color(231, 76, 60), new Color(192, 57, 43));

        JPanel btnPanel = new JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnLogin);
        btnPanel.add(btnExit);

        gbc.gridy = 7;
        gbc.insets = new Insets(15, 8, 8, 8);
        card.add(btnPanel, gbc);

        // Add Card to bgPanel
        GridBagConstraints bgGbc = new GridBagConstraints();
        bgGbc.gridx = 0; bgGbc.gridy = 0;
        bgPanel.add(card, bgGbc);

        setContentPane(bgPanel);
    }

    private void setupListeners() {
        chkShowPassword.addActionListener(e -> {
            if (chkShowPassword.isSelected()) {
                txtPassword.setEchoChar((char) 0);
            } else {
                txtPassword.setEchoChar('•');
            }
        });

        btnLogin.addActionListener(e -> performLogin());

        // Support Enter key press to submit
        KeyAdapter enterSubmit = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        };
        txtUsername.addKeyListener(enterSubmit);
        txtPassword.addKeyListener(enterSubmit);

        btnExit.addActionListener(e -> System.exit(0));
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be empty!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String role = facultyDAO.validateUserRole(username, password);
            if (role != null) {
                // If remember me checked, save details
                saveRememberedUser(username, chkRemember.isSelected());

                // Login success! Open Main Dashboard
                JOptionPane.showMessageDialog(this, "Welcome, " + username + " (" + role + ")!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(username, role);
                    mainFrame.setVisible(true);
                    this.dispose();
                });
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error during login:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadRememberedUser() {
        File file = new File(REMEMBER_FILE);
        if (file.exists()) {
            try {
                Properties prop = new Properties();
                try (FileInputStream in = new FileInputStream(file)) {
                    prop.load(in);
                }
                String username = prop.getProperty("username", "");
                String remember = prop.getProperty("remember", "false");
                if ("true".equals(remember) && !username.isEmpty()) {
                    txtUsername.setText(username);
                    chkRemember.setSelected(true);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void saveRememberedUser(String username, boolean remember) {
        try {
            Properties prop = new Properties();
            if (remember) {
                prop.setProperty("username", username);
                prop.setProperty("remember", "true");
            } else {
                prop.setProperty("username", "");
                prop.setProperty("remember", "false");
            }
            try (FileOutputStream out = new FileOutputStream(REMEMBER_FILE)) {
                prop.store(out, "Remember login data");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        // Set Look and feel
        try {
            FlatDarkLaf.setup();
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf. Using default Swing style.");
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
