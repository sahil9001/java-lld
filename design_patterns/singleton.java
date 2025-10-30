package design_patterns;

public class singleton {
    public static void main(String[] args) {
        Singleton entity = Singleton.getInstance();
        entity.printInstance();
    }
}


class Singleton {
    private static Singleton instance = null;

    private Singleton() {
        
    }
    public void printInstance() {
        System.out.println("This is an instance");
    }
    public static Singleton getInstance() {
        if(instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}