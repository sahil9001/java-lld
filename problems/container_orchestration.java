package lld;
import java.util.*;

public class container_orchestration {
    
}


class Container {
    private final String id;
    private final int memoryMb;
    private final int cpuUnits;

    public Container(String id, int memoryMb, int cpuUnits) {
        this.id = id;
        this.memoryMb = memoryMb;
        this.cpuUnits = cpuUnits;
    }

    public int getMemory() {
        return memoryMb;
    }
    public int getCPU() {
        return cpuUnits;
    }
}

class Machine {
    private final String id;
    private final int totalMemory; 
    private final int totalCpu;
    private final List<Container> containers = new ArrayList<>();
    int memoryUsed = 0;
    int cpuUsed = 0;

    public Machine(String id, int totalMemory, int totalCpu) {
        this.id = id;
        this.totalCpu = totalCpu;
        this.totalMemory = totalMemory;
    }

    public boolean canFit(Container c) {
        return ((cpuUsed + c.getCPU() <= totalCpu) && (memoryUsed + c.getMemory() <= memoryUsed));
    }

    public void startContainer(Container c) {
        if(canFit(c)) {
            containers.add(c);
            memoryUsed += c.getMemory();
            cpuUsed += c.getCPU();
        } else {
            throw new RuntimeException("Insufficient resources on " + id);
        }
    }

    public void stopContainer(Container c) {
        if(containers.contains(c)) {
            containers.remove(c);
            memoryUsed -= c.getMemory();
            cpuUsed -= c.getCPU();
        }
    }
    public int getFreeCpu() { return totalCpu - cpuUsed; }
    public int getFreeMemory() { return totalMemory - memoryUsed; }
    public String getId() { return id; }

    public String toString() {
        return "Machine{" + id + ", usedCpu=" + cpuUsed + "/" + totalCpu +
               ", usedMem=" + memoryUsed + "/" + totalMemory + "}";
    }
}

interface MachineSelectionStrategy {
    Machine selectMachine(List<Machine> machines, Container container);
}

class FirstFitStrategy implements MachineSelectionStrategy {
    public Machine selectMachine(List<Machine> machines, Container container) {
        for(Machine m: machines) {
            if(m.canFit(container)) return m;
        }
        return null;
    }
}

class LeastLoadedStrategy implements MachineSelectionStrategy {
    public Machine selectMachine(List<Machine> machines, Container container) {
        Machine best = null;
        int maxFreeCpu = -1;
        for(Machine m: machines) {
            if(m.canFit(container) && m.getFreeCpu() > maxFreeCpu) {
                best = m;
                maxFreeCpu = m.getFreeCpu();
            }
        }
        return best;
    }
}

class RoundRobinStrategy implements MachineSelectionStrategy {
    private int index = 0;

    @Override
    public Machine selectMachine(List<Machine> machines, Container container) {
        int n = machines.size();
        for (int i = 0; i < n; i++) {
            Machine m = machines.get(index);
            index = (index + 1) % n;
            if (m.canFit(container)) {
                return m;
            }
        }
        return null;
    }
}


class Orchestrator {
    private final List<Machine> machines = new ArrayList<>();
    private MachineSelectionStrategy strategy;

    Orchestrator(List<Machine> machines, MachineSelectionStrategy strategy) {
        this.strategy = strategy;
    }

    public void addMachine(Machine m) {
        machines.add(m);
    }
    public void setStrategy(MachineSelectionStrategy strategy) {
        this.strategy = strategy;
    }
    public void removeMachine(Machine m) {
        machines.remove(m);
    }
    public void deployContainer(Container c) {
        Machine chosen = strategy.selectMachine(machines, c);
        if(chosen != null) {
            chosen.startContainer(c);
        }
    }
}