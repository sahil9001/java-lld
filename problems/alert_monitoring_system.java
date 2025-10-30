// Base Handler
interface AlertHandler {
    void setNext(AlertHandler next);
    void handle(Alert alert);
}

abstract class BaseAlertHandler implements AlertHandler {
    protected AlertHandler next;
    public void setNext(AlertHandler next) { this.next = next; }
    protected void forward(Alert alert) {
        if (next != null) next.handle(alert);
    }
}

// ----- Concrete Handlers -----
class ValidationHandler extends BaseAlertHandler {
    public void handle(Alert alert) {
        if (alert.getType() == null || alert.getSensorValue() == null) {
            System.out.println("[Validation] Invalid alert ❌");
            return;
        }
        System.out.println("[Validation] Alert validated ✅");
        forward(alert);
    }
}

class EnrichmentHandler extends BaseAlertHandler {
    public void handle(Alert alert) {
        alert.setTimestamp(System.currentTimeMillis());
        alert.setSeverity(alert.calculateSeverity());
        System.out.println("[Enrichment] Added metadata (severity=" + alert.getSeverity() + ")");
        forward(alert);
    }
}

class NotificationHandler extends BaseAlertHandler {
    public void handle(Alert alert) {
        System.out.println("[Notification] 🚨 Sent alert notification for ID: " + alert.getId());
        forward(alert);
    }
}

class PersistenceHandler extends BaseAlertHandler {
    public void handle(Alert alert) {
        System.out.println("[Persistence] 💾 Alert saved to database/logs");
        forward(alert);
    }
}

// ----- Domain Class -----
class Alert {
    private final String id;
    private final String type; // e.g., "Temperature", "Pressure"
    private final Double sensorValue;
    private long timestamp;
    private String severity;

    private final double lowerThreshold;
    private final double upperThreshold;

    public Alert(String id, String type, Double sensorValue, double lowerThreshold, double upperThreshold) {
        this.id = id;
        this.type = type;
        this.sensorValue = sensorValue;
        this.lowerThreshold = lowerThreshold;
        this.upperThreshold = upperThreshold;
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public Double getSensorValue() { return sensorValue; }
    public long getTimestamp() { return timestamp; }
    public String getSeverity() { return severity; }

    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String calculateSeverity() {
        if (sensorValue < lowerThreshold) return "LOW";
        if (sensorValue > upperThreshold) return "HIGH";
        return "NORMAL";
    }
}

// ----- Client -----
public class alert_monitoring_system {
    public static void main(String[] args) {
        // Create handlers
        AlertHandler validation = new ValidationHandler();
        AlertHandler enrichment = new EnrichmentHandler();
        AlertHandler notification = new NotificationHandler();
        AlertHandler persistence = new PersistenceHandler();

        // Chain them together
        validation.setNext(enrichment);
        enrichment.setNext(notification);
        notification.setNext(persistence);

        // Create a test alert
        Alert alert = new Alert("A-1001", "Temperature", 75.0, 30.0, 70.0);

        // Start the chain
        validation.handle(alert);
    }
}
