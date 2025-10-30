package design_patterns;

public class builder {
    public static void main(String[] args) {
        CarBuilder sportsCarBuilder = new SportsCarBuilder();
        CarDirector director = new CarDirector(sportsCarBuilder);
        Car car = director.constructCar();

        car.printCar();

    }
}

public class Car {
    private int seats;
    private int wheels;
    private String carName;
    
    public void setSeats(int seats) {
        this.seats = seats;
    }

    public void setWheels(int wheels) {
        this.wheels = wheels;
    }

    public void setCarName(String carName) {
        this.carName = carName;
    }

    public void printCar() {
        System.out.println(this.wheels + " " + this.seats + " " + this.carName);
    }
}

public interface CarBuilder {
    void buildSeats();
    void buildWheels();
    void buildCarName();
    Car getCar();
}

public class SportsCarBuilder implements CarBuilder {
    private Car car = new Car();
    @Override
    public void buildSeats() {
        car.setSeats(5);
    }

    @Override
    public void buildWheels() {
        car.setWheels(10);
    }

    @Override
    public void buildCarName() {
        car.setCarName("Mazda Sport");
    }

    @Override
    public Car getCar() {
        return this.car;
    }
}

public class CarDirector {
    private CarBuilder builder;

    public CarDirector(CarBuilder builder) {
        this.builder = builder;
    }

    public Car constructCar() {
        builder.buildCarName();
        builder.buildSeats();
        builder.buildWheels();
        return builder.getCar();
    }
}

