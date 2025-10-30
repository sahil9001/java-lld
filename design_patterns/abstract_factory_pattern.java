package design_patterns;

public class abstract_factory_pattern {
    public static void main(String[] args) {
        VehicleFactory hondaFactory = new HondaFactory();
        Vehicle car = hondaFactory.createBike();
        car.drive();
    }
}

public interface Vehicle {
    void drive();
}

public class HondaCar implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving a honda car!");
    }
}
public class HondaBike implements Vehicle {
    @Override
    public void drive() {
        System.out.println("Driving a honda bike!");
    }
}


public interface VehicleFactory {
    public abstract Vehicle createCar();
    public abstract Vehicle createBike();
}

public class HondaFactory implements VehicleFactory {
    @Override
    public Vehicle createCar() {
        return new HondaCar();
    }
    @Override
    public Vehicle createBike() {
        return new HondaBike();
    }
}