package simulator.diskscheduler;

import java.util.*;

public class DiskStateValidator {

    public static class DiskValidationResult {

        public final boolean isValid;
        public final DiskState input;
        public final List<String> errorMessages;

        public DiskValidationResult(boolean isValid, DiskState input, List<String> errorMessages) {
            this.isValid = isValid;
            this.input = input;
            this.errorMessages = errorMessages;
        }
    }

    private static final class Parser {

        static StringTokenizer tokenize(String requestQueque) {
            String requestText = requestQueque == null ? "" : requestQueque.trim();
            return new StringTokenizer(requestText, ", \t\r\n");
        }

        static Integer parse(String raw, String field, int min, Integer max, List<String> errors) {
            String text = raw == null ? "" : raw.trim();
            if (text.isEmpty()) {
                errors.add(field + " is required.");
                return null;
            }

            int start = 0;
            if (text.charAt(0) == '-') {
                start = 1;
                if (start == text.length()) {
                    errors.add(field + " must be a whole number (you entered \"" + text + "\").");
                    return null;
                }
            } else if (text.charAt(0) == '+') {
                errors.add(field + " must be a whole number (you entered \"" + text + "\").");
                return null;
            }

            for (int i = start; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < '0' || c > '9') {
                    errors.add(field + " must be a whole number (you entered \"" + text + "\").");
                    return null;
                }
            }

            if (start == 1) {
                errors.add(field + " cannot be negative (you entered " + text + ").");
                return null;
            }

            int firstNonZero = 0;
            while (firstNonZero < text.length() - 1 && text.charAt(firstNonZero) == '0') {
                firstNonZero++;
            }
            String digits = text.substring(firstNonZero);

            if (digits.length() > 10) {
                errors.add(field + " is too large (you entered " + text + ").");
                return null;
            }

            long value = Long.parseLong(digits);
            if (value > Integer.MAX_VALUE) {
                errors.add(field + " is too large (you entered " + text + ").");
                return null;
            }

            return checkRange((int) value, text, field, min, max, errors);
        }

        static Integer checkRange(int value, String entered, String field, int min, Integer max, List<String> errors) {
            if (value < 0) {
                errors.add(field + " cannot be negative (you entered " + entered + ").");
                return null;
            }

            if (value < min) {
                errors.add(field + " must be greater than 0 (you entered " + entered + ").");
                return null;
            }

            if (max != null && value > max) {
                errors.add(field + " must be between " + min + " and " + max + " (you entered " + entered + ").");
                return null;
            }

            return value;
        }

        static Integer maxTrack(Integer size) {
            if (size == null || size < 1) {
                return null;
            }
            return size - 1;
        }

        static void checkRequestCount(int count, List<String> errors) {
            if (count == 0) {
                errors.add("Request queue must contain at least 1 request.");
            }
        }

        static void checkRequest(Integer value, int requestNumber, int min, Integer max, List<String> errors) {
            String field = "Request " + requestNumber;
            if (value == null) {
                errors.add(field + " is required.");
                return;
            }

            checkRange(value, String.valueOf(value), field, min, max, errors);
        }

        static void checkDirection(HeadDirection direction, boolean requiresDirection, List<String> errors) {
            if (requiresDirection && direction == null) {
                errors.add("Direction is required.");
            }
        }

        static int[] toIntArray(List<Integer> values) {
            int[] result = new int[values.size()];
            for (int i = 0; i < values.size(); i++) {
                result[i] = values.get(i);
            }
            return result;
        }

