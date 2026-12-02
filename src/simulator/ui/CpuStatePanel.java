package simulator.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.Timer;

import simulator.Helpers;
import simulator.cpuscheduler.CpuProcess;
import simulator.cpuscheduler.CpuSimulationEngine.CpuEvent;
import simulator.cpuscheduler.CpuSimulationEngine.CpuState;

public class CpuStatePanel extends JPanel {

    private static final int CARD_ROW_MIN_HEIGHT = 135;
    private static final int CARD_GAP = 8;
    private static final int GANTT_HEIGHT = 170;
    private static final double DISPATCH_PHASE_FRACTION = 0.25;
    private static final int MAX_QUEUE_ANIMATION_MILLIS = 180;
    private static final int SCROLL_UNIT = 16;

    private final CpuQueueCard readyCard = new CpuQueueCard("Ready Queue (by arrival time)", "Empty", true);
    private final CpuCard cpuCard = new CpuCard();
    private final CpuQueueCard finishedCard = new CpuQueueCard("Finished Processes", "Empty");
    private final CpuGanttChart ganttChart = new CpuGanttChart(this::colorFor);
    private final CpuTimeControl timeControl = new CpuTimeControl(this::jumpToTime);
    private final CpuStatsBar statsBar = new CpuStatsBar();
    private final Map<Integer, Integer> colorIndexes = new HashMap<>();
    private final List<CpuEvent> history = new ArrayList<>();
    private boolean viewingHistory = false;

    private final Timer dispatchTimer = new Timer(0, e -> finishDispatch());
    private CpuEvent pendingDispatch;
    private int dispatchDelayMillis = 0;
    private int dispatchCpuMillis = 0;
    private int dispatchQueueMillis = 0;
    private long dispatchStart = 0;
    private boolean dispatchPaused = false;

    public CpuStatePanel() {
        super(new BorderLayout());
        dispatchTimer.setRepeats(false);

        JPanel cardRow = new JPanel(new GridLayout(1, 3, CARD_GAP, 0));
        cardRow.setPreferredSize(new Dimension(0, CARD_ROW_MIN_HEIGHT));
        cardRow.add(readyCard);
        cardRow.add(cpuCard);
        cardRow.add(finishedCard);

        ganttChart.setPreferredSize(new Dimension(0, GANTT_HEIGHT));
        ganttChart.setTimeSelection(timeControl::selectTime, timeControl::isSelectable);

        JPanel timeline = new JPanel(new BorderLayout(0, CARD_GAP));
        timeline.add(ganttChart, BorderLayout.CENTER);
        timeline.add(timeControl, BorderLayout.SOUTH);

        JPanel content = new ScrollableContent(new BorderLayout(0, CARD_GAP));
        content.add(statsBar, BorderLayout.NORTH);
        content.add(cardRow, BorderLayout.CENTER);
        content.add(timeline, BorderLayout.SOUTH);

        JScrollPane scrollPane = new JScrollPane(content, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT);
        add(scrollPane, BorderLayout.CENTER);
    }

    private static class ScrollableContent extends JPanel implements Scrollable {

