import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class SplashScreen extends JWindow {
    public SplashScreen() {
        setSize(500, 300);
        setLocationRelativeTo(null);
        
        BufferedImage image = new BufferedImage(500, 300, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();
        
        // Gradient background
        GradientPaint gradient = new GradientPaint(0, 0, new Color(41, 128, 185), 
                500, 300, new Color(52, 152, 219));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, 500, 300);
        
        // Title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 48));
        FontMetrics fm = g2d.getFontMetrics();
        String title = "Todo Pro";
        int x = (500 - fm.stringWidth(title)) / 2;
        g2d.drawString(title, x, 120);
        
        // Subtitle
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g2d.setColor(new Color(220, 220, 220));
        String subtitle = "Professional Task Management";
        fm = g2d.getFontMetrics();
        x = (500 - fm.stringWidth(subtitle)) / 2;
        g2d.drawString(subtitle, x, 160);
        
        // Loading indicator
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        String loading = "Loading...";
        fm = g2d.getFontMetrics();
        x = (500 - fm.stringWidth(loading)) / 2;
        g2d.drawString(loading, x, 240);
        
        // Checkmark icon
        g2d.setColor(new Color(46, 204, 113));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawOval(30, 100, 50, 50);
        g2d.drawLine(45, 130, 55, 140);
        g2d.drawLine(55, 140, 70, 115);
        
        g2d.dispose();
        
        setContentPane(new JLabel(new ImageIcon(image)));
        setVisible(true);
    }
    
    public void close() {
        dispose();
    }
}
