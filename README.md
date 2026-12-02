# CPU & Disk Scheduler Simulator

A visual simulator for CPU and disk scheduling algorithms, built with Java Swing for **ICS26012 – Operating Systems**.

Enter your own processes or disk requests (or load sample data), then play the simulation tick by tick and watch the ready queue, CPU, Gantt chart and disk head movement update live. When a run finishes, the simulator shows per-process results and summary metrics.

## Algorithms

### CPU scheduling

| Algorithm | Preemptive | Needs |
|---|---|---|
| First Come First Serve (FCFS) | No | |
| Shortest Job First (SJF) | No | |
| Shortest Remaining Time First (SRTF) | Yes | |
| Longest Job First (LJF) | No | |
| Longest Remaining Time First (LRTF) | Yes | |
| Highest Response Ratio Next (HRRN) | No | |
| Priority | No | Priority |
| Priority | Yes | Priority |
| Priority with Aging | No | Priority |
| Round Robin | Yes | Time quantum |
| Priority with Round Robin | Yes | Priority, time quantum |

Ties are broken by earlier arrival time, then lower PID. A lower priority number means a higher priority.

**Metrics:** completion, turnaround, waiting and response time per process; averages, total time, CPU utilization, throughput and number of preemptions.

### Disk scheduling

| Algorithm | Needs head direction |
|---|---|
| First Come First Serve (FCFS) | No |
| Last In First Out (LIFO) | No |
| Shortest Seek Time First (SSTF) | No |
| SCAN (Elevator) | Yes |
| Circular SCAN (C-SCAN) | Yes |
| LOOK | Yes |
| Circular LOOK (C-LOOK) | Yes |

**Metrics:** seek sequence, head movement per step, total head movement and average seek distance. Cylinders range from `0` to `disk size - 1`.

## Requirements

- JDK 8 or later

## Build and run

### Windows (no Gradle needed)

```bat
build.bat
java -jar out\SchedulingSimulator.jar
```

`build.bat` compiles everything under `src\` with `javac` and packages `out\SchedulingSimulator.jar`. It uses the JDK in `JAVA_HOME` if set, otherwise `javac` on your `PATH`.

### Gradle

With [Gradle](https://gradle.org/install/) installed:

```sh
gradle run    # build and launch
gradle jar    # build out/SchedulingSimulator.jar
```

## Project structure

```
src/
├── Main.java                  Registers the algorithms and starts the app
├── cpu_algorithm/             CPU scheduling algorithms
├── disk_sched_algorithm/      Disk scheduling algorithms
└── simulator/
    ├── cpuscheduler/          CPU engine, process model, ready queue, input validation
    ├── diskscheduler/         Disk engine, disk state, request queue, input validation
    ├── engine/                Shared tick-based simulation engine
    ├── controllers/           Connect the engines to the UI
    ├── scenes/                Main menu, simulator and about screens
    └── ui/                    Swing components (Gantt chart, head graph, panels)
```

## Adding an algorithm

1. **CPU:** create a class in `src/cpu_algorithm/` that implements `simulator.cpuscheduler.CpuSchedulerAlgorithm`. The engine calls `stepAlgorithm(runningProcess, readyQueue, currentTime, logger)` once per tick while the ready queue is not empty. Return the running process to keep it, or a process from the ready queue to switch to it (the engine re-queues the running process and records the preemption). Override `requiresTimeQuantum()` and `setTimeQuantum(int)` if the algorithm uses a time quantum.
2. **Disk:** create a class in `src/disk_sched_algorithm/` that implements `simulator.diskscheduler.DiskSchedulerAlgorithm`. Each call to `stepAlgorithm(diskState, logger)` must serve exactly one request and return the new state. Set `waypoints` on the returned state for stops along the way (for example, SCAN travelling to the edge of the disk).
3. Register it in `src/Main.java` with `app.addCpuSchedulerAlgorithm(...)` or `app.addDiskScheduleAlgorithm(...)`.

## License

Released under the [MIT License](LICENSE).
