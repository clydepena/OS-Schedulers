package simulator.scenes;

import java.awt.BorderLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;


public abstract class Scene extends JPanel {
    protected Window window = null;
    protected String sceneName;

    public Scene(String sceneName) {
        this.sceneName = sceneName;
        init();
    }

    public void setWindow(Window parentWindow) {
        window = parentWindow;
    }

    public Window getWindow() {
        return window;
    }

    public String getSceneName() {
        return sceneName;
    }

    protected void init() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel line = new JPanel(new BorderLayout());
        line.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        line.add(new JSeparator(SwingConstants.HORIZONTAL), BorderLayout.CENTER);

        JPanel header = new JPanel(new BorderLayout(0, 8));

        header.add(createHeader(), BorderLayout.NORTH);
        header.add(line, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);
        add(createContent(), BorderLayout.CENTER);
    }

    public abstract JPanel createHeader();
    public abstract JComponent createContent();
    public abstract void onAttach();
    public abstract void onDetach();
    public abstract void destroy();
}