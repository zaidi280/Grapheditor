package logger;

public class Logger {
    private static Logger instance;
    private ILogStrategy strategy;

    private Logger() {}

    public static Logger getInstance() {
        if (instance == null) instance = new Logger();
        return instance;
    }

    public void setStrategy(ILogStrategy strategy) {
        this.strategy = strategy;
    }

    public void log(String message) {
        strategy.log(message);
    }
}
