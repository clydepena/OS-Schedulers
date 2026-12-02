package simulator;

import simulator.Logger.LogEntry;

public interface LoggerListener {

    void onLog(LogEntry entry);

}
