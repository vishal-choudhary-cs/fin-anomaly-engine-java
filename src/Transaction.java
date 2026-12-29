/**
 * Immutable representation of a financial transaction.
 */
public record Transaction(
        String id,
        String accountId,
        long timestampSec,
        double amountEur,
        String country,
        String category
) {
    public static Transaction fromCsvLine(String line) {
        String[] parts = line.split(",");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid CSV row (expected 6 columns): " + line);
        }
        return new Transaction(
                parts[0].trim(),
                parts[1].trim(),
                Long.parseLong(parts[2].trim()),
                Double.parseDouble(parts[3].trim()),
                parts[4].trim(),
                parts[5].trim()
        );
    }
}
