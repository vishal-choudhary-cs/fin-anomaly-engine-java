import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * CLI entry point for fin-anomaly-engine-java.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        Path inputPath = (args.length > 0 && !args[0].equals("--demo"))
                ? Path.of(args[0])
                : Path.of("data", "sample_transactions.csv");

        AnomalyEngine engine = new AnomalyEngine(List.of(
                new Rules.HighAmountRule(5000.0),
                new Rules.VelocityRule(3, 120),
                new Rules.StatisticalZScoreRule(4, 2.5)
        ));

        List<Alert> alerts = engine.processCsv(inputPath);

        System.out.println("=== FinTech Transaction Anomaly Engine (Java) ===");
        System.out.println("Source File : " + inputPath);
        System.out.println("Alerts Found: " + alerts.size());
        System.out.println("-------------------------------------------------");
        for (Alert alert : alerts) {
            System.out.printf("[%s] %s | tx=%s | acct=%s | %s%n",
                    alert.severity(), alert.ruleName(), alert.transactionId(), alert.accountId(), alert.reason());
        }

        Path reportPath = Path.of("alerts_report.json");
        Files.writeString(reportPath, AnomalyEngine.toJsonReport(alerts));
        System.out.println("-------------------------------------------------");
        System.out.println("JSON audit report written to: " + reportPath);
    }
}
