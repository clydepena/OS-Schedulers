package simulator.engine;

import java.util.*;
import java.util.concurrent.*;

import simulator.Logger;
import simulator.Logger.LogEntry;
import simulator.Logger.LogLevel;

public abstract class SimulationEngine {

    public static class SimulationLogger {

        private SimulationEngine engine;

        public SimulationLogger(SimulationEngine engine) {
            this.engine = engine;
        }

        public void logInfo(String message) {
            engine.log(new LogEntry(LogLevel.INFO, message));
        }

        public void logError(String message) {
            engine.log(new LogEntry(LogLevel.ERROR, message));
        }
    }

    public static final Queue<SimulationEngine> activeEngines = new ConcurrentLinkedQueue<>();
    protected Queue<Runnable> commandQueue = new ConcurrentLinkedQueue<>();
    private final Object restartLock = new Object();

    private int intervalMillis = 1000;
    private volatile boolean paused = false;
    private volatile boolean running = false;
    private volatile boolean runInstant = false;
    private volatile boolean ending = false;
    private boolean restartPending = false;
    private int runGeneration = 0;
    protected boolean locked = false;
    private long last = 0;
    private double accumilatorMillis = 0;
    private SimulationEngineListener listener;
    protected SimulationLogger logger;

    public SimulationEngine() {
        this.logger = new SimulationLogger(this);
    }

    public SimulationEngine(SimulationEngineListener listener) {
        this.listener = listener;
        this.logger = new SimulationLogger(this);
    }

    public void runInstant() {
        runCommand(() -> {
            runInstant = true;
            start();
        });
    }
    
    public void start() {
        if (locked) return;
        if (running || ending) return;
        ExecutorService runExecutor = Executors.newSingleThreadExecutor();
        runExecutor.submit(() -> {
            if (running || ending) {
                runExecutor.shutdown();
                return;
            }
            running = true;
            paused = false;
            activeEngines.add(this);

            try {
                onStart();
                if (listener != null) {
                    listener.onStart();
                }

                accumilatorMillis = 0;
                last = System.nanoTime();
                while (running) {
                    while (!commandQueue.isEmpty()) commandQueue.poll().run();

                    if (runInstant || (accumilatorMillis >= intervalMillis)) {
                        accumilatorMillis = 0;
                        if ((runInstant || !paused) && running) {
                            onUpdate();
                            if (listener != null) {
                                listener.onUpdate();
                            }
                        }
                    }

                    if (!runInstant && !paused) {
                        long now = System.nanoTime();
                        double deltaMillis = (now - last) / 1000000.0;
                        accumilatorMillis += deltaMillis;
                        last = now;
                    }
                }
            } catch (Throwable t) {
                notifyError(t);
            }

            ending = true;
            running = false;
            paused = false;
            commandQueue.clear();
            activeEngines.remove(this);
            try {
                onStop();
                if (listener != null) {
                    listener.onStop();
                }
            } catch (Throwable t) {
                t.printStackTrace();
            } finally {
                boolean restartNow;
                synchronized (restartLock) {
                    restartNow = restartPending;
                    restartPending = false;
                    ending = false;
                }
                runInstant = false;
                runExecutor.shutdown();
                if (restartNow) {
                    start();
                }
            }
        });
    }

    private void notifyError(Throwable error) {
        try {
            if (listener != null) {
                listener.onError(error);
            }
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    public void restart() {
        if (locked) return;
        synchronized (restartLock) {
            if (!running && !ending) {
                start();
                return;
            }
            restartPending = true;
        }
        commandQueue.add(() -> {
            if (!running) return;
            synchronized (restartLock) {
                if (!restartPending) return;
                restartPending = false;
            }
            runGeneration++;
            paused = false;
            runInstant = false;
            onStart();
            if (listener != null) {
                listener.onStart();
            }
            accumilatorMillis = 0;
            last = System.nanoTime();
        });
    }

    public void pause() {
        if (locked) return;
        if (!running) return;
        commandQueue.add(() -> {
            if (paused) return;
            paused = true;
            onPause();
            if (listener != null) {
                listener.onPause();
            }
        });
    }

    public void resume() {
        if (locked) return;
        if (!running) return;
        commandQueue.add(() -> {
            if (!paused) return;
            paused = false;
            last = System.nanoTime();
            onResume();
            if (listener != null) {
                listener.onResume();
            }
        });
    }

    public void stop() {
        if (locked) return;
        synchronized (restartLock) {
            restartPending = false;
        }
        if (!running) return;
        commandQueue.add(this::endRun);
    }

    protected void finish() {
        int generation = runGeneration;
        commandQueue.add(() -> {
            if (generation == runGeneration) {
                endRun();
            }
        });
    }

    private void endRun() {
        if (!running) return;
        ending = true;
        running = false;
        paused = false;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setUpdateInterval(int milliSeconds) {
        runCommand(() -> {
            intervalMillis = milliSeconds;
        });
    }

    public void setListener(SimulationEngineListener listener) {
        runCommand(() -> {
            this.listener = listener;
        });
    }

    protected void runCommand(Runnable command) {
        if (running) {
            commandQueue.add(command);
        } else {
            command.run();
        }
    }

    protected void log(Logger.LogEntry log) {
        if (listener != null) {
            listener.onLog(log);
        }
    }

    protected abstract void onUpdate();
    protected abstract void onStart();
    protected abstract void onStop();
    protected abstract void onPause();
    protected abstract void onResume();
}
