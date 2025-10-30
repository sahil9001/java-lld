package lld;
import java.util.*;
public class parking_lot {
    
}


// ENUMS
enum VehicleType {
    CAR, BIKE, TRUCK;
}

// VEHICLE
abstract class Vehicle {
    private String number;
    private VehicleType type;
    public Vehicle(String number, VehicleType type) {
        this.number = number;
        this.type = type;
    }
    public String getNumber() { return number; }
    public VehicleType getType() { return type; }
}

class Car extends Vehicle {
    public Car(String number) { super(number, VehicleType.CAR); }
}

class Bike extends Vehicle {
    public Bike(String number) { super(number, VehicleType.BIKE); }
}

// PARKING SPOT
class ParkingSpot {
    private String id;
    private VehicleType type;
    private boolean isFree;
    private Vehicle vehicle;

    public ParkingSpot(String id, VehicleType type) {
        this.id = id;
        this.type = type;
        this.isFree = true;
    }

    public boolean isFree() { return isFree; }
    public VehicleType getType() { return type; }
    public String getId() { return id; }

    public boolean park(Vehicle v) {
        if (!isFree || v.getType() != this.type) return false;
        this.vehicle = v;
        this.isFree = false;
        return true;
    }

    public void unpark() {
        this.vehicle = null;
        this.isFree = true;
    }

    public Vehicle getVehicle() { return vehicle; }
}

// PARKING FLOOR
class ParkingFloor {
    private int floorNumber;
    private List<ParkingSpot> spots;

    public ParkingFloor(int floorNumber, List<ParkingSpot> spots) {
        this.floorNumber = floorNumber;
        this.spots = spots;
    }

    public List<ParkingSpot> getFreeSpots(VehicleType type) {
        List<ParkingSpot> freeSpots = new ArrayList<>();
        for (ParkingSpot spot : spots) {
            if (spot.isFree() && spot.getType() == type) freeSpots.add(spot);
        }
        return freeSpots;
    }

    public List<ParkingSpot> getSpots() { return spots; }
}

// PARKING STRATEGY INTERFACE
interface ParkingStrategy {
    ParkingSpot findSpot(List<ParkingFloor> floors, VehicleType type);
}

// NEAREST SPOT STRATEGY
class NearestSpotStrategy implements ParkingStrategy {
    @Override
    public ParkingSpot findSpot(List<ParkingFloor> floors, VehicleType type) {
        for (ParkingFloor floor : floors) {
            for (ParkingSpot spot : floor.getSpots()) {
                if (spot.isFree() && spot.getType() == type) {
                    return spot;
                }
            }
        }
        return null;
    }
}

// PARKING TICKET
class ParkingTicket {
    private String ticketId;
    private Vehicle vehicle;
    private ParkingSpot spot;
    private Date issuedAt;

    public ParkingTicket(Vehicle vehicle, ParkingSpot spot) {
        this.ticketId = UUID.randomUUID().toString();
        this.vehicle = vehicle;
        this.spot = spot;
        this.issuedAt = new Date();
    }

    public String getTicketId() { return ticketId; }
    public Vehicle getVehicle() { return vehicle; }
    public ParkingSpot getSpot() { return spot; }
}

// PARKING LOT SINGLETON
class ParkingLot {
    private static ParkingLot instance;
    private List<ParkingFloor> floors;
    private ParkingStrategy strategy;
    private Map<String, ParkingTicket> activeTickets;

    private ParkingLot(List<ParkingFloor> floors, ParkingStrategy strategy) {
        this.floors = floors;
        this.strategy = strategy;
        this.activeTickets = new HashMap<>();
    }

    public static ParkingLot getInstance(List<ParkingFloor> floors, ParkingStrategy strategy) {
        if (instance == null) instance = new ParkingLot(floors, strategy);
        return instance;
    }

    public ParkingTicket parkVehicle(Vehicle v) {
        ParkingSpot spot = strategy.findSpot(floors, v.getType());
        if (spot == null) {
            System.out.println("No available spot for " + v.getType());
            return null;
        }
        spot.park(v);
        ParkingTicket ticket = new ParkingTicket(v, spot);
        activeTickets.put(v.getNumber(), ticket);
        return ticket;
    }

    public void unparkVehicle(String vehicleNumber) {
        ParkingTicket ticket = activeTickets.remove(vehicleNumber);
        if (ticket == null) {
            System.out.println("Vehicle not found");
            return;
        }
        ticket.getSpot().unpark();
    }

    public void searchVehicle(String vehicleNumber) {
        ParkingTicket ticket = activeTickets.get(vehicleNumber);
        if (ticket == null) {
            System.out.println("Vehicle not found");
        } else {
            System.out.println("Vehicle parked at spot: " + ticket.getSpot().getId());
        }
    }

    public int countFreeSpots(int floorNumber, VehicleType type) {
        ParkingFloor floor = floors.get(floorNumber);
        return floor.getFreeSpots(type).size();
    }
}
