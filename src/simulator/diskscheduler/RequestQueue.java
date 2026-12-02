package simulator.diskscheduler;

import java.util.*;
import java.util.stream.*;

public class RequestQueue implements Iterable<Integer> {

        private LinkedList<Integer> list;
        private boolean sortedAscending = false;
        private boolean sortedDescending = false;

        public RequestQueue() {
            list = new LinkedList<>();
        }

        public RequestQueue(LinkedList<Integer> values) {
            list = values;
        }

        public RequestQueue(int[] values) {
            list = Arrays.stream(values).boxed().collect(Collectors.toCollection(LinkedList::new));
        }

        public void sortAscending() {
            if (sortedAscending) return;
            Collections.sort(list);
            sortedAscending = true;
            sortedDescending = false;
        }

        public void sortDescending() {
            if (sortedDescending) return;
            Collections.sort(list, Collections.reverseOrder());
            sortedDescending = true;
            sortedAscending = false;
        }

        public void setValues(int[] values) {
            setUnsorted();
            list = Arrays.stream(values).boxed().collect(Collectors.toCollection(LinkedList::new));
        }

        public int[] toArray() {
            Integer[] objs = list.toArray(new Integer[0]);
            int[] result = new int[objs.length];
            for (int i = 0; i < result.length; i++) {
                result[i] = objs[i].intValue();
            }
            return result; 
        }

        public LinkedList<Integer> toList() {
            return list;
        }

        public int setValue(int index, int value) {
            setUnsorted();
            return list.set(index, value);
        }

        public int getFirstValue() {
            return list.peekFirst();
        }

        public int getLastValue() {
            return  list.peekLast();
        }

        public int getValue(int index) {
            return list.get(index);
        }

        public int removeValue(int index) {
            return list.remove(index);
        }

        public void queueValue(int value) {
            setUnsorted();
            list.add(value);
        }

        public void addValueFirst(int value) {
            setUnsorted();
            list.addFirst(value);
        }

        public void queueValues(int[] values) {
            setUnsorted();
            for (int value : values) {
                list.add(value);
            }
        }

        public int size() {
            if (list.isEmpty()) {
                return  0;
            }
            return list.size();
        }

        public boolean isEmpty() {
            return list.isEmpty();
        }

        @Override
        public RequestQueue clone() {
            return new RequestQueue(toArray());
        }

        @Override
        public String toString() {
            return list.toString();
        }

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {
                private int index = 0;

                @Override
                public boolean hasNext() {
                    return index < list.size();
                }

                @Override
                public Integer next() {
                    return list.get(index++);
                }
            };
        }

        private void setUnsorted() {
            sortedAscending = false;
            sortedDescending = false;
        }
    }

