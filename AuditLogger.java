package hospital;

import java.util.ArrayList;
import java.util.List;

// Keeps a simple record of every action, like a hospital register.
public class AuditLogger {

    private static List<String> log = new ArrayList<>();

    public static void log(String action) {
        log.add("[" + Utils.formatDate(System.currentTimeMillis()) + "] " + action);
    }

    public static List<String> getLog() {
        return log;
    }
}
