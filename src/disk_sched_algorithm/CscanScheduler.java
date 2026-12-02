package disk_sched_algorithm;

import simulator.diskscheduler.DiskSchedulerAlgorithm;
import simulator.diskscheduler.DiskState;
import simulator.diskscheduler.HeadDirection;
import simulator.diskscheduler.RequestQueue;
import simulator.engine.SimulationEngine.SimulationLogger;

public class CscanScheduler implements DiskSchedulerAlgorithm {

    @Override
    public boolean requiresDirection() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "Circular SCAN (C-SCAN)";
    }

    @Override
    public String getAlgorithmDescription() {
        return "A disk algorithm in which the head moves in one direction serving requests in order, "
            + "continues to the end of the disk, jumps to the opposite end, and keeps moving in the same direction.";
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

        // Nothing left ahead: travel to the end of the disk, jump to the
        // opposite end, and keep sweeping in the same direction. The engine
        // draws the end-to-end segment as a jump because the direction is unchanged.
        if (nextIndex == -1) {
            boolean higher = direction == HeadDirection.Higher;
            int end = higher ? diskState.diskSize - 1 : 0;
            int start = higher ? 0 : diskState.diskSize - 1;
            nextIndex = DiskSweep.nearestAhead(queue, start, direction);
            int target = queue.getValue(nextIndex);

            if (head != end && target != start) {
                waypoints = new int[]{end, start};
            } else if (head != end) {
                waypoints = new int[]{end};
            } else if (target != start) {
                waypoints = new int[]{start};
            }
            logger.logInfo("No requests ahead; head goes to cylinder " + end
                + " and jumps to cylinder " + start + ".");
        }

        // Serve exactly one request per step.
        int served = queue.removeValue(nextIndex);
        DiskState next = new DiskState(queue, served, direction, diskState.diskSize);
        next.waypoints = waypoints;
        return next;
    }
}
