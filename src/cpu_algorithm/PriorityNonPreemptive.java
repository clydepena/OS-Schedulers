package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class PriorityNonPreemptive implements CpuSchedulerAlgorithm {

    @Override
    public boolean requiresPriority() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "Priority (Non-preemptive)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "When the CPU is free, runs the ready process with the highest priority (lowest number). "
            + "A running process is never interrupted, even by a higher-priority arrival. "
            + "Ties go to the earlier arrival, then the lower PID.";
    }

    @Override
    public List<CpuProcess> getDefaultInput() {
        List<CpuProcess> processes = new ArrayList<>();
        processes.add(new CpuProcess(1, 0, 4, 3));
        processes.add(new CpuProcess(2, 1, 3, 1));
        processes.add(new CpuProcess(3, 1, 2, 1));
        processes.add(new CpuProcess(4, 2, 5, 4));
        processes.add(new CpuProcess(5, 3, 1, 2));
        processes.add(new CpuProcess(6, 4, 2, 2));
        processes.add(new CpuProcess(7, 6, 3, 5));
        processes.add(new CpuProcess(8, 7, 2, 1));
        processes.add(new CpuProcess(9, 8, 4, 3));
        processes.add(new CpuProcess(10, 9, 1, 4));
        processes.add(new CpuProcess(11, 10, 2, 2));
        processes.add(new CpuProcess(12, 30, 3, 2));
        processes.add(new CpuProcess(13, 31, 2, 1));
        processes.add(new CpuProcess(14, 31, 4, 3));
        processes.add(new CpuProcess(15, 33, 1, 0));
        return processes;
    }

    @Override
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTIme, SimulationLogger logger) {
        // Non-preemptive: the running process keeps the CPU until it finishes.
        if (runningProcess != null) {
            return runningProcess;
        }

        CpuProcess best = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            if (process.getPriority() < best.getPriority()
                || (process.getPriority() == best.getPriority() && TieBreak.isEarlier(process, best))) {
                best = process;
            }
        }

        logger.logInfo("Dispatching " + best.getProcessName()
            + " (priority " + best.getPriority() + ").");
        return best;
    }
}
