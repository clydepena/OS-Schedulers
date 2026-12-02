package simulator.engine;

import simulator.Logger.LogEntry;

public interface SimulationEngineListener {
    void onUpdate();
    void onStart();
    void onStop();
    void onPause();
    void onResume();
    void onError(Throwable error);
    void onLog(LogEntry log);
}
