package simulator.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class DescriptionCard extends JPanel {

    public DescriptionCard(String title, String description) {
        super(new BorderLayout(0, 6));
        setOpaque(false);
        setBorder(new EmptyBorder(8, 12, 8, 12));
    
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(new Color(30, 30, 30));
        titleLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(200, 200, 200)), 
            BorderFactory.createEmptyBorder(0, 0, 6, 0)                            
        ));

        JLabel descLabel = new JLabel("<html><body style='width: 240px'>" + description + "</body></html>");
        descLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descLabel.setForeground(new Color(90, 90, 90));
    
        add(titleLabel, BorderLayout.NORTH);
        add(descLabel, BorderLayout.CENTER);
    }
}