package design_patterns;

public class command_pattern {
    public static void main(String[] args) {
        TV tv = new TV();
        Command on = new TurnOnCommand(tv);
        Command off = new TurnOffCommand(tv);
        RemoteControl remote = new RemoteControl();
        remote.setCommand(on);
        remote.pressButton();
    }
}

interface Command {
    void execute();
}

class TV {
    public void turnOn() {
        System.out.println("TV is turned on");
    }
    public void turnOff() {
        System.out.println("TV is turned off");
    }
    public void volUp() {
        System.out.println("TV is vol up");
    }
    public void volDown() {
        System.out.println("TV is vol down");
    }
}

class TurnOnCommand implements Command {
    private TV tv;
    public TurnOnCommand(TV tv) {
        this.tv = tv;
    }
    @Override
    public void execute() {
        tv.turnOn();
    }
}

class TurnOffCommand implements Command {
    private TV tv;

    public TurnOffCommand(TV tv) {
        this.tv = tv;
    }

    @Override
    public void execute() {
        tv.turnOff();
    }
}

class RemoteControl {
    private Command command;

    public void setCommand(Command command) {
        this.command = command;
    }

    public void pressButton() {
        command.execute();
    }
}