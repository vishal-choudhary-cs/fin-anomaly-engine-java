import java.util.List;
import java.util.Optional;

/**
 * Built-in FinTech anomaly detection rules using OOP Strategy Pattern.
 */
public final class Rules {
    private Rules() {}

    /** Flags single transactions above a fixed EUR threshold. */
    public static final class HighAmountRule implements RiskRule {
        private final double thresholdEur;

        public HighAmountRule(double thresholdEur) {
            this.thresholdEur = thresholdEur;
        }

        @Override
        public String name() {
            return "HIGH_AMOUNT";
        }

        @Override
        public Optional<Alert> evaluate(Transaction tx, List<Transaction> history) {
            if (tx.amountEur() >= thresholdEur) {
                return Optional.of(new Alert(
                        tx.id(),
                        tx.accountId(),
                        name(),
                        "HIGH",
                        String.format("Amount %.2f EUR exceeds threshold %.2f EUR", tx.amountEur(), thresholdEur)
                ));
            }
            return Optional.empty();
        }
    }

    /** Sliding-window velocity detector: flags rapid bursts of transactions. */
    public static final class VelocityRule implements RiskRule {
        private final int maxCount;
        private final long windowSeconds;

        public VelocityRule(int maxCount, long windowSeconds) {
            this.maxCount = maxCount;
            this.windowSeconds = windowSeconds;
        }

        @Override
        public String name() {
            return "VELOCITY_BURST";
        }

        @Override
        public Optional<Alert> evaluate(Transaction tx, List<Transaction> history) {
            long cutoff = tx.timestampSec() - windowSeconds;
            long recentCount = history.stream()
                    .filter(prev -> prev.timestampSec() >= cutoff && prev.timestampSec() <= tx.timestampSec())
                    .count() + 1;

            if (recentCount >= maxCount) {
                return Optional.of(new Alert(
                        tx.id(),
                        tx.accountId(),
                        name(),
                        "MEDIUM",
                        String.format("%d transactions within %d seconds", recentCount, windowSeconds)
                ));
            }
            return Optional.empty();
        }
    }

    /** Statistical outlier detector using per-account z-score. */
    public static final class StatisticalZScoreRule implements RiskRule {
        private final int minHistory;
        private final double zThreshold;

        public StatisticalZScoreRule(int minHistory, double zThreshold) {
            this.minHistory = minHistory;
            this.zThreshold = zThreshold;
        }

        @Override
        public String name() {
            return "STATISTICAL_OUTLIER";
        }

        @Override
        public Optional<Alert> evaluate(Transaction tx, List<Transaction> history) {
            if (history.size() < minHistory) {
                return Optional.empty();
            }
            double mean = history.stream().mapToDouble(Transaction::amountEur).average().orElse(0.0);
            double variance = history.stream()
                    .mapToDouble(t -> Math.pow(t.amountEur() - mean, 2))
                    .average()
                    .orElse(0.0);
            double stdDev = Math.sqrt(variance);
            if (stdDev < 1e-6) {
                return Optional.empty();
            }
            double zScore = (tx.amountEur() - mean) / stdDev;
            if (zScore >= zThreshold) {
                return Optional.of(new Alert(
                        tx.id(),
                        tx.accountId(),
                        name(),
                        "HIGH",
                        String.format("Amount %.2f EUR is %.2f std devs above account mean %.2f EUR",
                                tx.amountEur(), zScore, mean)
                ));
            }
            return Optional.empty();
        }
    }
}
