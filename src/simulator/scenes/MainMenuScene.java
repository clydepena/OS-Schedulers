package simulator.scenes;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import simulator.Config;
import simulator.ui.CardGrid;
import simulator.ui.DescriptionCard;

public class MainMenuScene extends Scene {

    private JButton aboutBtn;
    private JButton exitBtn;
    private JPanel diskPanel;
    private JPanel cpuPanel;

    public MainMenuScene() {
        super("Menu");
    }
    
    @Override
    public JPanel createHeader() {
        JLabel title = new JLabel(Config.APP_TITLE);
        JLabel subtitle = new JLabel(Config.COURSE);
        aboutBtn = new JButton("About");
        exitBtn = new JButton("Exit");
        
        title.setFont(title.getFont().deriveFont(20f));
        subtitle.setFont(subtitle.getFont().deriveFont(20f));
        subtitle.setBorder(new EmptyBorder(6, 0, 0, 0));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(new EmptyBorder(0, 16, 0, 16));

        JPanel leftTextPanel = new JPanel();
        leftTextPanel.setLayout(new BoxLayout(leftTextPanel, BoxLayout.Y_AXIS));

        leftTextPanel.add(title);
        leftTextPanel.add(subtitle);

        JPanel rightWrapper = new JPanel(new BorderLayout());
        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonGroup.add(aboutBtn);
        buttonGroup.add(exitBtn);

        rightWrapper.add(buttonGroup, BorderLayout.SOUTH);

        header.add(leftTextPanel, BorderLayout.WEST);
        header.add(rightWrapper, BorderLayout.EAST);
        return header;
    }

    @Override
    public JComponent createContent() {
        diskPanel  = new CardGrid(350, 12);
        cpuPanel   = new CardGrid(350, 12);

        JPanel content = new JPanel(new GridLayout(1, 2, 12, 0));

        cpuPanel.setBorder(BorderFactory.createTitledBorder("CPU Scheduling"));
        diskPanel.setBorder(BorderFactory.createTitledBorder("Disk Scheduling"));

        content.add(cpuPanel);
        content.add(diskPanel);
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
        
    }

    public void addDiskAlgoOption(String algorithmName, String algorithmDesc, Runnable callback) {
        JButton diskBtn = new JButton();
        diskBtn.setLayout(new BorderLayout());
        diskBtn.add(new DescriptionCard(algorithmName, algorithmDesc), BorderLayout.CENTER);
        diskBtn.addActionListener(e -> {
            callback.run();
        });
        diskPanel.add(diskBtn);
    }

    public void addCpuAlgoOption(String algorithmName, String algorithmDesc, Runnable callback) {
        JButton cpuBtn = new JButton();
        cpuBtn.setLayout(new BorderLayout());
        cpuBtn.add(new DescriptionCard(algorithmName, algorithmDesc), BorderLayout.CENTER);
        cpuBtn.addActionListener(e -> {
            callback.run();
        });
        cpuPanel.add(cpuBtn);
    }

    public void setExitBtnCallback(Runnable callback) {
        setOneListener(exitBtn, callback);
    }

    public void setAboutBtnCallback(Runnable callback) {
        setOneListener(aboutBtn, callback);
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