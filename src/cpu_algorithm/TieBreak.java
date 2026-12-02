package cpu_algorithm;

import simulator.cpuscheduler.CpuProcess;

final class TieBreak {

    private TieBreak() {}

    static boolean isEarlier(CpuProcess candidate, CpuProcess current) {
        if (candidate.getArrivalTime() != current.getArrivalTime()) {
            return candidate.getArrivalTime() < current.getArrivalTime();
        }
        return candidate.getProcessID() < current.getProcessID();
    }
}
