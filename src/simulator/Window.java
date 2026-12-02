package simulator;

import javax.swing.*;

import simulator.scenes.Scene;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Window extends JFrame {

    private Scene activeScene = null;

    public Window(String title) {
        super(title);
        init();
    }

    public Scene setScene(Scene activeScene) {
        Scene oldScene = this.activeScene;
        if (oldScene != null) {
            oldScene.onDetach();
            oldScene.setWindow(null);
        }
        this.activeScene = activeScene;
        if (activeScene != null) {
            activeScene.setWindow(this);
            activeScene.onAttach();
            setContentPane(activeScene); 
        } else {
            setContentPane(new JPanel());
        }
        revalidate();           
        repaint();
        return oldScene;
    }

    private void init() {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
            .getDefaultScreenDevice()
            .getDefaultConfiguration()
            .getBounds();

        int width = (int) Math.max(Config.MIN_WINDOW_WIDTH, screen.width * Config.INITIAL_WINDOW_SCALE);
        int height = (int) Math.max(Config.MIN_WINDOW_HEIGHT, screen.height * Config.INITIAL_WINDOW_SCALE);
        
        setSize(width, height);
        setMinimumSize(new Dimension(Config.MIN_WINDOW_WIDTH, Config.MIN_WINDOW_HEIGHT));
        setMaximumSize(new Dimension(screen.width, screen.height));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    public void setCloseCallback(Runnable callback) {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override 
            public void windowClosing(WindowEvent e) {
                callback.run();
            }
        });
    }

    public void forceClose() {
        this.dispose();
    }
}