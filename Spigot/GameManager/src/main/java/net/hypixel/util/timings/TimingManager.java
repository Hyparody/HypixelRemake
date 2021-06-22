package net.hypixel.util.timings;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TimingManager {
    private static Map<String, Long> timingCache = new ConcurrentHashMap<>();
    private static Map<String, AvgMeasure> timingData = new ConcurrentHashMap<>();

    public static void startTiming(String key) {
        timingCache.put(key, System.currentTimeMillis());
        timingData.putIfAbsent(key, new AvgMeasure());
    }

    public static void endTiming(String key) {
        timingData.putIfAbsent(key, new AvgMeasure());
        timingCache.putIfAbsent(key, System.currentTimeMillis());

        long ms = timingCache.get(key);
        ms = System.currentTimeMillis() - ms;
        timingData.get(key).addEntry(ms);
    }

    public static double getValue(String key) {
        timingData.putIfAbsent(key, new AvgMeasure());
        return timingData.get(key).getAvg();
    }
}