        ScrollableContent(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return SCROLL_UNIT;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    private void updateStats(CpuEvent event) {
        int busy = 0;
        int idle = 0;
        int preemptions = 0;
        for (int i = 0; i <= event.time && i < history.size(); i++) {
            CpuEvent current = history.get(i);
            if (i < event.time && current.state == CpuState.ACTIVE) busy++;
            if (i < event.time && current.state == CpuState.IDLE) idle++;
            if (current.preemptedPID != -1) preemptions++;
        }
        statsBar.update(event.time, event.finishedPIDs.length, colorIndexes.size(), busy, idle, preemptions);
    }

    public void setReadyQueueTitle(String title) {
        readyCard.setTitle(title);
    }

    public void clear() {
        cancelDispatch();
        history.clear();
        colorIndexes.clear();
        viewingHistory = false;
        cpuCard.endPreview();
        readyCard.clear();
        cpuCard.showIdle();
        finishedCard.clear();
        ganttChart.clear();
        timeControl.clear();
        statsBar.update(0, 0, 0, 0, 0, 0);
    }

    public void startRun(List<Integer> processIDs) {
        clear();
        Collections.sort(processIDs);
        for (int i = 0; i < processIDs.size(); i++) {
            colorIndexes.put(processIDs.get(i), i);
        }
        timeControl.showLive(0);
        statsBar.update(0, 0, colorIndexes.size(), 0, 0, 0);
    }

    public void showEvent(CpuEvent event) {
        showEvent(event, 0);
    }

    public void showEvent(CpuEvent event, int durationMillis) {
        history.add(event);
        ganttChart.addEvent(event, durationMillis);
        if (event.state == CpuState.DONE) {
            ganttChart.runAfterAnimation(() -> showFinished(event));
            return;
        }

        finishDispatch();
        if (durationMillis > 0 && !Arrays.equals(event.readyBeforeDispatchPIDs, event.readyQueuePIDs)) {
            startDispatchPhase(event, durationMillis);
        } else {
            showQueues(event, getQueueAnimationMillis(durationMillis));
            showCpu(event, durationMillis);
        }
        timeControl.showLive(event.time);
        updateStats(event);
    }

    public void pauseAnimation() {
        ganttChart.pauseAnimation();
        cpuCard.pauseAnimation();
        readyCard.pauseAnimation();
        if (dispatchTimer.isRunning()) {
            dispatchTimer.stop();
            long elapsedMillis = (System.nanoTime() - dispatchStart) / 1000000L;
            dispatchDelayMillis = (int) Math.max(0L, dispatchDelayMillis - elapsedMillis);
            dispatchPaused = true;
        }
        showPaused();
    }

    public void showPaused() {
        if (!history.isEmpty()) {
            timeControl.showPaused(getLatestEvent().time);
        }
    }

    public void resumeAnimation() {
        returnToLive();
        ganttChart.resumeAnimation();
        cpuCard.resumeAnimation();
        readyCard.resumeAnimation();
        if (dispatchPaused) {
            dispatchPaused = false;
            startDispatchTimer();
        }
        if (!history.isEmpty()) {
            timeControl.showLive(getLatestEvent().time);
        }
    }

    private void startDispatchPhase(CpuEvent event, int durationMillis) {
        pendingDispatch = event;
        dispatchDelayMillis = (int) (durationMillis * DISPATCH_PHASE_FRACTION);
        dispatchCpuMillis = durationMillis - dispatchDelayMillis;
        dispatchQueueMillis = getQueueAnimationMillis(durationMillis);
        showDispatchQueues(event, dispatchQueueMillis);
        startDispatchTimer();
    }

    private void startDispatchTimer() {
        dispatchStart = System.nanoTime();
        dispatchTimer.setInitialDelay(dispatchDelayMillis);
        dispatchTimer.restart();
    }

    private void finishDispatch() {
        if (pendingDispatch == null) return;
        CpuEvent event = pendingDispatch;
        dispatchTimer.stop();
        dispatchPaused = false;
        pendingDispatch = null;
        showQueues(event, dispatchQueueMillis);
        showCpu(event, dispatchCpuMillis);
    }

    private int getQueueAnimationMillis(int durationMillis) {
        return Math.min(MAX_QUEUE_ANIMATION_MILLIS, (int) (durationMillis * DISPATCH_PHASE_FRACTION));
    }

    private void cancelDispatch() {
        dispatchTimer.stop();
        dispatchPaused = false;
        pendingDispatch = null;
    }

    private void showDispatchQueues(CpuEvent event, int animationMillis) {
        List<CpuBlock> blocks = createBlocks(event.readyBeforeDispatchPIDs);
        if (event.runningProcess != null) {
            for (int i = 0; i < blocks.size(); i++) {
                blocks.get(i).setHighlighted(event.readyBeforeDispatchPIDs[i] == event.runningProcess.getProcessID());
            }
        }
        readyCard.setBlocks(blocks, animationMillis);
        int[] finishedBeforeDispatch = (event.time > 0) ? history.get(event.time - 1).finishedPIDs : new int[0];
        finishedCard.setBlocks(createBlocks(finishedBeforeDispatch));
    }

    private void showFinished(CpuEvent event) {
        showQueues(event, 0);
        showCpu(event, 0);
        timeControl.showFinished(event.time);
        updateStats(event);
    }

    private void jumpToTime(int time) {
        viewingHistory = true;
        cpuCard.beginPreview();
        CpuEvent event = history.get(time);
        showQueues(event, 0);
        showCpu(event, 0);
        ganttChart.setViewTime(time);
        updateStats(event);
    }

    private void returnToLive() {
        if (!viewingHistory) return;
        viewingHistory = false;
        cpuCard.endPreview();
        ganttChart.clearViewTime();
        updateStats(getLatestEvent());
        if (pendingDispatch != null) {
            showDispatchQueues(pendingDispatch, 0);
        } else {
            showQueues(getLatestEvent(), 0);
        }
    }

    private CpuEvent getLatestEvent() {
        return history.get(history.size() - 1);
    }

    private void showQueues(CpuEvent event, int animationMillis) {
        readyCard.setBlocks(createBlocks(event.readyQueuePIDs), animationMillis);
        finishedCard.setBlocks(createBlocks(event.finishedPIDs));
    }

    private void showCpu(CpuEvent event, int durationMillis) {
        if (event.state == CpuState.DONE) {
            cpuCard.showDone();
        } else if (event.state == CpuState.IDLE) {
            cpuCard.showIdle();
        } else {
            CpuProcess process = event.runningProcess;
            String message = (event.preemptedPID == -1)
                ? null
                : process.getProcessName() + " preempted P" + event.preemptedPID;
            cpuCard.showProcess(createBlock(process.getProcessID()), process.getBurstTime(), process.getRemainingTime(), message, durationMillis);
        }
    }

    private List<CpuBlock> createBlocks(int[] processIDs) {
        List<CpuBlock> blocks = new ArrayList<>();
        for (int processID : processIDs) {
            blocks.add(createBlock(processID));
        }
        return blocks;
    }

    private CpuBlock createBlock(int processID) {
        return new CpuBlock("P" + processID, colorFor(processID));
    }

    private Color colorFor(int processID) {
        return Helpers.getColorSegment(colorIndexes.get(processID), colorIndexes.size());
    }
}