        static DiskValidationResult finish(List<String> errors, DiskState input) {
            if (!errors.isEmpty()) {
                return new DiskValidationResult(false, null, errors);
            }
            return new DiskValidationResult(true, input, errors);
        }
    }

    public static DiskValidationResult validate(String initialHead, String requestQueque, HeadDirection direction, boolean requiresDirection, String diskSize) {
        /*
            validation rules
             - Disk size: required, must be whole number, must be greater than 0.
             - Initial head: required, must be whole number, range can be from 0 to diskSize - 1.
             - Request queue: at least 1 request, separated by commas, spaces or new lines.
               Each is a whole number, range can be from 0 to diskSize - 1. Duplicates are allowed.
             - Direction: if requiresDirection is true, direction must not be null.
               If requiresDirection is false, don't check it, and pass it into the diskState as is.
             - Very large numbers count as out of range. Don't let Integer.parseInt throw.
             - If disk size is invalid, skip the upper limit checks, but still catch
               non-numeric and negative values.
             - Report every problem as a list of error messages.
             - If its valid: isValid = true, input = the parsed diskState, errorMessages = empty list.
             - If its invalid: isValid = false, input = null, errorMessages = all the problems.
             - You may use unit tests, and list all the messages for the User Manual.
             - Only edit this function for this problem
        */
        List<String> errors = new ArrayList<>();
        List<Integer> parsedRequests = new ArrayList<>();

        Integer size = Parser.parse(diskSize, "Disk size", 1, null, errors);
        Integer maxTrack = Parser.maxTrack(size);
        Integer head = Parser.parse(initialHead, "Initial head", 0, maxTrack, errors);

        StringTokenizer tokenizer = Parser.tokenize(requestQueque);
        if (!tokenizer.hasMoreTokens()) {
            Parser.checkRequestCount(0, errors);
        } else {
            int requestNumber = 1;
            while (tokenizer.hasMoreTokens()) {
                Integer request = Parser.parse(tokenizer.nextToken(), "Request " + requestNumber, 0, maxTrack, errors);
                if (request != null) {
                    parsedRequests.add(request);
                }
                requestNumber++;
            }
        }

        Parser.checkDirection(direction, requiresDirection, errors);

        if (!errors.isEmpty()) {
            return Parser.finish(errors, null);
        }
        int[] parsedRequestsValues = Parser.toIntArray(parsedRequests);
        DiskState input = new DiskState(parsedRequestsValues, head, direction, size);
        return Parser.finish(errors, input);
    }

    public static DiskValidationResult validate(DiskState diskState, boolean requiresDirection) {
        /*
            validation rules
             - Disk size: required, must be whole number, must be greater than 0.
             - Initial head: required, must be whole number, range can be from 0 to diskSize - 1.
             - Request queue: at least 1 request, separated by commas, spaces or new lines.
               Each is a whole number, range can be from 0 to diskSize - 1. Duplicates are allowed.
             - Direction: if requiresDirection is true, direction must not be null.
               If requiresDirection is false, don't check it, and pass it into the diskState as is.
             - Very large numbers count as out of range. Don't let Integer.parseInt throw.
             - If disk size is invalid, skip the upper limit checks, but still catch
               non-numeric and negative values.
             - Report every problem as a list of error messages.
             - If its valid: isValid = true, input = the parsed diskState, errorMessages = empty list.
             - If its invalid: isValid = false, input = null, errorMessages = all the problems.
             - You may use unit tests, and list all the messages for the User Manual.
             - Only edit this function for this problem
        */
        List<String> errors = new ArrayList<>();
        Integer size = null;
        Integer maxTrack = null;
        Integer head = null;

        if (diskState == null) {
            errors.add("Disk size is required.");
            errors.add("Initial head is required.");
            errors.add("Request queue must contain at least 1 request.");
            Parser.checkDirection(null, requiresDirection, errors);
            return Parser.finish(errors, null);
        }

        size = diskState.diskSize;
        Parser.checkRange(size, String.valueOf(size), "Disk size", 1, null, errors);
        maxTrack = Parser.maxTrack(size);

        head = diskState.lastHead;
        Parser.checkRange(head, String.valueOf(head), "Initial head", 0, maxTrack, errors);

        if (diskState.requestQueue == null) {
            Parser.checkRequestCount(0, errors);
        } else {
            int requestNumber = 1;
            for (Integer request : diskState.requestQueue) {
                Parser.checkRequest(request, requestNumber, 0, maxTrack, errors);
                requestNumber++;
            }
            Parser.checkRequestCount(requestNumber - 1, errors);
        }

        Parser.checkDirection(diskState.headDirection, requiresDirection, errors);
        return Parser.finish(errors, diskState);
    }
}
