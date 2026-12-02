package disk_sched_algorithm;

import simulator.diskscheduler.DiskState;
import simulator.engine.SimulationEngine.SimulationLogger;
import simulator.diskscheduler.DiskSchedulerAlgorithm;
import simulator.diskscheduler.HeadDirection;
import simulator.diskscheduler.RequestQueue;

public class ClookScheduler implements DiskSchedulerAlgorithm {

    @Override
    public boolean requiresDirection() {
        return true;
    }

    @Override
    public String getAlgorithmName() {
        return "Circular LOOK (C-LOOK)";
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
        boolean higher = diskState.headDirection == HeadDirection.Higher;

        // Sort the pending requests in the order the head sweeps
        // ascending when moving toward higher cylinders, descending when moving lower.
        if (higher) {
            queue.sortAscending();
        } else {
            queue.sortDescending();
        }

        // Find the first request at or ahead of the head in the sweep direction.
        // Because the queue is sorted, this is the nearest request the head reaches next.
        // If nothing is ahead, nextIndex stays 0: the head jumps back to the farthest
        // request on the other side and keeps the same direction.
        int nextIndex = 0;
        for (int i = 0; i < queue.size(); i++) {
            int cylinder = queue.getValue(i);
            if (higher ? cylinder >= head : cylinder <= head) {
                nextIndex = i;
                break;
            }
        }

        // Serve exactly one request per step. Remove the chosen request from the queue and move the head there.
        int served = queue.removeValue(nextIndex);
        return new DiskState(queue, served, diskState.headDirection, diskState.diskSize);
    }

    @Override
    public String getAlgorithmDescription() {
        return "A disk algorithm in which the head moves in one direction, serving requests in order, then jumps back to the farthest pending request on the other side and continues in the same direction.";
    }
}
