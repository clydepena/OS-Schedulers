package disk_sched_algorithm;

import simulator.diskscheduler.HeadDirection;
import simulator.diskscheduler.RequestQueue;

/** Shared helpers for the sweeping disk algorithms (SCAN, C-SCAN, LOOK). */
final class DiskSweep {

    private DiskSweep() {}

    /**
     * Returns the index of the closest request at or ahead of {@code head}
     * in {@code direction}, or -1 when no request lies that way.
     */
    static int nearestAhead(RequestQueue queue, int head, HeadDirection direction) {
        boolean higher = direction == HeadDirection.Higher;
        int bestIndex = -1;
        int bestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < queue.size(); i++) {
            int cylinder = queue.getValue(i);
            boolean ahead = higher ? cylinder >= head : cylinder <= head;
            int distance = Math.abs(cylinder - head);
            if (ahead && distance < bestDistance) {
                bestDistance = distance;
                bestIndex = i;
            }
        }
        return bestIndex;
    }

    static HeadDirection opposite(HeadDirection direction) {
        return direction == HeadDirection.Higher ? HeadDirection.Lower : HeadDirection.Higher;
    }
}
