package simulator.cpuscheduler;

import java.util.List;

import simulator.engine.SimulationEngine.SimulationLogger;

public interface CpuSchedulerAlgorithm {

    public boolean requiresPriority();
    public String getAlgorithmName();
    public String getAlgorithmDescription();
    public List<CpuProcess> getDefaultInput();
    public CpuProcess stepAlgorithm(CpuProcess runningProcess, ReadyQueue readyQueue, int currentTIme, SimulationLogger logger);

    public default boolean requiresTimeQuantum() {
        return false;
    }

    public default int getDefaultTimeQuantum() {
        return 2;
    }

    public default void setTimeQuantum(int quantum) {
    }

}
