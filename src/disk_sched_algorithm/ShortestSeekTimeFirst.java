package disk_sched_algorithm;

import simulator.diskscheduler.*;
import simulator.engine.SimulationEngine.SimulationLogger;

public class ShortestSeekTimeFirst implements DiskSchedulerAlgorithm {


    @Override
    public String getAlgorithmName() {
        return "Shortest Seek Time First";
    }

    @Override
    public String getAlgorithmDescription() {
        return "A disk scheduling algorithm that selects the request with the shortest seek time from the current head position.";
    }

    @Override
    public DiskState getDefaultInput() {
        return new DiskState(
            new RequestQueue(new int[]{176, 79, 34, 60, 92, 11, 41, 114}), 
            50, 
            HeadDirection.Higher, 
            200
        );
    }

    @Override
    public DiskState stepAlgorithm(DiskState diskState, SimulationLogger logger) {
        RequestQueue queue = diskState.requestQueue;
        int head = diskState.lastHead;
        int diskSize = diskState.diskSize;

        // Find the request with the minimum distance from the current head
        int minDistance = Integer.MAX_VALUE;
        int minIndex = -1;

        for (int i = 0; i < queue.size(); i++) {
            int distance = Math.abs(queue.getValue(i) - head);
            boolean closer = distance < minDistance;
            boolean tieWithLowerCylinder = distance == minDistance && queue.getValue(i) < queue.getValue(minIndex);
            if (closer || tieWithLowerCylinder) {
                minDistance = distance;
                minIndex = i;
            }
        }

        // Move the head to the closest request and remove it from the queue
        head = queue.removeValue(minIndex);

        return new DiskState(
            queue,
            head,
            diskState.headDirection,
            diskSize
        );
    }

    @Override
    public boolean requiresDirection() {
        return false;
    }
}
