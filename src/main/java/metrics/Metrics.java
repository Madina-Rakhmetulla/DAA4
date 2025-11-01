package metrics;

public interface Metrics {
    void start();
    void stop();
    void inc(String key);
    void add(String key, long delta);
    long timeMillis();
    long get(String key);
}