package simulator.cpuscheduler;

import java.util.List;

import simulator.cpuscheduler.CpuSimulationEngine.CpuEvent;
import simulator.cpuscheduler.CpuSimulationEngine.CpuState;

public class CpuMetrics {

    public final double averageTurnaroundTime;
    public final double averageWaitingTime;
    public final double averageResponseTime;
    public final int totalTime;
    public final int busyTime;
    public final double cpuUtilization;
    public final double throughput;
    public final int preemptions;

    private CpuMetrics(double averageTurnaroundTime, double averageWaitingTime, double averageResponseTime,
            int totalTime, int busyTime, int preemptions, int processCount) {
        this.averageTurnaroundTime = averageTurnaroundTime;
        this.averageWaitingTime = averageWaitingTime;
        this.averageResponseTime = averageResponseTime;
        this.totalTime = totalTime;
        this.busyTime = busyTime;
        this.cpuUtilization = (totalTime > 0) ? busyTime * 100.0 / totalTime : 0.0;
        this.throughput = (totalTime > 0) ? (double) processCount / totalTime : 0.0;
        this.preemptions = preemptions;
    }

    public static CpuMetrics from(List<CpuProcess> finishedProcesses, List<CpuEvent> events) {
        int count = finishedProcesses.size();
        double turnaround = 0;
        double waiting = 0;
        double response = 0;
        for (CpuProcess process : finishedProcesses) {
            turnaround += process.getTurnaroundTime();
            waiting += process.getWaitingTime();
            response += process.getResponseTime();
        }

        int totalTime = 0;
        int busyTime = 0;
        int preemptions = 0;
        for (CpuEvent event : events) {
            totalTime = Math.max(totalTime, event.time);
            if (event.state == CpuState.ACTIVE) busyTime++;
            if (event.preemptedPID != -1) preemptions++;
        }

        return new CpuMetrics(
            (count > 0) ? turnaround / count : 0.0,
            (count > 0) ? waiting / count : 0.0,
            (count > 0) ? response / count : 0.0,
            totalTime, busyTime, preemptions, count
        );
    }
}
