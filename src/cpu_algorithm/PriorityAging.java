package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class PriorityAging implements CpuSchedulerAlgorithm {

    /** A waiting process gains one priority level for every this many time units it waits. */
    private static final int AGING_INTERVAL = 5;

    @Override
    public boolean requiresPriority() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "Priority with Aging (Non-preemptive)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "Priority scheduling (lowest number first) that prevents starvation: a waiting process's priority "
            + "improves by 1 for every " + AGING_INTERVAL + " time units it waits, down to 0. "
            + "Non-preemptive; ties go to the earlier arrival, then the lower PID.";
    }

    @Override
    public List<CpuProcess> getDefaultInput() {
        // P2 has the worst priority and would run last without aging. With
        // aging it gains a level every 5 units waited and overtakes the
        // steady stream of priority 2-3 arrivals at t=21.
        List<CpuProcess> processes = new ArrayList<>();
        processes.add(new CpuProcess(1, 0, 3, 1));
        processes.add(new CpuProcess(2, 0, 2, 5));
        processes.add(new CpuProcess(3, 2, 4, 2));
        processes.add(new CpuProcess(4, 4, 3, 3));
        processes.add(new CpuProcess(5, 6, 4, 2));
        processes.add(new CpuProcess(6, 9, 3, 3));
        processes.add(new CpuProcess(7, 12, 4, 2));
        processes.add(new CpuProcess(8, 15, 3, 3));
        processes.add(new CpuProcess(9, 18, 4, 2));
        processes.add(new CpuProcess(10, 21, 3, 3));
        processes.add(new CpuProcess(11, 24, 2, 1));
        return processes;
    }

    @Override
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTime, SimulationLogger logger) {
        // Non-preemptive: the running process keeps the CPU until it finishes.
        if (runningProcess != null) {
            return runningProcess;
        }

        CpuProcess best = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            int candidate = effectivePriority(process, currentTime);
            int current = effectivePriority(best, currentTime);
            if (candidate < current || (candidate == current && TieBreak.isEarlier(process, best))) {
                best = process;
            }
        }

        int effective = effectivePriority(best, currentTime);
        logger.logInfo("Dispatching " + best.getProcessName() + " (priority " + best.getPriority()
            + (effective != best.getPriority() ? ", aged to " + effective : "") + ").");
        return best;
    }

    private int effectivePriority(CpuProcess process, int currentTime) {
        int waiting = currentTime - process.getArrivalTime() - (process.getBurstTime() - process.getRemainingTime());
        return Math.max(0, process.getPriority() - waiting / AGING_INTERVAL);
    }
}
