package simulator.cpuscheduler;

import java.util.*;

public class ReadyQueue implements Iterable<CpuProcess> {

    private final List<CpuProcess> processes;
    private long nextReadyOrder = 0;

    public ReadyQueue() {
        this.processes = new ArrayList<>();
    }
    
    public ReadyQueue(List<CpuProcess> processe) {
        this.processes = processe;
        sort();
    }

    protected List<CpuProcess> getList() {
        return processes;
    }

    protected CpuProcess remove(int index) {
        return processes.remove(index);
    }

    protected boolean remove(CpuProcess process) {
        return processes.remove(process);
    }

    protected boolean queue(CpuProcess process) {
        process.setReadyOrder(nextReadyOrder++);
        boolean result = processes.add(process);
        if (result) sort();
        return result;
    }

    protected void clear() {
        processes.clear();
        nextReadyOrder = 0;
    }

    public CpuProcess get(int index) {
        return processes.get(index);
    }

    public int size() {
        return processes.size();
    }

    public boolean isEmpty() {
        return processes.isEmpty();
    }

    @Override
    public String toString() {
        return processes.toString();
    }

    @Override
    public Iterator<CpuProcess> iterator() {
        return new Iterator<CpuProcess>() {
            private int index = 0;

            @Override
            public boolean hasNext() {
                return index < processes.size();
            }

            @Override
            public CpuProcess next() {
                return processes.get(index++);
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        };
    }

    protected void sort() {
        processes.sort(
            Comparator
            .comparingInt(CpuProcess::getArrivalTime)
            .thenComparingInt(CpuProcess::getProcessID)
        );
    }

    @Override
    protected ReadyQueue clone() {
        ReadyQueue clone = new ReadyQueue(cloneList());
        clone.nextReadyOrder = nextReadyOrder;
        return clone;
    }

    protected List<CpuProcess> cloneList() {
        List<CpuProcess> cloneProcesses = new ArrayList<>();
        for (CpuProcess process : processes) cloneProcesses.add(process.clone());
        return cloneProcesses;
    }

    protected int[] getProcessIDsInReadyOrder() {
        return processes.stream()
            .sorted(Comparator.comparingLong(CpuProcess::getReadyOrder))
            .mapToInt(CpuProcess::getProcessID)
            .toArray();
    }

    protected int[] getProcessIDs() {
        return processes.stream().mapToInt(CpuProcess::getProcessID).toArray();
    }
}
