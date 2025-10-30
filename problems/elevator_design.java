package lld;
import java.util.*;

enum Direction { 
    UP, DOWN, IDLE;
}

class Request {
    int floor;
    Direction direction;
    Request(int floor, Direction direction) {
        this.floor = floor;
        this.direction = direction;
    }
}

// Interface for elevator state
interface ElevatorState {
    void move(Elevator elevator);
    void openDoor(Elevator elevator);
    void closeDoor(Elevator elevator);
}

class IdleState implements ElevatorState {
    public void move(Elevator elevator) {
        if(!elevator.upRequests.isEmpty()){
            elevator.setState(new MovingUpState());
            elevator.direction = Direction.UP;
        } else if(!elevator.downRequests.isEmpty()) {
            elevator.setState(new MovingDownState());
            elevator.direction = Direction.DOWN;
        }
    }

    public void openDoor(Elevator e) { System.out.println("Doors already closed in Idle"); }
    public void closeDoor(Elevator e) { System.out.println("Already closed"); }
}

class MovingUpState implements ElevatorState {
    public void move(Elevator elevator) {
        if(elevator.currentFloor < elevator.upRequests.peek()) {
            elevator.currentFloor++;
        }
        if(elevator.currentFloor == elevator.upRequests.peek()) {
            elevator.upRequests.poll();
            elevator.setState(new DoorOpenState());
            elevator.openDoor(elevator);
        }
    }
    public void openDoor(Elevator e) { System.out.println("Doors can't be opened in moving state"); }
    public void closeDoor(Elevator e) { System.out.println("Already closed"); }
}

class MovingDownState implements ElevatorState {
    public void move(Elevator elevator) {
        if(elevator.currentFloor > elevator.downRequests.peek()) {
            elevator.currentFloor--;
        }
        if(elevator.currentFloor == elevator.downRequests.peek()) {
            elevator.downRequests.poll();
            elevator.setState(new DoorOpenState());
            elevator.openDoor(elevator);
        }
    }
    public void openDoor(Elevator elevator) { System.out.println("Doors can't be opened in moving state"); }
    public void closeDoor(Elevator elevator) { System.out.println("Already closed"); }
}

class DoorOpenState implements ElevatorState {
    public void move(Elevator e) { System.out.println("Cannot move while door open!"); }
    public void openDoor(Elevator e) { System.out.println("Door opening..."); }
    public void closeDoor(Elevator e) {
        System.out.println("Door closing...");
        e.setState(new IdleState());
    }
}


class Elevator {
    public ElevatorState state;
    public int currentFloor;
    public Queue<Integer> upRequests = new LinkedList<>();
    public Queue<Integer> downRequests = new LinkedList<>();
    public Direction direction;

    public Elevator() {
        this.currentFloor = 0;
        this.direction = Direction.IDLE;
        this.state = new IdleState();
        this.upRequests = new PriorityQueue<>();
        this.downRequests = new PriorityQueue<>(Collections.reverseOrder());
    }

    public void setState(ElevatorState state) {
        this.state = state;
    }

    public void addRequest(Request req) {
        if(req.direction == Direction.UP) {
            upRequests.add(req.floor);
        } else if(req.direction == Direction.DOWN) {
            downRequests.add(req.floor);
        }
        if (state instanceof IdleState)
            state.move(this);
    }      
    public void step() {
        state.move(this);
    }

    public void openDoor() { state.openDoor(this); }
    public void closeDoor() { state.closeDoor(this); }
}


class ElevatorController {
    private List<Elevator> elevators;
    ElevatorController(int n) {
        elevators = new ArrayList<>();
        for(int i = 0; i < n; i++) {
            elevators.add(new Elevator());
        }
    }

    public void handleRequest(Request req) {
        Elevator chosen = elevators.get(0);
        int minDistance = Integer.MAX_VALUE;
        for (Elevator e : elevators) {
            int distance = Math.abs(e.currentFloor - req.floor);
            if (distance < minDistance) {
                minDistance = distance;
                chosen = e;
            }
        }
        chosen.addRequest(req);
    }
}