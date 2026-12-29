import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Streaming transaction risk engine evaluating pluggable RiskRules per account.
 */
public class AnomalyEngine {
    private final List<RiskRule> rules;
    private final Map<String, List<Transaction>> historyByAccount = new HashMap<>();

    public AnomalyEngine(List<RiskRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public List<Alert> process(Transaction tx) {
        List<Transaction> history = historyByAccount.computeIfAbsent(tx.accountId(), k -> new ArrayList<>());
        List<Transaction> snapshot = Collections.unmodifiableList(history);
        List<Alert> alerts = new ArrayList<>();

        for (RiskRule rule : rules) {
            rule.evaluate(tx, snapshot).ifPresent(alerts::add);
        }

        history.add(tx);
        return alerts;
    }

    public List<Alert> processCsv(Path csvPath) throws IOException {
        List<String> lines = Files.readAllLines(csvPath);
        List<Alert> allAlerts = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            Transaction tx = Transaction.fromCsvLine(line);
            allAlerts.addAll(process(tx));
        }
        return allAlerts;
    }

    public static String toJsonReport(List<Alert> alerts) {
        String items = alerts.stream()
                .map(Alert::toJson)
                .collect(Collectors.joining(",\n  "));
        return "[\n  " + items + "\n]\n";
    }
}
