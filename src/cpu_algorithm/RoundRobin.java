package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class RoundRobin implements CpuSchedulerAlgorithm {

    private int quantum = getDefaultTimeQuantum();

    @Override
    public boolean requiresPriority() {
        return false;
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
        return "Round Robin";
    }

    @Override
    public String getAlgorithmDescription() {
        return "Each process runs for at most one time quantum, then goes to the back of the ready queue. "
            + "A process that arrives on the same tick a time slice ends is queued ahead of the preempted one.";
    }

    @Override
    public List<CpuProcess> getDefaultInput() {
        List<CpuProcess> processes = new ArrayList<>();
        processes.add(new CpuProcess(1, 0, 4));
        processes.add(new CpuProcess(2, 1, 3));
        processes.add(new CpuProcess(3, 1, 2));
        processes.add(new CpuProcess(4, 2, 5));
        processes.add(new CpuProcess(5, 3, 1));
        processes.add(new CpuProcess(6, 4, 2));
        processes.add(new CpuProcess(7, 6, 3));
        processes.add(new CpuProcess(8, 7, 2));
        processes.add(new CpuProcess(9, 8, 4));
        processes.add(new CpuProcess(10, 9, 1));
        processes.add(new CpuProcess(11, 10, 2));
        processes.add(new CpuProcess(12, 30, 3));
        processes.add(new CpuProcess(13, 31, 2));
        processes.add(new CpuProcess(14, 31, 4));
        processes.add(new CpuProcess(15, 33, 1));
        return processes;
    }

    @Override
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTime, SimulationLogger logger) {
        if (runningProcess != null && (currentTime - runningProcess.getDispatchTime()) % quantum != 0) {
            return runningProcess;
        }

        CpuProcess next = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            if (process.getReadyOrder() < next.getReadyOrder()) {
                next = process;
            }
        }

        if (runningProcess != null) {
            logger.logInfo(runningProcess.getProcessName() + "'s time slice ended; switching to "
                + next.getProcessName() + ".");
        } else {
            logger.logInfo("Dispatching " + next.getProcessName() + ".");
        }
        return next;
    }
}
