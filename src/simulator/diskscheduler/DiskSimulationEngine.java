package simulator.diskscheduler;

import java.util.ArrayList;
import java.util.List;

import simulator.engine.SimulationEngine;

public class DiskSimulationEngine extends SimulationEngine {

    private DiskSchedulerAlgorithm algorithm;
    private DiskState currdiskState;
    private DiskState activeInput;
    private volatile int stepCounter = 0;
    private volatile int requestCount = 0;
    private final List<int[]> movementSequence = new ArrayList<>();
    private final List<Integer> headSequence = new ArrayList<>();
    private final List<int[]> routeSequence = new ArrayList<>();
    private final List<boolean[]> jumpSequence = new ArrayList<>();

    public DiskSimulationEngine() {
        locked = true;
    }

    public DiskSimulationEngine(DiskSchedulerAlgorithm algorithm) {
        locked = true;
        this.algorithm = algorithm;
    }

    public DiskSimulationEngine(DiskSchedulerAlgorithm algorithm, DiskState input) {
        locked = false;
        this.algorithm = algorithm;
        this.currdiskState = input;
    }

    @Override
    protected void onUpdate() {
        HeadDirection direction = activeInput.headDirection;
        int fromHead = activeInput.lastHead;
        int requestsBefore = activeInput.requestQueue.size();
        DiskState nextState = algorithm.stepAlgorithm(activeInput, logger);
        if (nextState == null || nextState.requestQueue == null || nextState.requestQueue.size() != requestsBefore - 1) {
            activeInput = null;
            throw new IllegalStateException(algorithm.getAlgorithmName() + " must serve exactly one request per step");
        }
        this.activeInput = nextState;
        int[] route = buildRoute(fromHead, nextState.waypoints, nextState.lastHead);
        boolean[] jumpFlags = findJumps(route, direction, nextState.headDirection);
        recordStep(route, jumpFlags);
        if (activeInput.requestQueue.isEmpty()) {
            finish();
        }
    }

    @Override
    protected void onStart() {
        if (currdiskState == null) {
            stop();
            return;
        }
        activeInput = currdiskState.clone();
        synchronized (movementSequence) {
            resetOutputs();
        }
    }

    private void resetOutputs() {
        stepCounter = 0;
        requestCount = activeInput.requestQueue.size();
        movementSequence.clear();
        headSequence.clear();
        headSequence.add(activeInput.lastHead);
        routeSequence.clear();
        jumpSequence.clear();
    }

    private int[] buildRoute(int from, int[] waypoints, int to) {
        int[] stops = waypoints == null ? new int[0] : waypoints;
        int[] route = new int[stops.length + 2];
        route[0] = from;
        System.arraycopy(stops, 0, route, 1, stops.length);
        route[route.length - 1] = to;
        return route;
    }

    private boolean[] findJumps(int[] route, HeadDirection before, HeadDirection after) {
        boolean[] flags = new boolean[route.length - 1];
        if (!algorithm.requiresDirection() || before != after) {
            return flags;
        }
        for (int i = 0; i < flags.length; i++) {
            flags[i] = before == HeadDirection.Higher ? route[i + 1] < route[i] : route[i + 1] > route[i];
        }
        return flags;
    }

    private void recordStep(int[] route, boolean[] jumpFlags) {
        int distance = 0;
        for (int i = 0; i < jumpFlags.length; i++) {
            if (!jumpFlags[i] || algorithm.countsJumpDistance()) {
                distance += Math.abs(route[i + 1] - route[i]);
            }
        }
        synchronized (movementSequence) {
            stepCounter++;
            movementSequence.add(new int[]{stepCounter, route[0], route[route.length - 1], distance});
            routeSequence.add(route);
            jumpSequence.add(jumpFlags);
            for (int i = 1; i < route.length; i++) {
                headSequence.add(route[i]);
            }
        }
    }

    public int[] getLastRoute() {
        synchronized (movementSequence) {
            return routeSequence.get(routeSequence.size() - 1);
        }
    }

    public boolean[] getLastJumps() {
        synchronized (movementSequence) {
            return jumpSequence.get(jumpSequence.size() - 1);
        }
    }

    @Override
    protected void onStop() {
        
    }

    @Override
    protected void onPause() {
        
    }

    @Override
    protected void onResume() {
        
    }

    public void setAlgorithm(DiskSchedulerAlgorithm algorithm) {
        if (algorithm == null) {
            runCommand(() -> {
                stop();
                checkLock(algorithm, currdiskState);
                this.algorithm = null;
                this.currdiskState = null;
                this.activeInput = null;
            });
            return;
        }
        runCommand(() -> {
            checkLock(algorithm, currdiskState);
            this.algorithm = algorithm;
        });
    }

    public DiskSchedulerAlgorithm getAlgorithm() {
        return algorithm;
    }

    public boolean hasAlgorithm() {
        return algorithm != null;
    }

    public void setInput(DiskState input) {
        checkLock(algorithm, input);
        this.currdiskState = input;
    }

    public void resetInput() {
        runCommand(() -> activeInput = currdiskState.clone());
    }

    public DiskState getProcessedInput() {
        return activeInput;
    }

    public boolean hasInput() {
        return currdiskState != null;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public int getStepCounter() {
        return stepCounter;
    }

    public List<int[]> getMovementSequence() {
        synchronized (movementSequence) {
            return new ArrayList<>(movementSequence);
        }
    }

    public List<Integer> getHeadSequence() {
        synchronized (movementSequence) {
            return new ArrayList<>(headSequence);
        }
    }

    public void addRequest(int cylinder) {
        if (!isRunning()) return;
        runCommand(() -> {
            activeInput.requestQueue.queueValue(cylinder);
            requestCount++;
        });
    }

    private void checkLock(DiskSchedulerAlgorithm algo, DiskState input) {
        locked = input == null || algo == null;
    }
}
