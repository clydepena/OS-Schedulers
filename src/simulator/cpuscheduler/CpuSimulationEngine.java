package simulator.cpuscheduler;

import java.util.*;
import simulator.engine.SimulationEngine;

public class CpuSimulationEngine extends SimulationEngine {

    public static enum CpuState {
        ACTIVE, IDLE, DONE
    }

    public static class CpuEvent {
        public final int time;
        public final CpuState state;
        public final CpuProcess runningProcess;
        public final int[] readyQueuePIDs;
        public final int[] readyBeforeDispatchPIDs;
        public final int[] finishedPIDs;
        public final int preemptedPID;

        public CpuEvent(int time, CpuState state, CpuProcess runningProcess, int[] readyQueuePIDs, int[] readyBeforeDispatchPIDs, int[] finishedPIDs, int preemptedPID) {
            this.time = time;
            this.state = state;
            this.runningProcess = runningProcess;
            this.readyQueuePIDs = readyQueuePIDs;
            this.readyBeforeDispatchPIDs = readyBeforeDispatchPIDs;
            this.finishedPIDs = finishedPIDs;
            this.preemptedPID = preemptedPID;
        }

        public boolean isSameBlock(CpuEvent event) {
            return event != null && event.state == state && Objects.equals(runningProcess, event.runningProcess);
        }

        @Override
        public String toString() {
            return "t:" + time + "\t| s:" + state
                + ((runningProcess == null) ? "" : " | r:" + runningProcess)
                + " | q:" + Arrays.toString(readyQueuePIDs)
                + ((preemptedPID == -1) ? "" : " | p:" + preemptedPID);
        }
    }

    private CpuSchedulerAlgorithm algorithm;
    private List<CpuProcess> currentInput;
    private int timeQuantum = 0;

    private int time = 0;
    private CpuProcess runningProcess = null;
    private int preemptedPID = -1;
    private int[] readyBeforeDispatchPIDs = new int[0];
    public final Map<Integer, CpuProcess> processPool = new HashMap<>();
    public final List<CpuProcess> waitingPool = new ArrayList<>();
    public final List<CpuProcess> finishedPool = new ArrayList<>();
    public final ReadyQueue readyQueue = new ReadyQueue();
    public final List<CpuEvent> timeSequence = new ArrayList<>();

    public int getCurrentTime() {
        return time;
    }

    public CpuProcess getRunningProcess() {
        return runningProcess;
    }

    public CpuProcess evaluateOutput(CpuProcess output) {
        preemptedPID = -1;
        if (output == null) throw new IllegalStateException("Illegal state 'null'");
        if (isEqual(runningProcess, output)) {
            return runningProcess;
        } else {
            if (readyQueue.remove(output)) {
                output.setFirstCpuTime(time);
                output.setDispatchTime(time);
                if (runningProcess != null) {
                    readyQueue.queue(runningProcess);
                    preemptedPID = runningProcess.getProcessID();
                }
                return output;
            }
            throw new IllegalStateException("Illegal process '" +  output  + "'");
        }
    }

    @Override
    protected void onStart() {
        if (currentInput == null) {
            stop();
            return;
        }
        synchronized(timeSequence) {
            resetOutputs();
        }
        for (CpuProcess process : currentInput) {
            CpuProcess clone = process.clone(); 
            waitingPool.add(clone);
            processPool.put(clone.getProcessID(), clone);
        }
        waitingPool.sort(
            Comparator
            .comparingInt(CpuProcess::getArrivalTime)
            .thenComparingInt(CpuProcess::getProcessID)
        );
        if (algorithm.requiresTimeQuantum()) {
            algorithm.setTimeQuantum(timeQuantum);
        }
    }

    @Override
    protected void onUpdate() {
        updateReadyQueue();
        readyBeforeDispatchPIDs = readyQueuePIDs();
        if (!readyQueue.isEmpty()) runningProcess = evaluateOutput(algorithm.stepAlgorithm(runningProcess, readyQueue, time, logger));   
        recordCurrentTime();
        time++;
        updateRunningProcess();
        if (isProcessingDone()) finish();
    }

    private void updateReadyQueue() {
        for (int i = 0; i < waitingPool.size(); i++) {
            if (waitingPool.get(i).getArrivalTime() <= time) {
                readyQueue.queue(waitingPool.remove(i));
                i--;
            }
        }
    }

    private boolean isProcessingDone() {
        return waitingPool.isEmpty() && readyQueue.isEmpty() && runningProcess == null;
    }

    private void recordCurrentTime() {
        timeSequence.add(
            new CpuEvent(
                time,
                currentState(),
                runningProcess == null ? runningProcess : runningProcess.clone(),
                readyQueuePIDs(),
                readyBeforeDispatchPIDs,
                finishedPool.stream().mapToInt(CpuProcess::getProcessID).toArray(),
                preemptedPID
            )
        );
    }

    private CpuState currentState() {
        if (isProcessingDone()) return CpuState.DONE;
        return runningProcess == null ? CpuState.IDLE : CpuState.ACTIVE;
    }

    private void updateRunningProcess() {
        if (runningProcess != null) {
            runningProcess.setRemainingTime(runningProcess.getRemainingTime() - 1);
            if (runningProcess.getRemainingTime() <= 0) {
                runningProcess.setCompletionTime(time);
                finishedPool.add(runningProcess);
                runningProcess = null;
            }
        }
    }

    private int[] readyQueuePIDs() {
        return algorithm.requiresTimeQuantum() ? readyQueue.getProcessIDsInReadyOrder() : readyQueue.getProcessIDs();
    }

    @Override
    protected void onStop() {
        if (isProcessingDone() && !timeSequence.isEmpty()) {
            readyBeforeDispatchPIDs = readyQueuePIDs();
            recordCurrentTime();
        }
    }

    @Override
    protected void onPause() {
        
    }

    @Override
    protected void onResume() {
        
    }

    private boolean isEqual(CpuProcess process1, CpuProcess process2) {
        if ((process1 == null) && (process2 == null)) return true;
        if ((process1 == null) || (process2 == null)) return false;
        return process1.equals(process2);
    }

    public void setAlgorithm(CpuSchedulerAlgorithm algorithm) {
        if (algorithm == null) {
            runCommand(() -> {
                stop();
                checkLock(algorithm, currentInput);
                this.algorithm = null;
                resetOutputs();
            });
            return;
        }
        runCommand(() -> {
            checkLock(algorithm, currentInput);
            this.algorithm = algorithm;
        });
    }

    public CpuSchedulerAlgorithm getAlgorithm() {
        return algorithm;
    }

    public void setInitialInput(List<CpuProcess> processes) {
        setInitialInput(processes, 0);
    }

    public void setInitialInput(List<CpuProcess> processes, int timeQuantum) {
        checkLock(algorithm, processes);
        currentInput = processes;
        this.timeQuantum = timeQuantum;
    }

    public int getTimeQuantum() {
        return timeQuantum;
    }

    public boolean hasAlgorithm() {
        return algorithm != null;
    }

    private void resetOutputs() {
        preemptedPID = -1;
        readyBeforeDispatchPIDs = new int[0];
        time = 0;
        waitingPool.clear();
        finishedPool.clear();
        readyQueue.clear();
        runningProcess = null;
        timeSequence.clear();
        processPool.clear();
    }

    private void resetInputs() {
        setAlgorithm(null);
        setInitialInput(null);
    }

    private void checkLock(CpuSchedulerAlgorithm algo, List<CpuProcess> processes) {
        locked = processes == null || algo == null;
    }
}