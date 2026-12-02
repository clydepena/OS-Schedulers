package disk_sched_algorithm;

import simulator.diskscheduler.DiskSchedulerAlgorithm;
import simulator.diskscheduler.DiskState;
import simulator.diskscheduler.HeadDirection;
import simulator.diskscheduler.RequestQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class LookScheduler implements DiskSchedulerAlgorithm {

    @Override
    public boolean requiresDirection() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "LOOK";
    }

    @Override
    public String getAlgorithmDescription() {
        return "A disk algorithm in which the head moves in one direction serving requests in order, "
            + "and reverses as soon as no requests remain ahead, without going to the end of the disk.";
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
        int head = diskState.lastHead;
        HeadDirection direction = diskState.headDirection;

        int nextIndex = DiskSweep.nearestAhead(queue, head, direction);

        // Nothing left ahead: reverse right here, at the last served request.
        if (nextIndex == -1) {
            direction = DiskSweep.opposite(direction);
            logger.logInfo("No requests ahead; head reverses at cylinder " + head + ".");
            nextIndex = DiskSweep.nearestAhead(queue, head, direction);
        }

        // Serve exactly one request per step.
        int served = queue.removeValue(nextIndex);
        return new DiskState(queue, served, direction, diskState.diskSize);
    }
}
