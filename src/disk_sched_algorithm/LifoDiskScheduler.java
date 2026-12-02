package disk_sched_algorithm;

import simulator.diskscheduler.DiskSchedulerAlgorithm;
import simulator.diskscheduler.DiskState;
import simulator.diskscheduler.HeadDirection;
import simulator.diskscheduler.RequestQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class LifoDiskScheduler implements DiskSchedulerAlgorithm {

    @Override
    public boolean requiresDirection() {
        return false;
    }

    @Override
    public String getAlgorithmName() {
        return "Last In First Out (LIFO)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "A disk algorithm that always serves the most recently queued request first, "
            + "regardless of where it is on the disk. Older requests can starve while new ones keep arriving.";
    }

    @Override
    public DiskState getDefaultInput() {
        return new DiskState(
            new RequestQueue(new int[]{98, 183, 37, 122, 14, 124, 65, 67}),
            53,
            HeadDirection.Higher,
            200
        );
    }

    @Override
    public DiskState stepAlgorithm(DiskState diskState, SimulationLogger logger) {
        RequestQueue queue = diskState.requestQueue;

        // Serve the newest request: the one at the back of the queue.
        int served = queue.removeValue(queue.size() - 1);
        return new DiskState(queue, served, diskState.headDirection, diskState.diskSize);
    }
}
