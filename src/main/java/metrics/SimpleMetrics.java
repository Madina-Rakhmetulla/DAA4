package metrics;

import java.util.HashMap;
import java.util.Map;

public class SimpleMetrics implements Metrics {
    private long t0, t1;
    private final Map<String, Long> counters = new HashMap<>();

    @Override public void start() { t0 = System.nanoTime(); }
    @Override public void stop()  { t1 = System.nanoTime(); }
    @Override public void inc(String key) { add(key,1); }
    @Override public void add(String key, long delta) { counters.put(key, counters.getOrDefault(key,0L)+delta); }
    @Override public long timeMillis() { return Math.round((t1 - t0)/1e6); }
    @Override public long get(String key) { return counters.getOrDefault(key,0L); }

    @Override public String toString() {
        return "timeMs=" + timeMillis() + " " + counters;
    }
}