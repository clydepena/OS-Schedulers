package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class FirstComeFirstServe implements CpuSchedulerAlgorithm {

    @Override
    public boolean requiresPriority() {
        return false;
    }

    @Override
    public String getAlgorithmName() {
        return "First Come First Serve";
    }

    @Override
    public String getAlgorithmDescription() {
        return "Runs processes in the order they arrive. A running process is never interrupted; "
            + "ties in arrival time go to the lower PID.";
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
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTIme, SimulationLogger logger) {
        // Non-preemptive: the running process keeps the CPU until it finishes.
        if (runningProcess != null) {
            return runningProcess;
        }

        CpuProcess first = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            if (TieBreak.isEarlier(process, first)) {
                first = process;
            }
        }
        logger.logInfo("Dispatching " + first.getProcessName()
            + " (arrived at t=" + first.getArrivalTime() + ").");
        return first;
    }
}
