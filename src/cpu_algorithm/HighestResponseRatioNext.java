package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class HighestResponseRatioNext implements CpuSchedulerAlgorithm {

    @Override
    public boolean requiresPriority() {
        return false;
    }

    @Override
    public String getAlgorithmName() {
        return "Highest Response Ratio Next";
    }

    @Override
    public String getAlgorithmDescription() {
        return "When the CPU is free, runs the ready process with the highest response ratio, "
            + "(waiting time + burst time) / burst time. Short jobs go first, but long jobs gain ratio "
            + "as they wait, so nothing starves. Non-preemptive; ties go to the earlier arrival, then the lower PID.";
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
        // Non-preemptive: the running process keeps the CPU until it finishes.
        if (runningProcess != null) {
            return runningProcess;
        }

        CpuProcess best = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            int comparison = compareRatio(process, best, currentTime);
            if (comparison > 0 || (comparison == 0 && TieBreak.isEarlier(process, best))) {
                best = process;
            }
        }

        int waiting = waitingTime(best, currentTime);
        logger.logInfo("Dispatching " + best.getProcessName() + " (ratio (" + waiting + " + "
            + best.getBurstTime() + ") / " + best.getBurstTime() + " = "
            + String.format("%.2f", (waiting + best.getBurstTime()) / (double) best.getBurstTime()) + ").");
        return best;
    }

    /** Compares (Wa + Ba) / Ba with (Wb + Bb) / Bb by cross-multiplying, so no floating-point rounding. */
    private int compareRatio(CpuProcess a, CpuProcess b, int currentTime) {
        long left = (long) (waitingTime(a, currentTime) + a.getBurstTime()) * b.getBurstTime();
        long right = (long) (waitingTime(b, currentTime) + b.getBurstTime()) * a.getBurstTime();
        return Long.compare(left, right);
    }

    /** Time spent in the ready queue so far. */
    private int waitingTime(CpuProcess process, int currentTime) {
        return currentTime - process.getArrivalTime() - (process.getBurstTime() - process.getRemainingTime());
    }
}
