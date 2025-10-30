package design_patterns;

public class factory_pattern {
    public static void main(String[] args) {
        Vehicle vehicle = VehicleFactory.getVehicle("car");
        vehicle.drive();
    }
}


// Make a factory of car, truck, bicycle

public interface Vehicle {
    void drive();
}

class Car implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving a car!");
    }
}

class Truck implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving a truck!");
    }
}

class Bike implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving a bike!");
    }
}

public class VehicleFactory {
    public static Vehicle getVehicle(String type) {
        if(type == null) {
            return null;
        }
        switch(type) {
            case "car":
                return new Car();
            case "bike":
                return new Bike();
            case "truck":
                return new Truck();
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
}