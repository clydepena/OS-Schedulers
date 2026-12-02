package disk_sched_algorithm;

import simulator.diskscheduler.DiskSchedulerAlgorithm;
import simulator.diskscheduler.DiskState;
import simulator.diskscheduler.HeadDirection;
import simulator.diskscheduler.RequestQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class ScanScheduler implements DiskSchedulerAlgorithm {

    @Override
    public boolean requiresDirection() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "SCAN (Elevator)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "A disk algorithm in which the head moves in one direction serving requests in order, "
            + "continues to the end of the disk, then reverses and serves the remaining requests on the way back.";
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
        int[] waypoints = new int[0];

        int nextIndex = DiskSweep.nearestAhead(queue, head, direction);

        // Nothing left ahead: travel to the end of the disk, then reverse.
        // Every remaining request is now behind the head, so one is found.
        if (nextIndex == -1) {
            int edge = direction == HeadDirection.Higher ? diskState.diskSize - 1 : 0;
            if (head != edge) {
                waypoints = new int[]{edge};
            }
            logger.logInfo("No requests ahead; head goes to cylinder " + edge + " and reverses.");
            head = edge;
            direction = DiskSweep.opposite(direction);
            nextIndex = DiskSweep.nearestAhead(queue, head, direction);
        }

        // Serve exactly one request per step.
        int served = queue.removeValue(nextIndex);
        DiskState next = new DiskState(queue, served, direction, diskState.diskSize);
        next.waypoints = waypoints;
        return next;
    }
}
