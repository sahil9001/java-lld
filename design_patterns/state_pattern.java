package design_patterns;


// State Interface
interface VendingMachineState {
    void insertMoney(VendingMachine context);
    void pressButton(VendingMachine context);
    void dispense(VendingMachine context);
}

// Concrete State: Idle (waiting for money)
class IdleState implements VendingMachineState {
    @Override
    public void insertMoney(VendingMachine context) {
        System.out.println("Money inserted. Ready to select item.");
        context.setState(new HasMoneyState());
    }

    @Override
    public void pressButton(VendingMachine context) {
        System.out.println("Please insert money first!");
    }

    @Override
    public void dispense(VendingMachine context) {
        System.out.println("Cannot dispense without payment.");
    }
}

// Concrete State: HasMoney
class HasMoneyState implements VendingMachineState {
    @Override
    public void insertMoney(VendingMachine context) {
        System.out.println("Money already inserted. Please select your item.");
    }

    @Override
    public void pressButton(VendingMachine context) {
        System.out.println("Item selected. Dispensing...");
        context.setState(new DispenseState());
    }

    @Override
    public void dispense(VendingMachine context) {
        System.out.println("Press button to dispense item.");
    }
}

// Concrete State: Dispense
class DispenseState implements VendingMachineState {
    @Override
    public void insertMoney(VendingMachine context) {
        System.out.println("Please wait, dispensing in progress...");
    }

    @Override
    public void pressButton(VendingMachine context) {
        System.out.println("Already dispensing your item...");
    }

    @Override
    public void dispense(VendingMachine context) {
        System.out.println("Item dispensed. Thank you!");
        context.setState(new IdleState());
    }
}

// Context
class VendingMachine {
    private VendingMachineState currentState;

    public VendingMachine() {
        currentState = new IdleState(); // Initial state
    }

    public void setState(VendingMachineState state) {
        this.currentState = state;
    }

    public void insertMoney() {
        currentState.insertMoney(this);
    }

    public void pressButton() {
        currentState.pressButton(this);
    }

    public void dispense() {
        currentState.dispense(this);
    }
}

// Client
public class state_pattern {
    public static void main(String[] args) {
        VendingMachine machine = new VendingMachine();

        machine.insertMoney();   // Goes to HasMoneyState
        machine.pressButton();   // Goes to DispenseState
        machine.dispense();      // Goes back to IdleState

        System.out.println("\n--- Trying without money ---");
        machine.pressButton();   // Invalid
        machine.dispense();      // Invalid
    }
}
