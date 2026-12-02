package cpu_algorithm;

import java.util.ArrayList;
import java.util.List;

import simulator.cpuscheduler.CpuSchedulerAlgorithm;
import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.ReadyQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class SJFScheduler implements CpuSchedulerAlgorithm {
    
    @Override
    public String getAlgorithmName() {
        return "Shortest Job First (Non-preemptive)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "Runs the ready process with the shortest burst time. A running process is never interrupted and ties go to the earlier arrival, then the lower PID.";
    }

    @Override
    public boolean requiresPriority() {
        return false;
    }

    // algorithm
    @Override
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTIme, SimulationLogger logger) {
        if (runningProcess != null){
            return runningProcess;
        }
        CpuProcess shortest = readyQueue.get(0);
        for(CpuProcess process : readyQueue){
            // first:  assess burst time since arrival time will hardly matter in SJF algorithm terms of execution except for queueing
            if (process.getBurstTime() < shortest.getBurstTime() || (process.getBurstTime() == shortest.getBurstTime()
                //second: assess arrival time since order will matter
                && (process.getArrivalTime() < shortest.getArrivalTime()|| (process.getArrivalTime() == shortest.getArrivalTime()
                   //third: assess process ID if lower
                    && process.getProcessID() < shortest.getProcessID())))) {
                        shortest = process;
                    }
        }
        return shortest;
    }

    // predetermined inputs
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
}
