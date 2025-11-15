package logger;

public class ConsoleLogger implements ILogStrategy {
    @Override
    public void log(String message) {
        System.out.println("[CONSOLE] " + message);
    }
}
