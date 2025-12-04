# Log Parser Application

A command-line application that parses log files, classifies logs into categories (APM, Application, Request), and outputs aggregated statistics to JSON files.

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## Build

```bash
mvn clean package
```

This creates an executable JAR at `target/log-parser-1.0-SNAPSHOT.jar`.

## Run

```bash
java -jar target/log-parser-1.0-SNAPSHOT.jar --file input.txt
```

## Sample Input Files

### `input.txt`
Contains 21 valid log entries (7 APM, 7 Application, 7 Request logs). Use this to verify basic functionality.

```bash
java -jar target/log-parser-1.0-SNAPSHOT.jar --file input.txt
```

**Expected behavior:** All log entries are valid and will be processed successfully.

**Expected output:**
```
Log parsing completed successfully!
APM logs processed: 7
Application logs processed: 7
Request logs processed: 7
Invalid log entries (skipped): 0
```

### `input_with_corrupted.txt`
Contains a mix of valid and corrupted/incompatible log entries to demonstrate error handling. The file includes:
- 9 valid log entries (3 APM, 3 Application, 3 Request)
- 7 corrupted lines (random text, special characters, JSON/XML formats, etc.)
- 1 empty line (skipped, not counted as invalid)

**Expected behavior:** The application silently ignores corrupted lines and only processes valid entries.

```bash
java -jar target/log-parser-1.0-SNAPSHOT.jar --file input_with_corrupted.txt
```

**Expected output:**
```
Log parsing completed successfully!
APM logs processed: 3
Application logs processed: 3
Request logs processed: 3
Invalid log entries (skipped): 7
```

### Output Files

The application generates three JSON files:

| File | Description |
|------|-------------|
| `apm.json` | APM metrics (min, median, average, max per metric) |
| `application.json` | Log counts by severity level (ERROR, WARNING, INFO, DEBUG) |
| `request.json` | Per-route response times and status code counts |

**Note:** Output files are overwritten on each run. If the files already exist, they will be replaced with fresh output based on the current input file.

## Run Tests

```bash
mvn test
```

## Project Structure

```
src/
├── main/java/com/logparser/
│   ├── LogParserApp.java          # Main entry point
│   ├── LogParser.java             # Core parsing logic
│   ├── model/                     # Log data classes
│   ├── factory/                   # Factory pattern implementation
│   ├── aggregator/                # Aggregation logic
│   └── strategy/                  # Output format strategies
└── test/java/com/logparser/       # JUnit tests
```

## Design Patterns

- **Factory Method**: Creates appropriate log objects based on log type
- **Strategy Pattern**: Supports extensible output formats (JSON, future: XML, CSV)

