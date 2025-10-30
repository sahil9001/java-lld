// Request class (can have more fields)
class Request {
    String username;
    String password;
    String data;

    public Request(String username, String password, String data) {
        this.username = username;
        this.password = password;
        this.data = data;
    }
}

// ----------- Handler Interface -----------
interface Handler {
    Handler setNext(Handler next);
    void handle(Request request);
}

// ----------- Abstract Handler (Base class) -----------
abstract class AbstractHandler implements Handler {
    protected Handler next;

    public Handler setNext(Handler next) {
        this.next = next;
        return next; // allows chaining
    }

    protected void forward(Request request) {
        if (next != null) next.handle(request);
    }
}

// ----------- Concrete Handlers -----------

class AuthHandler extends AbstractHandler {
    @Override
    public void handle(Request request) {
        if ("admin".equals(request.username) && "1234".equals(request.password)) {
            System.out.println("[AuthHandler] Authentication successful ✅");
            forward(request);
        } else {
            System.out.println("[AuthHandler] Authentication failed ❌");
        }
    }
}

class DataValidationHandler extends AbstractHandler {
    @Override
    public void handle(Request request) {
        if (request.data == null || request.data.isEmpty()) {
            System.out.println("[DataValidationHandler] Invalid data ❌");
        } else {
            System.out.println("[DataValidationHandler] Data validated ✅");
            forward(request);
        }
    }
}

class LoggingHandler extends AbstractHandler {
    @Override
    public void handle(Request request) {
        System.out.println("[LoggingHandler] Logging request for user: " + request.username);
        forward(request);
    }
}

// ----------- Client / Main -----------

public class ChainOfResponsibilityDemo {
    public static void main(String[] args) {
        // Build the chain
        Handler auth = new AuthHandler();
        Handler validate = new DataValidationHandler();
        Handler log = new LoggingHandler();

        auth.setNext(validate).setNext(log);

        // Create requests
        Request req1 = new Request("admin", "1234", "Process this data");
        Request req2 = new Request("user", "wrong", "Test data");

        // Pass requests to first handler
        System.out.println("---- Request 1 ----");
        auth.handle(req1);

        System.out.println("\n---- Request 2 ----");
        auth.handle(req2);
    }
}
