package simulator.cpuscheduler;

public class CpuProcess {

    private final int processID;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;
    private int remainingTime;
    private int firstCpuTime = -1;
    private int completionTime = -1;
    private int dispatchTime = -1;
    private long readyOrder = -1;

    public CpuProcess(int processID, int arrivalTime, int burstTime, int priority) {
        this.processID = processID;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
    }
    
    public CpuProcess(int processID, int arrivalTime, int burstTime) {
        this.processID = processID;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = -1;
        this.remainingTime = burstTime;
    }

    public boolean hasPriority() {
        return this.priority != -1;
    }

    public boolean isCompleted() {
        return this.completionTime != -1;
    }

    public String getProcessName() {
        return "P" + this.processID;
    }

    public int getProcessID() {
        return this.processID;
    }

    public int getArrivalTime() {
        return this.arrivalTime;
    }

    public int getBurstTime() {
        return this.burstTime;
    }

    public int getPriority() {
        return this.priority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public int getFirstCpuTime() {
        return this.firstCpuTime;
    }
    
    public int getCompletionTime() {
        return this.completionTime;
    }

    public int getDispatchTime() {
        return this.dispatchTime;
    }

    public long getReadyOrder() {
        return this.readyOrder;
    }

    public int getTurnaroundTime() {
        return completionTime - arrivalTime;
    }

    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }

    public int getResponseTime() {
        return firstCpuTime - arrivalTime;
    }

    protected void setRemainingTime(int remainingTime) {
        this.remainingTime = this.remainingTime <= 0 ? 0 : remainingTime;
    }

    protected void setFirstCpuTime(int firstCpuTime) {
        this.firstCpuTime = this.firstCpuTime == -1 ? firstCpuTime : this.firstCpuTime;
    }

    protected void setCompletionTime(int completionTime) {
        this.completionTime = this.completionTime == -1 ? completionTime : this.completionTime;
    }

    protected void setDispatchTime(int dispatchTime) {
        this.dispatchTime = dispatchTime;
    }

    protected void setReadyOrder(long readyOrder) {
        this.readyOrder = readyOrder;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (obj instanceof CpuProcess) return processID == ((CpuProcess) obj).processID;  
        return false;
    }

    @Override
    public String toString() {
        return "[" + getProcessName() + "]";
    }

    @Override
    public CpuProcess clone() {
        CpuProcess clone = new CpuProcess(processID, arrivalTime, burstTime, priority);
        clone.setRemainingTime(remainingTime);
        clone.setFirstCpuTime(firstCpuTime);
        clone.setCompletionTime(completionTime);
        clone.setDispatchTime(dispatchTime);
        clone.setReadyOrder(readyOrder);
        return clone;
    }
}