package attendance.ui;

import attendance.dao.FacultyDAO;
import attendance.database.DBConnection;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

public class SettingsPanel extends JPanel {
    private final FacultyDAO facultyDAO = new FacultyDAO();
    private final String currentUsername;
    private final JFrame parentFrame;

    // Change Password Elements
    private final JPasswordField txtOldPass = new JPasswordField(15);
    private final JPasswordField txtNewPass = new JPasswordField(15);
    private final JPasswordField txtConfirmPass = new JPasswordField(15);
    private final RoundedButton btnUpdatePassword = new RoundedButton("Update Password");

    // Theme Switcher Elements
    private final RoundedButton btnDarkTheme = new RoundedButton("Dark Premium Theme");
    private final RoundedButton btnLightTheme = new RoundedButton("Light Clean Theme");

    // Backup & Restore Elements
    private final RoundedButton btnBackup = new RoundedButton("Backup Database");
    private final RoundedButton btnRestore = new RoundedButton("Restore Database");

    public SettingsPanel(JFrame parentFrame, String currentUsername) {
        this.parentFrame = parentFrame;
        this.currentUsername = currentUsername;
        setLayout(new BorderLayout(0, 20));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        initHeader();
        initSettingsCards();
        setupListeners();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("System Settings");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Modify account passwords, switch look & feel theme preferences, and manage database recovery backups");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(170, 175, 195));

        headerPanel.add(lblTitle, BorderLayout.NORTH);
        headerPanel.add(lblSubtitle, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);
    }

    private void initSettingsCards() {
        JPanel mainSettingsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        mainSettingsPanel.setOpaque(false);

        // 1. Password Card
        JPanel cardPass = createCard("SECURITY & PASSWORD");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        Font f = new Font("Segoe UI", Font.BOLD, 12);
        Color c = new Color(200, 205, 220);

        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblOld = new JLabel("Current Password:");
        lblOld.setFont(f); lblOld.setForeground(c);
        cardPass.add(lblOld, gbc);
        gbc.gridy = 1;
        cardPass.add(txtOldPass, gbc);

        gbc.gridy = 2;
        JLabel lblNew = new JLabel("New Password:");
        lblNew.setFont(f); lblNew.setForeground(c);
        cardPass.add(lblNew, gbc);
        gbc.gridy = 3;
        cardPass.add(txtNewPass, gbc);

        gbc.gridy = 4;
        JLabel lblConf = new JLabel("Confirm New Password:");
        lblConf.setFont(f); lblConf.setForeground(c);
        cardPass.add(lblConf, gbc);
        gbc.gridy = 5;
        cardPass.add(txtConfirmPass, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(15, 5, 5, 5);
        btnUpdatePassword.setColors(new Color(142, 68, 173), new Color(110, 50, 140));
        cardPass.add(btnUpdatePassword, gbc);

        // 2. Theme Card
        JPanel cardTheme = createCard("INTERFACE THEME");
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 5, 10, 5);
        JLabel lblThemeDesc = new JLabel("<html>Choose your workspace presentation. Switching themes will refresh the application interface immediately.</html>");
        lblThemeDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblThemeDesc.setForeground(new Color(170, 175, 195));
        cardTheme.add(lblThemeDesc, gbc);

        gbc.gridy = 1;
        btnDarkTheme.setColors(new Color(44, 62, 80), new Color(33, 47, 61));
        cardTheme.add(btnDarkTheme, gbc);

        gbc.gridy = 2;
        btnLightTheme.setColors(new Color(189, 195, 199), new Color(127, 140, 141));
        btnLightTheme.setForeground(Color.BLACK);
        cardTheme.add(btnLightTheme, gbc);

        // 3. Backup Card
        JPanel cardBackup = createCard("DATABASE RECOVERY");
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 5, 10, 5);
        JLabel lblBackupDesc = new JLabel("<html>Export tables structure & student data records to a secure local .sql script or import previously exported logs to restore database.</html>");
        lblBackupDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblBackupDesc.setForeground(new Color(170, 175, 195));
        cardBackup.add(lblBackupDesc, gbc);

        gbc.gridy = 1;
        btnBackup.setColors(new Color(46, 204, 113), new Color(39, 174, 96));
        cardBackup.add(btnBackup, gbc);

        gbc.gridy = 2;
        btnRestore.setColors(new Color(230, 126, 34), new Color(211, 84, 0));
        cardBackup.add(btnRestore, gbc);

        mainSettingsPanel.add(cardPass);
        mainSettingsPanel.add(cardTheme);
        mainSettingsPanel.add(cardBackup);

