package simulator;

import simulator.scenes.*;
import simulator.ui.*;
import java.awt.BorderLayout;
import java.io.*;
import java.util.*;

import javax.swing.*;

import java.awt.Font;
import simulator.cpuscheduler.*;
import simulator.diskscheduler.*;
import simulator.controllers.*;
import static simulator.Config.*;

public class SimulatorApp {

    private boolean appStarted = false;
    private final Window window;
    private final Stack<Scene> sceneHistory = new Stack<>();
    private final String windowTitle    = APP_TITLE;
    private final DiskSimulationEngine diskScheduler = new DiskSimulationEngine();
    private final CpuSimulationEngine cpuScheduler = new CpuSimulationEngine();
    private final List<DiskSchedulerAlgorithm> diskAlgorithms = new ArrayList<>();
    private final List<CpuSchedulerAlgorithm> cpuAlgorithms = new ArrayList<>();
    private final AboutScene aboutScene = new AboutScene();
    private final MainMenuScene menuScene = new MainMenuScene();
    private final SimulatorScene simulatorScene = new SimulatorScene();
    private CpuSceneController cpuController;
    private DiskSceneController diskController;
    private EngineSceneController activeController;

    private static SimulatorApp instance;

    private SimulatorApp() {
        window = new Window(windowTitle);
        init();
    }

    public static SimulatorApp getInstance() {
        if (instance == null) {
            return new SimulatorApp();
        }
        return instance;
    }

    private void init() {
        window.setCloseCallback(() -> destroy());

        aboutScene.setBackBtnCallback(() -> previousScene());

        menuScene.setExitBtnCallback(() -> destroy());
        menuScene.setAboutBtnCallback(() -> setScene(aboutScene));

        simulatorScene.setBackBtnCallback(() -> previousScene());
        simulatorScene.setAlgorithmChangeCallback(this::openAlgorithm);
    }

    public void start() {

        for (CpuSchedulerAlgorithm algo : cpuAlgorithms) {

            menuScene.addCpuAlgoOption(
                Helpers.getStringOrError(algo::getAlgorithmName),
                Helpers.getStringOrError(algo::getAlgorithmDescription),
                () -> {
                    try {
                        openCpuAlgorithm(algo);
                        setScene(simulatorScene);
                    } catch (Exception e) {
                        System.err.print(e);
                        notifyErrorDialog(e);
                    }
                }
            );
        }

        for (DiskSchedulerAlgorithm algo : diskAlgorithms) {
            menuScene.addDiskAlgoOption(
                Helpers.getStringOrError(algo::getAlgorithmName),
                Helpers.getStringOrError(algo::getAlgorithmDescription),
                () -> {
                    try {
                        openDiskAlgorithm(algo);
                        setScene(simulatorScene);
                    } catch (Exception e) {
                        System.err.print(e);
                        notifyErrorDialog(e);
                    }
                }
            );
        }

        List<String> cpuNames = new ArrayList<>();
        for (CpuSchedulerAlgorithm algo : cpuAlgorithms) {
            cpuNames.add(Helpers.getStringOrError(algo::getAlgorithmName));
        }
        List<String> diskNames = new ArrayList<>();
        for (DiskSchedulerAlgorithm algo : diskAlgorithms) {
            diskNames.add(Helpers.getStringOrError(algo::getAlgorithmName));
        }
        simulatorScene.setAlgorithmOptions(cpuNames, diskNames);

        setScene(menuScene);
        window.setVisible(true);
        appStarted = true;
    }

    private void openAlgorithm(String algorithmName) {
        try {
            for (CpuSchedulerAlgorithm algo : cpuAlgorithms) {
                if (Helpers.getStringOrError(algo::getAlgorithmName).equals(algorithmName)) {
                    openCpuAlgorithm(algo);
                    return;
                }
            }
            for (DiskSchedulerAlgorithm algo : diskAlgorithms) {
                if (Helpers.getStringOrError(algo::getAlgorithmName).equals(algorithmName)) {
                    openDiskAlgorithm(algo);
                    return;
                }
            }
        } catch (Exception e) {
            notifyErrorDialog(e);
        }
    }

