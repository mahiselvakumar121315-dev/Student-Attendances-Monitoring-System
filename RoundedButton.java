package attendance.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class RoundedButton extends JButton {
    private Color baseColor = new Color(74, 144, 226); // Default soft blue
    private Color hoverColor = new Color(53, 122, 204);
    private Color clickColor = new Color(38, 97, 168);
    private Color textColor = Color.WHITE;
    private int cornerRadius = 15;
    private boolean isHovered = false;
    private boolean isClicked = false;

    public RoundedButton(String text) {
        super(text);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(textColor);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isClicked = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isClicked = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isClicked = false;
                repaint();
            }
        });
    }

    public RoundedButton(String text, Color baseColor, Color hoverColor, int radius) {
        this(text);
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.cornerRadius = radius;
        // Automatically compute clickColor as slightly darker
        this.clickColor = baseColor.darker();
    }

    public void setColors(Color baseColor, Color hoverColor) {
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.clickColor = baseColor.darker();
        repaint();
    }

    public void setColors(Color baseColor, Color hoverColor, int radius) {
        this.baseColor = baseColor;
        this.hoverColor = hoverColor;
        this.clickColor = baseColor.darker();
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Determine current background color based on state
        Color currentBg;
        if (isClicked) {
            currentBg = clickColor;
        } else if (isHovered) {
            currentBg = hoverColor;
        } else {
            currentBg = baseColor;
        }

        // Draw background
        g2.setColor(currentBg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

        g2.dispose();
        super.paintComponent(g);
    }
}
