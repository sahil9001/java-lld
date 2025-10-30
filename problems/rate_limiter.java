import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// ---------- MODEL ----------
class Request {
    String userId;
    long timestamp;

    public Request(String userId) {
        this.userId = userId;
        this.timestamp = System.currentTimeMillis();
    }

    public String getUserId() { return userId; }
    public long getTimestamp() { return timestamp; }
}

// ---------- INTERFACE ----------
interface RateLimiter {
    boolean allowRequest(String userId);
}

// ---------- DISTRIBUTED STORE (SIMULATION) ----------
interface DistributedStore {
    long get(String key);
    void set(String key, long value);
    void increment(String key);
    void reset(String key);
}

class InMemoryDistributedStore implements DistributedStore {
    private final Map<String, Long> store = new ConcurrentHashMap<>();

    @Override
    public synchronized long get(String key) {
        return store.getOrDefault(key, 0L);
    }

    @Override
    public synchronized void set(String key, long value) {
        store.put(key, value);
    }

    @Override
    public synchronized void increment(String key) {
        store.put(key, get(key) + 1);
    }

    @Override
    public synchronized void reset(String key) {
        store.remove(key);
    }
}

// ---------- FIXED WINDOW RATE LIMITER ----------
class FixedWindowRateLimiter implements RateLimiter {
    private final int maxRequests;
    private final long windowSizeInMillis;
    private final DistributedStore store;

    // store keys: "user:<id>:count", "user:<id>:windowStart"
    public FixedWindowRateLimiter(int maxRequests, int windowSizeInSeconds, DistributedStore store) {
        this.maxRequests = maxRequests;
        this.windowSizeInMillis = windowSizeInSeconds * 1000L;
        this.store = store;
    }

    @Override
    public synchronized boolean allowRequest(String userId) {
        long now = System.currentTimeMillis();
        String countKey = "user:" + userId + ":count";
        String windowKey = "user:" + userId + ":windowStart";

        long windowStart = store.get(windowKey);
        if (windowStart == 0L) {
            // first request in a new window
            store.set(windowKey, now);
            store.set(countKey, 1);
            return true;
        }

        if (now - windowStart < windowSizeInMillis) {
            long count = store.get(countKey);
            if (count < maxRequests) {
                store.increment(countKey);
                return true;
            } else {
                return false; // limit exceeded
            }
        } else {
            // window expired → reset
            store.set(windowKey, now);
            store.set(countKey, 1);
            return true;
        }
    }
}

// ---------- TOKEN BUCKET RATE LIMITER ----------
class TokenBucketRateLimiter implements RateLimiter {
    private final int capacity;
    private final double refillRatePerSecond; // tokens per second
    private final Map<String, Double> tokens = new ConcurrentHashMap<>();
    private final Map<String, Long> lastRefillTime = new ConcurrentHashMap<>();

    public TokenBucketRateLimiter(int capacity, double refillRatePerSecond) {
        this.capacity = capacity;
        this.refillRatePerSecond = refillRatePerSecond;
    }

    @Override
    public synchronized boolean allowRequest(String userId) {
        long now = System.currentTimeMillis();
        tokens.putIfAbsent(userId, (double) capacity);
        lastRefillTime.putIfAbsent(userId, now);

        double currentTokens = tokens.get(userId);
        long lastTime = lastRefillTime.get(userId);
        double newTokens = ((now - lastTime) / 1000.0) * refillRatePerSecond;
        currentTokens = Math.min(capacity, currentTokens + newTokens);

        if (currentTokens >= 1) {
            tokens.put(userId, currentTokens - 1);
            lastRefillTime.put(userId, now);
            return true;
        } else {
            lastRefillTime.put(userId, now);
            tokens.put(userId, currentTokens);
            return false;
        }
    }
}

// ---------- RATE LIMITER SERVICE ----------
class RateLimiterService {
    private final RateLimiter limiter;

    public RateLimiterService(RateLimiter limiter) {
        this.limiter = limiter;
    }

    public void handleRequest(Request request) {
        if (limiter.allowRequest(request.getUserId())) {
            System.out.println("✅ Allowed for user " + request.getUserId());
        } else {
            System.out.println("❌ Blocked for user " + request.getUserId());
        }
    }
}

// ---------- MAIN CLIENT ----------
public class rate_limiter {
    public static void main(String[] args) throws InterruptedException {
        // Distributed store (simulating Redis)
        DistributedStore store = new InMemoryDistributedStore();

        // Choose algorithm (Fixed Window or Token Bucket)
        RateLimiter fixedWindowLimiter = new FixedWindowRateLimiter(5, 10, store);
        RateLimiter tokenBucketLimiter = new TokenBucketRateLimiter(5, 1.0);

        RateLimiterService service = new RateLimiterService(fixedWindowLimiter);

        System.out.println("=== Distributed Rate Limiter Simulation ===");
        for (int i = 1; i <= 8; i++) {
            service.handleRequest(new Request("user123"));
            Thread.sleep(1000);
        }
    }
}
