package design_patterns;
import java.util.*;

public class composite_pattern {
    public static void main(String[] args) {
        Light light = new Light();
        Fan fan = new Fan();
        AC ac = new AC();
        Room room = new Room();

        room.addAppliance(light);
        room.addAppliance(fan);
        room.addAppliance(ac);

        Floor floor = new Floor();
        floor.addRoom(room);
        floor.on();
    }
}


interface HouseComponent {
    void on();
    void off();
}

public class Light implements HouseComponent {
    @Override
    public void on() {
        System.out.println("light turned on");
    }
    @Override
    public void off() {
        System.out.println("light turned off");
    }
}

public class Fan implements HouseComponent {
    @Override
    public void on() {
        System.out.println("fan turned on");
    }
    @Override
    public void off() {
        System.out.println("fan turned off");
    }
}

public class AC implements HouseComponent {
    @Override
    public void on() {
        System.out.println("ac turned on");
    }
    @Override
    public void off() {
        System.out.println("ac turned off");
    }
}

public class Room implements HouseComponent {
    private List<HouseComponent> appliances = new ArrayList<>();

    public void addAppliance(HouseComponent item) {
        appliances.add(item);
    }
    public void removeAppliance(HouseComponent item) {
        appliances.remove(item);
    }
    
    @Override 
    public void on() {
        for(HouseComponent item: appliances) {
            item.on();
        }
    }
    @Override 
    public void off() {
        for(HouseComponent item: appliances) {
            item.off();
        }
    }
}


public class Floor implements HouseComponent {
    private List<HouseComponent> rooms = new ArrayList<>();

    public void addRoom(HouseComponent room) {
        rooms.add(room);
    }
    public void removeRoom(HouseComponent room) {
        rooms.remove(room);
    }
    
    @Override 
    public void on() {
        for(HouseComponent room: rooms) {
            room.on();
        }
    }
    @Override 
    public void off() {
        for(HouseComponent room: rooms) {
            room.off();
        }
    }
}


