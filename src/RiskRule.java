import java.util.List;
import java.util.Optional;

/**
 * Strategy interface for pluggable transaction risk rules.
 */
public interface RiskRule {
    String name();
    Optional<Alert> evaluate(Transaction tx, List<Transaction> accountHistory);
}
