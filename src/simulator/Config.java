package simulator;

public class Config {

    private Config() {}

    public static final String APP_TITLE        = "CPU & Disk Scheduler Simulator";
    public static final String APP_DESCRIPTION  = "A visual simulator for CPU and disk scheduling algorithms";

    public static final String COURSE           = "Operating Systems";

    public static final int MIN_WINDOW_WIDTH       = 1280;
    public static final int MIN_WINDOW_HEIGHT      = 720;
    public static final double INITIAL_WINDOW_SCALE = 0.75;

    public static final int MIN_TICK_MILLIS     = 10;
    public static final int MAX_TICK_MILLIS     = 1000;
    public static final int DEFAULT_TICK_MILLIS = 500;
}