    private void openCpuAlgorithm(CpuSchedulerAlgorithm algorithm) {
        if (cpuController == null) {
            detachActiveController();
            cpuScheduler.setAlgorithm(algorithm);
            cpuController = new CpuSceneController(this, simulatorScene, cpuScheduler);
        } else if (activeController != cpuController) {
            detachActiveController();
            cpuController.attach();
        }
        activeController = cpuController;
        cpuController.switchAlgorithm(algorithm);
    }

    private void openDiskAlgorithm(DiskSchedulerAlgorithm algorithm) {
        if (diskController == null) {
            detachActiveController();
            diskScheduler.setAlgorithm(algorithm);
            diskController = new DiskSceneController(this, simulatorScene, diskScheduler);
        } else if (activeController != diskController) {
            detachActiveController();
            diskController.attach();
        }
        activeController = diskController;
        diskController.switchAlgorithm(algorithm);
    }

    private void detachActiveController() {
        if (activeController != null) activeController.detach();
    }

    public void closeSimulator() {
        if (cpuController != null) cpuController.leave();
        if (diskController != null) diskController.leave();
        cpuController = null;
        diskController = null;
        activeController = null;
        Logger.clearLogs();
        previousScene();
    }

    public void destroy() {
        window.forceClose();
        System.exit(0);
    }

    public Window getWindow() {
        return this.window;
    }

    public void addDiskScheduleAlgorithm(DiskSchedulerAlgorithm algorithm) {
        for (DiskSchedulerAlgorithm diskAlgo : diskAlgorithms) {
            if (diskAlgo == algorithm) {
                return;
            }
        }
        diskAlgorithms.add(algorithm);
    }

    public void addCpuSchedulerAlgorithm(CpuSchedulerAlgorithm algorithm) {
        for (CpuSchedulerAlgorithm cpuAlgo : cpuAlgorithms) {
            if (cpuAlgo == algorithm) {
                return;
            }
        }
        cpuAlgorithms.add(algorithm);
    }

    public void setScene(Scene scene) {
        if (!sceneHistory.isEmpty() && sceneHistory.peek() == scene) return;
        window.setScene(scene);
        sceneHistory.push(scene);
    }

    public void previousScene() {
        if (sceneHistory.size() <= 1) return;
        sceneHistory.pop();
        window.setScene(sceneHistory.peek());
    }

    public void notifyDialog(String title, String body, Runnable closeCallback) {
        if (!appStarted) return;
        NotificationDialog dialog = new NotificationDialog(window, title);
        dialog.setBody(body);
        if (closeCallback != null) {
            dialog.setCloseCallback(closeCallback);
        }
        dialog.showDialog();
    }

    public void notifyDialog(String title, JComponent body, Runnable closeCallback) {
        if (!appStarted) return;
        NotificationDialog dialog = new NotificationDialog(window, title);
        dialog.setBody(body);
        if (closeCallback != null) {
            dialog.setCloseCallback(closeCallback);
        }
        dialog.showDialog();
    }

    public void notifyErrorDialog(Throwable error) {
        StringWriter trace = new StringWriter();
        error.printStackTrace(new PrintWriter(trace));
        String message = error.getMessage();
        String traceText = trace.toString();
        String clazz = error.getStackTrace()[0].getClassName();

        SwingUtilities.invokeLater(() -> {
            JPanel body = new JPanel(new BorderLayout(0, 8));
            JTextArea jTextArea = new JTextArea("Location: \"" + clazz + "\"\nMessage: \"" + message + "\"");
            jTextArea.setFont(jTextArea.getFont().deriveFont(Font.BOLD));
            jTextArea.setEditable(false);
            body.add(jTextArea, BorderLayout.NORTH);
            body.add(new ExpandableText(traceText), BorderLayout.CENTER);
            notifyDialog("[ERROR] " + message, body, null);
        });
    }
}