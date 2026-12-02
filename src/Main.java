import cpu_algorithm.*;
import disk_sched_algorithm.*;
import simulator.*;

public class Main {

    public static void main(String[] args) {

        SimulatorApp app = SimulatorApp.getInstance();

        FirstComeFirstServe fcfs = new FirstComeFirstServe();
        app.addCpuSchedulerAlgorithm(fcfs);

        PriorityNonPreemptive priorityNonPreemptive = new PriorityNonPreemptive();
        app.addCpuSchedulerAlgorithm(priorityNonPreemptive);

        ShortRemainingTimeFirst srtf = new ShortRemainingTimeFirst();
        app.addCpuSchedulerAlgorithm(srtf);
        
        PriorityPreemptive priorityPreemptive = new PriorityPreemptive();
        app.addCpuSchedulerAlgorithm(priorityPreemptive);
        
        SJFScheduler sjfCpuAlgo = new SJFScheduler();
        app.addCpuSchedulerAlgorithm(sjfCpuAlgo);

        LongestJobFirst ljf = new LongestJobFirst();
        app.addCpuSchedulerAlgorithm(ljf);

        LongestRemainingTimeFirst lrtf = new LongestRemainingTimeFirst();
        app.addCpuSchedulerAlgorithm(lrtf);

        HighestResponseRatioNext hrrn = new HighestResponseRatioNext();
        app.addCpuSchedulerAlgorithm(hrrn);

        PriorityAging priorityAging = new PriorityAging();
        app.addCpuSchedulerAlgorithm(priorityAging);

        RoundRobin roundRobin = new RoundRobin();
        app.addCpuSchedulerAlgorithm(roundRobin);

        PriorityRoundRobin priorityRoundRobin = new PriorityRoundRobin();
        app.addCpuSchedulerAlgorithm(priorityRoundRobin);
      
        FcfsDiskScheduler fcfsDisk = new FcfsDiskScheduler();
        app.addDiskScheduleAlgorithm(fcfsDisk);

        ScanScheduler scan = new ScanScheduler();
        app.addDiskScheduleAlgorithm(scan);

        CscanScheduler cscan = new CscanScheduler();
        app.addDiskScheduleAlgorithm(cscan);

        LookScheduler look = new LookScheduler();
        app.addDiskScheduleAlgorithm(look);

        LifoDiskScheduler lifoDisk = new LifoDiskScheduler();
        app.addDiskScheduleAlgorithm(lifoDisk);

        ShortestSeekTimeFirst sstfDisk = new ShortestSeekTimeFirst();
        app.addDiskScheduleAlgorithm(sstfDisk);

        ClookScheduler clook = new ClookScheduler();
        app.addDiskScheduleAlgorithm(clook);

        app.start();
        
    }
}