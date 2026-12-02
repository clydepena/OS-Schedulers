package simulator.scenes;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import simulator.Config;
import java.awt.event.*;

public class AboutScene extends Scene {
    
    private JButton backBtn;

    public AboutScene() {
        super("About");
    }
    
    @Override
    public JPanel createHeader() {
        backBtn = new JButton("Back");

        JPanel row = new JPanel(new BorderLayout());
        JLabel label = new JLabel(this.sceneName);
        label.setFont(label.getFont().deriveFont(20f));
        label.setBorder(new EmptyBorder(0, 8, 0, 0));

        row.add(label, BorderLayout.WEST);
        row.add(backBtn, BorderLayout.EAST);

        return row;
    }

    @Override
    public JComponent createContent() {

        JPanel projectContent = new JPanel();
        projectContent.setLayout(new BoxLayout(projectContent, BoxLayout.Y_AXIS));
        projectContent.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel titleLabel = new JLabel(Config.APP_TITLE);
        JLabel descLabel = new JLabel(Config.APP_DESCRIPTION);
        JLabel courseLabel = new JLabel("Course: " + Config.COURSE);

        titleLabel.setFont(titleLabel.getFont().deriveFont(18f));
        descLabel.setFont(descLabel.getFont().deriveFont(18f));
        courseLabel.setFont(courseLabel.getFont().deriveFont(18f));

        descLabel.setBorder(new EmptyBorder(6, 0, 6, 0));
        projectContent.add(titleLabel);
        projectContent.add(descLabel);
        projectContent.add(courseLabel);


        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel projectBox = new JPanel(new BorderLayout());
        projectBox.setBorder(BorderFactory.createTitledBorder("Project"));
        projectBox.add(projectContent, BorderLayout.CENTER);

        content.add(projectBox, BorderLayout.NORTH);

        return content;
    }

    @Override
    public void onAttach() {

    }

    @Override
    public void onDetach() {
        
    }

    @Override
    public void destroy() {
        removeAll();
        revalidate();
        repaint();
    }

    public void setBackBtnCallback(Runnable callback) {
        setOneListener(backBtn, callback);
    }

    private void setOneListener(JButton btn, Runnable callback) {
        ActionListener[] listeners = btn.getActionListeners();
        for (ActionListener listener : listeners) {
            btn.removeActionListener(listener);
        }
        btn.addActionListener(e -> {
            callback.run();
        });
    }
}