package design_patterns;
import java.util.*;

public class observer_pattern {
    public static void main(String[] args) {
        Publisher channel = new YoutubeChannel();
        Subscriber youtubeSub = new YoutubeSubscriber();
        Subscriber appleSub = new AppleSubscriber();
        channel.addSubscriber(youtubeSub);
        channel.addSubscriber(appleSub);
        channel.sendNotification();
        System.out.println("------------------------");
        channel.removeSubscriber(youtubeSub);
        channel.sendNotification();
    }
}

// Subscriber
interface Subscriber {
    void update();
}
// Publisher
interface Publisher {
    void addSubscriber(Subscriber subscriber);
    void removeSubscriber(Subscriber subscriber);
    void sendNotification();
}

public class YoutubeChannel implements Publisher {
    List<Subscriber> subscribers;

    YoutubeChannel() {
        this.subscribers = new ArrayList<>();
    }
    @Override
    public void addSubscriber(Subscriber subscriber) {
        this.subscribers.add(subscriber);
    }
    @Override
    public void removeSubscriber(Subscriber subscriber) {
        if(this.subscribers.contains(subscriber)) {
            this.subscribers.remove(subscriber);
        }
    }
    @Override
    public void sendNotification() {
        for(Subscriber sub : subscribers) {
            sub.update();
        }
    }
}

public class YoutubeSubscriber implements Subscriber {
    @Override
    public void update() {
        System.out.println("Youtube sub updated");
    }
}


public class AppleSubscriber implements Subscriber {
    @Override
    public void update() {
        System.out.println("Apple sub updated");
    }
}
