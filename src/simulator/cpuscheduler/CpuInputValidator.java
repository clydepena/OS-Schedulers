package simulator.cpuscheduler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CpuInputValidator {

    public static final int MIN_PROCESSES = 1;
    public static final int MAX_PROCESSES = 200;
    public static final int MIN_PID = 1;
    public static final int MAX_PID = 9999;
    public static final int MIN_ARRIVAL = 0;
    public static final int MAX_ARRIVAL = 999;
    public static final int MIN_BURST = 1;
    public static final int MAX_BURST = 99;
    public static final int MIN_PRIORITY = 0;
    public static final int MAX_PRIORITY = 99;
    public static final int MIN_TIME_QUANTUM = 1;
    public static final int MAX_TIME_QUANTUM = 99;

    private static final int MAX_DIGITS = 9;

    public static class CpuValidationResult {

        public final boolean isValid;
        public final List<CpuProcess> input;
        public final List<String> errorMessages;
        public final int timeQuantum;

        public CpuValidationResult(boolean isValid, List<CpuProcess> input, List<String> errorMessages) {
            this(isValid, input, errorMessages, 0);
        }

        public CpuValidationResult(boolean isValid, List<CpuProcess> input, List<String> errorMessages, int timeQuantum) {
            this.isValid = isValid;
            this.input = input;
            this.errorMessages = errorMessages;
            this.timeQuantum = timeQuantum;
        }
    }

    public static CpuValidationResult validate(List<String[]> rows, boolean requiresPriority) {
        return validate(rows, requiresPriority, false, null);
    }

    public static CpuValidationResult validate(List<String[]> rows, boolean requiresPriority, boolean requiresTimeQuantum, String timeQuantumText) {
        List<String> errors = new ArrayList<>();
        Integer timeQuantum = requiresTimeQuantum
            ? parse(timeQuantumText == null ? "" : timeQuantumText.trim(), "Time quantum", MIN_TIME_QUANTUM, MAX_TIME_QUANTUM, errors)
            : null;
        if (rows == null || rows.size() < MIN_PROCESSES) {
            errors.add("Enter at least " + MIN_PROCESSES + " process.");
            return new CpuValidationResult(false, null, errors);
        }
        if (rows.size() > MAX_PROCESSES) {
            errors.add("Enter at most " + MAX_PROCESSES + " processes (you entered " + rows.size() + ").");
            return new CpuValidationResult(false, null, errors);
        }

        List<CpuProcess> processes = new ArrayList<>();
        Map<Integer, List<Integer>> pidRows = new LinkedHashMap<>();
        for (int i = 0; i < rows.size(); i++) {
            String[] row = rows.get(i);
            String prefix = "Row " + (i + 1) + ": ";
            Integer pid = parse(stripPidPrefix(valueAt(row, 0)), prefix + "PID", MIN_PID, MAX_PID, errors);
            Integer arrival = parse(valueAt(row, 1), prefix + "Arrival time", MIN_ARRIVAL, MAX_ARRIVAL, errors);
            Integer burst = parse(valueAt(row, 2), prefix + "Burst time", MIN_BURST, MAX_BURST, errors);
            Integer priority = requiresPriority
                ? parse(valueAt(row, 3), prefix + "Priority", MIN_PRIORITY, MAX_PRIORITY, errors)
                : null;

            if (pid != null) {
                pidRows.computeIfAbsent(pid, key -> new ArrayList<>()).add(i + 1);
            }
            if (pid == null || arrival == null || burst == null || (requiresPriority && priority == null)) continue;
            processes.add(requiresPriority
                ? new CpuProcess(pid, arrival, burst, priority)
                : new CpuProcess(pid, arrival, burst));
        }

        for (Map.Entry<Integer, List<Integer>> entry : pidRows.entrySet()) {
            if (entry.getValue().size() > 1) {
                errors.add("PID " + entry.getKey() + " is used more than once (rows " + joinRows(entry.getValue()) + ").");
            }
        }

        if (!errors.isEmpty()) return new CpuValidationResult(false, null, errors);
        return new CpuValidationResult(true, processes, errors, timeQuantum == null ? 0 : timeQuantum);
    }

    private static Integer parse(String text, String field, int min, int max, List<String> errors) {
        if (text.isEmpty()) {
            errors.add(field + " is required.");
            return null;
        }
        if (!text.matches("-?\\d+")) {
            errors.add(field + " must be a whole number (you entered \"" + text + "\").");
            return null;
        }
        if (text.startsWith("-")) {
            errors.add(field + " cannot be negative (you entered " + text + ").");
            return null;
        }
        String digits = text.replaceFirst("^0+(?=\\d)", "");
        int value = (digits.length() > MAX_DIGITS) ? Integer.MAX_VALUE : Integer.parseInt(digits);
        if (value < min || value > max) {
            errors.add(field + " must be between " + min + " and " + max + " (you entered " + text + ").");
            return null;
        }
        return value;
    }

    private static String valueAt(String[] row, int column) {
        if (row == null || column >= row.length || row[column] == null) return "";
        return row[column].trim();
    }

    private static String stripPidPrefix(String text) {
        return (text.length() > 1 && (text.charAt(0) == 'P' || text.charAt(0) == 'p')) ? text.substring(1).trim() : text;
    }

    private static String joinRows(List<Integer> rows) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < rows.size(); i++) {
            if (i > 0) builder.append(", ");
            builder.append(rows.get(i));
        }
        return builder.toString();
    }
}
