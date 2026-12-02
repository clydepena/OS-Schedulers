package simulator.diskscheduler;

public class DiskState {

    public RequestQueue requestQueue;
    public int lastHead;
    public HeadDirection headDirection;
    public final int diskSize;
    public int[] waypoints = new int[0];

    public DiskState(RequestQueue requestQueue, int lastHead, HeadDirection headDirection, int diskSize) {
        this.requestQueue = requestQueue;
        this.lastHead = lastHead;
        this.headDirection = headDirection;
        this.diskSize = diskSize;
    }

    public DiskState(int[] requestQueue, int lastHead, HeadDirection headDirection, int diskSize) {
        this.requestQueue = new RequestQueue(requestQueue);
        this.lastHead = lastHead;
        this.headDirection = headDirection;
        this.diskSize = diskSize;
    }

    @Override
    protected DiskState clone() {
        return new DiskState (
            requestQueue.clone(),
            lastHead,
            headDirection,
            diskSize
        );
    }

    @Override
    public String toString() {
        return "Head: " + lastHead + " | Queue: " + requestQueue.toString() + " | Direction: " + headDirection + " | Disk size: " + diskSize;
    }
}