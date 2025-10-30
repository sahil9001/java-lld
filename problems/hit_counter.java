package lld;

public interface hit_counter {
    
}


import java.util.*;

class HitCounter {
    private Queue<Integer> hits = new LinkedList<>();
    private final int WINDOW_SIZE = 300;

    public void hit(int timestamp) {
        hits.offer(timestamp);
    }

    public int getHits(int timestamp) {
        while (!hits.isEmpty() && timestamp - hits.peek() >= WINDOW_SIZE) {
            hits.poll();
        }
        return hits.size();
    }
}

class PageHitService {
    private Map<String, HitCounter> pageCounters = new HashMap<>();

    // Record a hit for a specific page
    public void recordHit(String pageId, int timestamp) {
        pageCounters.putIfAbsent(pageId, new HitCounter());
        pageCounters.get(pageId).hit(timestamp);
    }

    // Get hits in last 5 minutes for a specific page
    public int getHits(String pageId, int timestamp) {
        if (!pageCounters.containsKey(pageId)) return 0;
        return pageCounters.get(pageId).getHits(timestamp);
    }

    // Optional: get total hits across all pages
    public int getTotalHits(int timestamp) {
        int total = 0;
        for (HitCounter counter : pageCounters.values()) {
            total += counter.getHits(timestamp);
        }
        return total;
    }
}
