import java.nio.file.Path;
import java.util.List;

/**
 * Self-contained automated unit & integration tests (run with: java -ea -cp out EngineTest).
 */
public class EngineTest {
    public static void main(String[] args) throws Exception {
        testHighAmountRule();
        testVelocityBurstRule();
        testStatisticalOutlierRule();
        testEndToEndCsvPipeline();
        System.out.println("\nALL 4 JAVA ANOMALY ENGINE TESTS PASSED!");
    }

    private static void testHighAmountRule() {
        AnomalyEngine engine = new AnomalyEngine(List.of(new Rules.HighAmountRule(5000.0)));
        List<Alert> safe = engine.process(new Transaction("T1", "ACC-1", 1000, 120.0, "DE", "GROCERY"));
        assert safe.isEmpty() : "Expected no alert for 120 EUR";

        List<Alert> flagged = engine.process(new Transaction("T2", "ACC-1", 1060, 7500.0, "DE", "WIRE"));
        assert flagged.size() == 1 && flagged.get(0).ruleName().equals("HIGH_AMOUNT");
        System.out.println("[PASS] HighAmountRule");
    }

    private static void testVelocityBurstRule() {
        AnomalyEngine engine = new AnomalyEngine(List.of(new Rules.VelocityRule(3, 120)));
        assert engine.process(new Transaction("V1", "ACC-2", 1000, 20.0, "DE", "COFFEE")).isEmpty();
        assert engine.process(new Transaction("V2", "ACC-2", 1030, 25.0, "DE", "COFFEE")).isEmpty();
        List<Alert> burst = engine.process(new Transaction("V3", "ACC-2", 1090, 30.0, "DE", "COFFEE"));
        assert burst.size() == 1 && burst.get(0).ruleName().equals("VELOCITY_BURST");
        System.out.println("[PASS] VelocityRule (sliding window)");
    }

    private static void testStatisticalOutlierRule() {
        AnomalyEngine engine = new AnomalyEngine(List.of(new Rules.StatisticalZScoreRule(4, 2.5)));
        engine.process(new Transaction("S1", "ACC-3", 100, 45.0, "DE", "RETAIL"));
        engine.process(new Transaction("S2", "ACC-3", 200, 50.0, "DE", "RETAIL"));
        engine.process(new Transaction("S3", "ACC-3", 300, 55.0, "DE", "RETAIL"));
        engine.process(new Transaction("S4", "ACC-3", 400, 48.0, "DE", "RETAIL"));

        List<Alert> outlier = engine.process(new Transaction("S5", "ACC-3", 500, 950.0, "DE", "ELECTRONICS"));
        assert outlier.size() == 1 && outlier.get(0).ruleName().equals("STATISTICAL_OUTLIER");
        System.out.println("[PASS] StatisticalZScoreRule");
    }

    private static void testEndToEndCsvPipeline() throws Exception {
        AnomalyEngine engine = new AnomalyEngine(List.of(
                new Rules.HighAmountRule(5000.0),
                new Rules.VelocityRule(3, 120),
                new Rules.StatisticalZScoreRule(4, 2.5)
        ));
        List<Alert> alerts = engine.processCsv(Path.of("data", "sample_transactions.csv"));
        assert alerts.size() >= 3 : "Expected at least 3 alerts from sample dataset";
        String json = AnomalyEngine.toJsonReport(alerts);
        assert json.contains("HIGH_AMOUNT") && json.contains("VELOCITY_BURST") && json.contains("STATISTICAL_OUTLIER");
        System.out.println("[PASS] End-to-end CSV pipeline + JSON report (" + alerts.size() + " alerts)");
    }
}
