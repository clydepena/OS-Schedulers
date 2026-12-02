package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class PriorityRoundRobin implements CpuSchedulerAlgorithm {

    private int quantum = getDefaultTimeQuantum();

    @Override
    public boolean requiresPriority() {
        return true;
    }

    @Override
    public boolean requiresTimeQuantum() {
        return true;
    }

    @Override
    public int getDefaultTimeQuantum() {
        return 2;
    }

    @Override
    public void setTimeQuantum(int quantum) {
        if (quantum < 1) {
            throw new IllegalArgumentException("Time quantum must be at least 1 (got " + quantum + ").");
        }
        this.quantum = quantum;
    }

    @Override
    public String getAlgorithmName() {
        return "Priority with Round Robin";
    }

    @Override
    public String getAlgorithmDescription() {
        return "Runs the highest-priority processes first (lowest number). Processes with the same priority "
            + "take turns using the time quantum. A newly ready process with a strictly higher priority "
            + "preempts the running one; when a time slice ends and only lower-priority processes are waiting, "
            + "the running process keeps the CPU.";
    }

    @Override
    public List<CpuProcess> getDefaultInput() {
        List<CpuProcess> processes = new ArrayList<>();
        processes.add(new CpuProcess(1, 0, 4, 3));
        processes.add(new CpuProcess(2, 0, 5, 2));
        processes.add(new CpuProcess(3, 0, 8, 2));
        processes.add(new CpuProcess(4, 0, 7, 1));
        processes.add(new CpuProcess(5, 0, 3, 3));
        return processes;
    }

    @Override
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTime, SimulationLogger logger) {
        int bestPriority = readyQueue.get(0).getPriority();
        for (CpuProcess process : readyQueue) {
            bestPriority = Math.min(bestPriority, process.getPriority());
        }

        if (runningProcess != null) {
            boolean higherPriorityWaiting = bestPriority < runningProcess.getPriority();
            boolean sliceEnded = (currentTime - runningProcess.getDispatchTime()) % quantum == 0;
            boolean samePriorityWaiting = bestPriority == runningProcess.getPriority();

            if (!higherPriorityWaiting && !(sliceEnded && samePriorityWaiting)) {
                return runningProcess;
            }
        }

        CpuProcess next = nextInLine(readyQueue, bestPriority);

        if (runningProcess == null) {
            logger.logInfo("Dispatching " + next.getProcessName() + " (priority " + next.getPriority() + ").");
        } else if (next.getPriority() < runningProcess.getPriority()) {
            logger.logInfo(next.getProcessName() + " (priority " + next.getPriority() + ") preempts "
                + runningProcess.getProcessName() + " (priority " + runningProcess.getPriority() + ").");
        } else {
            logger.logInfo(runningProcess.getProcessName() + "'s time slice ended; switching to "
                + next.getProcessName() + " (priority " + next.getPriority() + ").");
        }
        return next;
    }

    private CpuProcess nextInLine(ReadyQueue readyQueue, int priority) {
        CpuProcess next = null;
        for (CpuProcess process : readyQueue) {
            if (process.getPriority() == priority
                && (next == null || process.getReadyOrder() < next.getReadyOrder())) {
                next = process;
            }
        }
        return next;
    }
}
