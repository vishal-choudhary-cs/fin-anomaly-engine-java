# fin-anomaly-engine-java — Streaming Transaction Risk & Anomaly Engine

[![CI](https://github.com/vishal-choudhary-cs/fin-anomaly-engine-java/actions/workflows/ci.yml/badge.svg)](https://github.com/vishal-choudhary-cs/fin-anomaly-engine-java/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Java 17+](https://img.shields.io/badge/Java-17%2B-ED8B00.svg)](https://adoptium.net/)

A zero-dependency **Java 17+** streaming transaction risk engine built with clean OOP architecture (**Strategy Pattern**, immutable Java `record`s, and per-account sliding-window state) to detect anomalous financial transactions and export structured JSON audit reports.

## Architecture

```mermaid
flowchart LR
    A[CSV Transaction Stream] --> B[AnomalyEngine<br/>Per-Account History]
    B --> C[HighAmountRule]
    B --> D[VelocityRule<br/>Sliding Window]
    B --> E[StatisticalZScoreRule<br/>Mean & StdDev]
    C --> F[Alert Aggregator]
    D --> F
    E --> F
    F --> G[JSON Audit Report<br/>alerts_report.json]
```

## Detection Rules (Pluggable `RiskRule` Strategy Interface)
- **`HighAmountRule`**: Flags single transactions exceeding a configurable EUR threshold.
- **`VelocityRule`**: Sliding-window burst detector flagging accounts with `>= N` transactions inside a `W`-second window.
- **`StatisticalZScoreRule`**: Computes per-account rolling mean and standard deviation, flagging outliers exceeding `2.5` standard deviations above normal spending.

## Sample Output (`java -cp out Main --demo`)

```text
=== FinTech Transaction Anomaly Engine (Java) ===
Source File : data/sample_transactions.csv
Alerts Found: 3
-------------------------------------------------
[HIGH] STATISTICAL_OUTLIER | tx=TX-1005 | acct=ACCT-DE-01 | Amount 1850.00 EUR is 398.97 std devs above account mean 49.38 EUR
[MEDIUM] VELOCITY_BURST | tx=TX-1008 | acct=ACCT-DE-02 | 3 transactions within 120 seconds
[HIGH] HIGH_AMOUNT | tx=TX-1009 | acct=ACCT-DE-03 | Amount 6400.00 EUR exceeds threshold 5000.00 EUR
-------------------------------------------------
JSON audit report written to: alerts_report.json
```

## Quickstart (Java 17+, Zero External Dependencies)

```bash
javac -d out src/*.java
java -ea -cp out EngineTest
java -cp out Main --demo
```

## Project Structure
- `src/Transaction.java` — Immutable transaction `record` + CSV parser
- `src/Alert.java` — Immutable alert `record` + JSON serializer
- `src/RiskRule.java` — Pluggable Strategy interface for risk rules
- `src/Rules.java` — `HighAmountRule`, `VelocityRule`, and `StatisticalZScoreRule`
- `src/AnomalyEngine.java` — Streaming per-account processor and JSON report exporter
- `src/Main.java` — CLI runner & demo
- `src/EngineTest.java` — Automated unit & integration tests
- `.github/workflows/ci.yml` — GitHub Actions CI matrix (Ubuntu + Windows, JDK 17 & 21)

## Author
**Vishal Choudhary** — B.Sc. Computer Science (Informatik), Technische Universität Darmstadt
