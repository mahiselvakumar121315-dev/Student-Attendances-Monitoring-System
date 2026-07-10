package attendance.ui;

import attendance.database.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class DbConfigDialog extends JDialog {
    private JTextField txtHost = new JTextField(15);
    private JTextField txtPort = new JTextField(15);
    private JTextField txtName = new JTextField(15);
    private JTextField txtUser = new JTextField(15);
    private JPasswordField txtPass = new JPasswordField(15);
    
    private RoundedButton btnTest = new RoundedButton("Test Connection");
    private RoundedButton btnSave = new RoundedButton("Save & Restart");
    private RoundedButton btnExit = new RoundedButton("Exit");
    
    private boolean configSaved = false;

    public DbConfigDialog(JFrame parent) {
        super(parent, "Database Configuration Setup", true);
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        initComponents();
        loadCurrentConfig();
        setupListeners();
    }

    private void initComponents() {
        // Gradient panel background
        GradientPanel bgPanel = new GradientPanel(new Color(24, 28, 43), new Color(44, 52, 79));
        bgPanel.setLayout(new BorderLayout());
        bgPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JLabel lblHeader = new JLabel("MySQL Connection Configuration");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(Color.WHITE);
        lblHeader.setHorizontalAlignment(JLabel.CENTER);
        bgPanel.add(lblHeader, BorderLayout.NORTH);
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        Font labelFont = new Font("Segoe UI", Font.BOLD, 12);
        Color labelColor = new Color(200, 205, 220);
        
        // Host
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblHost = new JLabel("Database Host:");
        lblHost.setFont(labelFont);
        lblHost.setForeground(labelColor);
        formPanel.add(lblHost, gbc);
        gbc.gridx = 1;
        formPanel.add(txtHost, gbc);
        
        // Port
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblPort = new JLabel("Port:");
        lblPort.setFont(labelFont);
        lblPort.setForeground(labelColor);
        formPanel.add(lblPort, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPort, gbc);
        
        // Database Name
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblName = new JLabel("Database Name:");
        lblName.setFont(labelFont);
        lblName.setForeground(labelColor);
        formPanel.add(lblName, gbc);
        gbc.gridx = 1;
        formPanel.add(txtName, gbc);
        
        // Username
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(labelFont);
        lblUser.setForeground(labelColor);
        formPanel.add(lblUser, gbc);
        gbc.gridx = 1;
        formPanel.add(txtUser, gbc);
        
        // Password
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(labelFont);
        lblPass.setForeground(labelColor);
        formPanel.add(lblPass, gbc);
        gbc.gridx = 1;
        formPanel.add(txtPass, gbc);
        
        bgPanel.add(formPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel btnPanel = new JPanel(new GridBagLayout());
        btnPanel.setOpaque(false);
        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.insets = new Insets(5, 5, 5, 5);
        gbcBtn.weightx = 1.0;
        gbcBtn.fill = GridBagConstraints.HORIZONTAL;
        
        btnTest.setColors(new Color(60, 63, 65), new Color(80, 83, 85));
        btnSave.setColors(new Color(46, 204, 113), new Color(39, 174, 96));
        btnExit.setColors(new Color(231, 76, 60), new Color(192, 57, 43));
        
        gbcBtn.gridx = 0; gbcBtn.gridy = 0;
        btnPanel.add(btnTest, gbcBtn);
        gbcBtn.gridx = 1;
        btnPanel.add(btnSave, gbcBtn);
        gbcBtn.gridx = 2;
        btnPanel.add(btnExit, gbcBtn);
        
        bgPanel.add(btnPanel, BorderLayout.SOUTH);
        
        setContentPane(bgPanel);
    }

    private void loadCurrentConfig() {
        String url = DBConnection.getDbUrl();
        // Parse url: jdbc:mysql://host:port/dbname
        try {
            String cleanUrl = url.substring("jdbc:mysql://".length());
            String hostPort = cleanUrl.substring(0, cleanUrl.indexOf("/"));
            String dbName = cleanUrl.substring(cleanUrl.indexOf("/") + 1);
            if (dbName.contains("?")) {
                dbName = dbName.substring(0, dbName.indexOf("?"));
            }
            
            String host = hostPort;
            String port = "3306";
            if (hostPort.contains(":")) {
                host = hostPort.substring(0, hostPort.indexOf(":"));
                port = hostPort.substring(hostPort.indexOf(":") + 1);
            }
            
            txtHost.setText(host);
            txtPort.setText(port);
            txtName.setText(dbName);
        } catch (Exception e) {
            txtHost.setText("localhost");
            txtPort.setText("3306");
            txtName.setText("attendance_system");
        }
        
        txtUser.setText(DBConnection.getDbUsername());
        txtPass.setText(DBConnection.getDbPassword());
    }

    private void setupListeners() {
        btnTest.addActionListener(e -> {
            String url = String.format("jdbc:mysql://%s:%s/", txtHost.getText().trim(), txtPort.getText().trim());
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            
            try {
                // Test connection to the server directly
                try (Connection conn = DBConnection.getDirectConnection(url, user, pass)) {
                    JOptionPane.showMessageDialog(this, "Success! MySQL server is reachable.", "Connection Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to connect: " + ex.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnSave.addActionListener(e -> {
            String url = String.format("jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", 
                    txtHost.getText().trim(), txtPort.getText().trim(), txtName.getText().trim());
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            
            // Confirm saving
            int choice = JOptionPane.showConfirmDialog(this, "Save changes and write configurations?", "Confirm Save", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                boolean saved = DBConnection.saveConfig(url, user, pass);
                if (saved) {
                    configSaved = true;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save configuration file.", "Save Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnExit.addActionListener(e -> {
            System.exit(0);
        });
    }

    public boolean isConfigSaved() {
        return configSaved;
    }
}
