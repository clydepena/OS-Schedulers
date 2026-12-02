package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class LongestRemainingTimeFirst implements CpuSchedulerAlgorithm {

    @Override
    public boolean requiresPriority() {
        return false;
    }

    @Override
    public String getAlgorithmName() {
        return "Longest Remaining Time First";
    }

    @Override
    public String getAlgorithmDescription() {
        return "The preemptive version of Longest Job First. Runs the process with the most remaining time; "
            + "a ready process preempts the running one only if its remaining time is strictly longer. "
            + "Ties go to the earlier arrival, then the lower PID.";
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
        CpuProcess longest = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            if (process.getRemainingTime() > longest.getRemainingTime()
                || (process.getRemainingTime() == longest.getRemainingTime() && TieBreak.isEarlier(process, longest))) {
                longest = process;
            }
        }

        // Keep the running process unless a ready one has STRICTLY more time left.
        if (runningProcess != null && longest.getRemainingTime() <= runningProcess.getRemainingTime()) {
            return runningProcess;
        }

        if (runningProcess != null) {
            logger.logInfo(longest.getProcessName() + " (remaining " + longest.getRemainingTime()
                + ") preempts " + runningProcess.getProcessName()
                + " (remaining " + runningProcess.getRemainingTime() + ").");
        } else {
            logger.logInfo("Dispatching " + longest.getProcessName()
                + " (remaining " + longest.getRemainingTime() + ").");
        }
        return longest;
    }
}
