package simulator.diskscheduler;

import simulator.engine.SimulationEngine.SimulationLogger;

public interface DiskSchedulerAlgorithm {

    public abstract boolean requiresDirection();
    public abstract String getAlgorithmName();
    public String getAlgorithmDescription();
    public abstract DiskState getDefaultInput();
    public abstract DiskState stepAlgorithm(DiskState diskState, SimulationLogger logger);

    public default boolean countsJumpDistance() {
        return true;
    }

}