        add(mainSettingsPanel, BorderLayout.CENTER);
    }

    private JPanel createCard(String title) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Card Title Header
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 5, 15, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(Color.WHITE);
        card.add(lbl, gbc);

        // Reset gbc spacing for general additions
        gbc.gridwidth = 1;
        
        return card;
    }

    private void setupListeners() {
        btnUpdatePassword.addActionListener(e -> updatePassword());
        
        btnDarkTheme.addActionListener(e -> changeLaf(true));
        btnLightTheme.addActionListener(e -> changeLaf(false));
        
        btnBackup.addActionListener(e -> performBackup());
        btnRestore.addActionListener(e -> performRestore());
    }

    private void updatePassword() {
        String oldPass = new String(txtOldPass.getPassword());
        String newPass = new String(txtNewPass.getPassword());
        String confPass = new String(txtConfirmPass.getPassword());

        if (oldPass.isEmpty() || newPass.isEmpty() || confPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All password fields are required!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!newPass.equals(confPass)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match!", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean success = facultyDAO.changePassword(currentUsername, oldPass, newPass);
            if (success) {
                JOptionPane.showMessageDialog(this, "Password updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                txtOldPass.setText("");
                txtNewPass.setText("");
                txtConfirmPass.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Current password incorrect!", "Update Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database update error:\n" + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void changeLaf(boolean dark) {
        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            SwingUtilities.updateComponentTreeUI(parentFrame);
            JOptionPane.showMessageDialog(this, "Theme style updated!", "Interface Updated", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void performBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("attendance_backup.sql"));
        int choice = chooser.showSaveDialog(this);
        
        if (choice == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                
                writer.write("-- College Attendance System SQL Dump\n");
                writer.write("-- Generated on: " + new java.util.Date() + "\n\n");
                writer.write("SET FOREIGN_KEY_CHECKS = 0;\n\n");

                try (Connection conn = DBConnection.getConnection()) {
                    List<String> tables = new ArrayList<>();
                    DatabaseMetaData meta = conn.getMetaData();
                    String rawUrl = DBConnection.getDbUrl();
                    String dbName = rawUrl.substring(rawUrl.lastIndexOf("/") + 1);
                    if (dbName.contains("?")) {
                        dbName = dbName.substring(0, dbName.indexOf("?"));
                    }
                    
                    try (ResultSet rs = meta.getTables(dbName, null, "%", new String[]{"TABLE"})) {
                        while (rs.next()) {
                            tables.add(rs.getString("TABLE_NAME"));
                        }
                    }

                    for (String tbl : tables) {
                        writer.write("-- Dumping Table Structure & Data for: " + tbl + "\n");
                        
                        // Show create table syntax
                        try (Statement stmt = conn.createStatement();
                             ResultSet rsCreate = stmt.executeQuery("SHOW CREATE TABLE " + tbl)) {
                            if (rsCreate.next()) {
                                String createSql = rsCreate.getString(2);
                                writer.write("DROP TABLE IF EXISTS " + tbl + ";\n");
                                writer.write(createSql + ";\n\n");
                            }
                        }

                        // Export Data Rows
                        try (Statement stmt = conn.createStatement();
                             ResultSet rsData = stmt.executeQuery("SELECT * FROM " + tbl)) {
                            ResultSetMetaData dataMeta = rsData.getMetaData();
                            int colCount = dataMeta.getColumnCount();

                            while (rsData.next()) {
                                StringBuilder sbInsert = new StringBuilder("INSERT INTO " + tbl + " VALUES (");
                                for (int i = 1; i <= colCount; i++) {
                                    Object val = rsData.getObject(i);
                                    if (val == null) {
                                        sbInsert.append("NULL");
                                    } else if (val instanceof Number || val instanceof Boolean) {
                                        sbInsert.append(val);
                                    } else {
                                        // String/Date formatting: escape quotes
                                        String str = val.toString().replace("'", "\\'");
                                        sbInsert.append("'").append(str).append("'");
                                    }
                                    if (i < colCount) sbInsert.append(", ");
                                }
                                sbInsert.append(");\n");
                                writer.write(sbInsert.toString());
                            }
                        }
                        writer.write("\n");
                    }
                }
                
                writer.write("SET FOREIGN_KEY_CHECKS = 1;\n");
                JOptionPane.showMessageDialog(this, "Database backup complete!\nSaved to: " + file.getName(), "Backup Success", JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to backup database:\n" + ex.getMessage(), "Backup Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void performRestore() {
        JFileChooser chooser = new JFileChooser();
        int choice = chooser.showOpenDialog(this);
        
        if (choice == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Restoring database will overwrite all current tables and student logs!\nAre you sure you want to proceed?", 
                "Confirm Restore", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file));
                     Connection conn = DBConnection.getConnection();
                     Statement stmt = conn.createStatement()) {
                    
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        // Skip comments and empty lines
                        if (line.trim().startsWith("--") || line.trim().startsWith("#") || line.trim().isEmpty()) {
                            continue;
                        }
                        sb.append(line);
                        
                        // Execute statement when delimiter semi-colon is reached
                        if (line.trim().endsWith(";")) {
                            stmt.execute(sb.toString());
                            sb.setLength(0); // Reset builder
                        }
                    }
                    
                    JOptionPane.showMessageDialog(this, "Database successfully restored from backup!", "Restore Success", JOptionPane.INFORMATION_MESSAGE);
                    
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Failed to restore database backup:\n" + ex.getMessage(), "Restore Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        }
    }
}
