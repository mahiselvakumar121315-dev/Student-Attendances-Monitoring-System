package attendance.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class CardPanel extends JPanel {
    private final JLabel lblTitle = new JLabel();
    private final JLabel lblValue = new JLabel();
    private final JLabel lblSubText = new JLabel();
    private Color cardBg = new Color(255, 255, 255, 15); // Semi-transparent glass style
    private Color borderCol = new Color(255, 255, 255, 30);
    private int radius = 20;

    public CardPanel(String title, String value, String subText) {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Configure Labels
        lblTitle.setText(title.toUpperCase());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(new Color(200, 205, 220));

        lblValue.setText(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblValue.setForeground(Color.WHITE);

        lblSubText.setText(subText);
        lblSubText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubText.setForeground(new Color(150, 155, 175));

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 5, 0));
        centerPanel.setOpaque(false);
        centerPanel.add(lblValue);
        centerPanel.add(lblSubText);

        add(lblTitle, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    public CardPanel(String title, String value, String subText, Color customBg, Color textColor) {
        this(title, value, subText);
        this.cardBg = customBg;
        lblTitle.setForeground(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 180));
        lblValue.setForeground(textColor);
        lblSubText.setForeground(new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 140));
        this.borderCol = new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(), 30);
    }

    public void updateValue(String value) {
        lblValue.setText(value);
    }

    public void updateSubText(String subText) {
        lblSubText.setText(subText);
    }

    public void setCardBg(Color bg) {
        this.cardBg = bg;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw Card Background
        g2.setColor(cardBg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);

        // Draw Card Border
        g2.setColor(borderCol);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

        g2.dispose();
        super.paintComponent(g);
    }
}
