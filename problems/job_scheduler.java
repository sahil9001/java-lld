package lld;
import java.util.*;
public class job_scheduler {
    
}


class Job {
    private final String jobId;
    private final Set<String> requiredCapabilities;
    private final int cpuRequired;
    private final int memoryRequired;
    
    Job(String jobId, Set<String> requiredCapabilities,int cpuRequired, int memoryRequired) {
        this.jobId = jobId;
        this.requiredCapabilities = requiredCapabilities;
        this.cpuRequired = cpuRequired;
        this.memoryRequired = memoryRequired;
    }

    public String getJobId() {
        return this.jobId;
    }
    public Set<String> getRequiredCapabilities() {
        return this.requiredCapabilities;
    }
    public int getCpuRequired() {
        return this.cpuRequired;
    }
    public int getMemoryRequired() {
        return this.memoryRequired;
    }
}

class Machine {
    private final String machineId;
    private final Set<String> capabilities;
    private int totalCpu;
    private int usedCpu;
    private int totalMemory;
    private int usedMemory;

    public Machine(String machineId, Set<String> capabilities) {
        this.machineId = machineId;
        this.capabilities = capabilities;
    }

    public boolean canRun(Job job) {
        return capabilities.containsAll(job.getRequiredCapabilities()) &&
               (usedCpu + job.getCpuRequired() <= totalCpu) &&
               (usedMemory + job.getMemoryRequired() <= totalMemory);
    }

    public void assignJob(Job job) {
        usedCpu += job.getCpuRequired();
        usedMemory += job.getMemoryRequired();
    }

    public void releaseJob(Job job) {
        usedCpu -= job.getCpuRequired();
        usedMemory -= job.getMemoryRequired();
    }

    public double getLoadFactor() {
        return (double) usedCpu / totalCpu;
    }

    public String getMachineId() {
        return this.machineId;
    }
}

interface SchedulingStrategy {
    Machine selectMachine(List<Machine> machines, Job job);
}


class LeastLoadedStrategy implements SchedulingStrategy {
    @Override
    public Machine selectMachine(List<Machine> machines, Job job) {
        Machine best = null;
        double minLoad = Double.MAX_VALUE;
        for (Machine m : machines) {
            if (m.canRun(job) && m.getLoadFactor() < minLoad) {
                best = m;
                minLoad = m.getLoadFactor();
            }
        }
        return best;
    }
}


class JobScheduler {
    private final List<Machine> machines;
    private final SchedulingStrategy strategy;

    public JobScheduler(SchedulingStrategy strategy) {
        this.machines = new ArrayList<>();
        this.strategy = strategy;
    }

    public void addMachine(Machine machine) {
        machines.add(machine);
    }

    public void removeMachine(String machineId) {
        machines.removeIf(m -> m.getMachineId().equals(machineId));
    }

    public boolean scheduleJob(Job job) {
        Machine machine = strategy.selectMachine(machines, job);
        if (machine != null) {
            machine.assignJob(job);
            System.out.println("Job " + job.getJobId() + " assigned to " + machine.getMachineId());
            return true;
        }
        System.out.println("No suitable machine found for job " + job.getJobId());
        return false;
    }
}
