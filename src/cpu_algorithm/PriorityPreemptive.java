package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class PriorityPreemptive implements CpuSchedulerAlgorithm {

    @Override
    public boolean requiresPriority() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "Priority (Preemptive)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "Runs the ready process with the highest priority (lowest number). "
            + "A newly arrived process preempts the running one only if its priority is strictly higher; "
            + "equal priorities never preempt. Ties go to the earlier arrival, then the lower PID.";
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
        // Pick the highest-priority ready process (lowest number);
        // ties: earlier arrival, then lower PID.
        CpuProcess best = readyQueue.get(0);
        for (CpuProcess process : readyQueue) {
            if (process.getPriority() < best.getPriority()
                || (process.getPriority() == best.getPriority() && isEarlierTie(process, best))) {
                best = process;
            }
        }

        // Keep the running process unless a ready process has a STRICTLY
        // higher priority. Returning a different process tells the engine
        // to preempt: it re-queues the running process and records the event.
        if (runningProcess != null && best.getPriority() >= runningProcess.getPriority()) {
            return runningProcess;
        }

        if (runningProcess != null) {
            logger.logInfo(best.getProcessName() + " (priority " + best.getPriority()
                + ") preempts " + runningProcess.getProcessName()
                + " (priority " + runningProcess.getPriority() + ").");
        } else {
            logger.logInfo("Dispatching " + best.getProcessName()
                + " (priority " + best.getPriority() + ").");
        }
        return best;
    }

    private boolean isEarlierTie(CpuProcess candidate, CpuProcess current) {
        if (candidate.getArrivalTime() != current.getArrivalTime()) {
            return candidate.getArrivalTime() < current.getArrivalTime();
        }
        return candidate.getProcessID() < current.getProcessID();
    }
}
