/**
 * Risk alert raised when a transaction triggers a RiskRule.
 */
public record Alert(
        String transactionId,
        String accountId,
        String ruleName,
        String severity,
        String reason
) {
    public String toJson() {
        return String.format(
                "{\"transaction_id\":\"%s\",\"account_id\":\"%s\",\"rule\":\"%s\",\"severity\":\"%s\",\"reason\":\"%s\"}",
                escape(transactionId),
                escape(accountId),
                escape(ruleName),
                escape(severity),
                escape(reason)
        );
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
