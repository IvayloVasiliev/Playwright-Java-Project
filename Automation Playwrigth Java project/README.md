# SauceDemo Playwright UI Automation

An end-to-end UI test framework built with Java 25, Playwright for Java, JUnit 5, and Maven. The project demonstrates page-object design, reusable browser/session infrastructure, configuration through environment variables or Maven properties, failure diagnostics, code-style checks, Allure reporting, and Azure Pipelines CI.

The primary test covers a SauceDemo purchase journey: login, inventory validation, cart changes, sorting, checkout, order completion, cart-empty verification, and logout.

## Contents

- [Technology stack](#technology-stack)
- [Project structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the tests](#running-the-tests)
- [Test scope](#test-scope)
- [Reports and diagnostics](#reports-and-diagnostics)
- [Code quality](#code-quality)
- [Azure Pipelines](#azure-pipelines)
- [Troubleshooting](#troubleshooting)
- [Extending the framework](#extending-the-framework)

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 25 | Application and test language |
| Maven | Build, dependency management, test execution, and reporting |
| Playwright for Java 1.58.0 | Browser automation |
| JUnit 5.11.4 | Test lifecycle and assertions |
| Allure JUnit 5 2.30.0 | Test result and report integration |
| Google Java Format through Spotless | Consistent Java source formatting |
| Azure Pipelines | Continuous integration and artifact publication |

No Maven Wrapper (`mvnw`) is included, so use a system Maven installation.

## Project structure

```text
.
|-- pom.xml                         # Dependencies, plugins, Java level, and build settings
|-- azure-pipelines.yml             # Azure DevOps CI configuration
|-- src/main/java/com/demo/qa/
|   |-- components/                 # Reusable UI components (for example, the header/cart menu)
|   |-- config/                     # Runtime configuration loading
|   |-- core/                       # Playwright/browser lifecycle
|   |-- models/                     # Test-domain models
|   `-- pages/                      # Page objects and page behavior
|-- src/test/java/com/demo/qa/
|   |-- base/                       # Shared test base class
|   |-- extensions/                 # JUnit 5 Playwright lifecycle and failure handling
|   `-- tests/                      # JUnit test classes
|-- src/test/resources/
|   `-- junit-platform.properties   # JUnit configuration
`-- target/                         # Generated build output (not source)
```

The framework follows a layered approach:

1. JUnit tests express the user journey.
2. Page objects encapsulate locators and page actions.
3. Shared components represent reusable portions of the UI.
4. `PlaywrightFactory` owns the Playwright and browser lifecycle.
5. `PlaywrightTestExtension` creates an isolated page/context for each test and captures failures.
6. `TestConfig` resolves runtime options.

## Prerequisites

- JDK 25 and `JAVA_HOME` configured.
- Maven 3.9 or newer recommended.
- Internet access for the first Maven dependency download and Playwright browser download.
- Access to `https://www.saucedemo.com` (the target application).
- A supported 64-bit operating system and Playwright-supported Chromium environment.

Verify the tools:

```text
java -version
mvn -version
```

The Java and Maven reports should show a compatible JDK 25 installation.

## Installation

### 1. Clone or copy the repository

From a terminal in the parent directory:

```text
git clone <repository-url>
cd "<project-directory>"
```

If the project is already present locally, open a terminal at the repository root (the directory containing `pom.xml`).

### 2. Configure JDK 25

Set `JAVA_HOME` to the JDK 25 installation and add its `bin` directory to `PATH`.

Windows PowerShell example:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

macOS/Linux shell example:

```text
export JAVA_HOME=/path/to/jdk-25
export PATH="$JAVA_HOME/bin:$PATH"
```

### 3. Download project dependencies

```text
mvn -B clean test-compile
```

This downloads Maven dependencies and compiles the main and test sources.

### 4. Install Playwright's Chromium browser

```text
mvn -B exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

On Linux CI or minimal environments, system dependencies may also be required:

```text
mvn -B exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install --with-deps chromium"
```

If Chromium is already provided by the system or Playwright has been initialized previously, browser installation can be skipped. Browser binaries and Maven dependencies are normally cached outside the repository.

## Configuration

`TestConfig.load()` resolves values in this priority:

1. Java system properties
2. Environment variables
3. Built-in defaults

| System property | Environment variable | Default | Description |
| --- | --- | --- | --- |
| `baseUrl` | `BASE_URL` | `https://www.saucedemo.com` | Application under test |
| `headless` | `HEADLESS` | `false` | Run with or without a visible browser |
| `timeoutMs` | `TIMEOUT_MS` | `15000` | Default Playwright action and navigation timeout |
| `browserExecutable` | `BROWSER_EXECUTABLE` | none | Optional path to a specific browser executable |
| `viewportWidth` | `VIEWPORT_WIDTH` | `0` (automatic) | Browser page viewport width; `0` uses the primary monitor width |
| `viewportHeight` | `VIEWPORT_HEIGHT` | `0` (automatic) | Browser page viewport height; `0` uses the primary monitor height |

Environment-variable examples:

Windows PowerShell:

```powershell
$env:BASE_URL = "https://www.saucedemo.com"
$env:HEADLESS = "false"
$env:TIMEOUT_MS = "30000"
$env:VIEWPORT_WIDTH = "1920"
$env:VIEWPORT_HEIGHT = "1080"
mvn test
```

macOS/Linux:

```text
export BASE_URL=https://www.saucedemo.com
export HEADLESS=false
export TIMEOUT_MS=30000
export VIEWPORT_WIDTH=1920
export VIEWPORT_HEIGHT=1080
mvn test
```

Equivalent Maven system-property examples:

```text
mvn test -Dheadless=false -DtimeoutMs=30000
mvn test -DbaseUrl=https://www.saucedemo.com
mvn test -DbrowserExecutable="C:\path\to\chrome.exe"
mvn test -DviewportWidth=1920 -DviewportHeight=1080
```

By default, each missing viewport dimension is detected from the primary monitor. If desktop/monitor detection is unavailable (for example in a headless CI environment), it falls back to `1280 × 720`. Set both dimensions explicitly to override detection.

The viewport settings control Playwright's page size, not the operating-system window size.

Keep secrets out of source control. This project currently uses credentials read from the SauceDemo login page; if credentials are later externalized, inject them through a CI secret or environment variable rather than committing them.

## Running the tests

Run the complete suite:

```text
mvn test
```

Run headless explicitly:

```text
mvn test -Dheadless=true
```

Run headed for debugging:

```text
mvn test -Dheadless=false
```

Run one test class:

```text
mvn test -Dtest=PurchaseJourneyTest
```

Run one test method:

```text
mvn test -Dtest=PurchaseJourneyTest#purchasesSelectedProductsAndLogsOut
```

Clean previous output and run tests:

```text
mvn clean test
```

JUnit parallel execution is disabled in `src/test/resources/junit-platform.properties`, and test instances use the per-method lifecycle. The JUnit 5 Playwright extension creates a fresh browser context/page for each test.

## Test scope

`PurchaseJourneyTest` is an end-to-end purchase journey:

- Opens the configured SauceDemo URL.
- Reads standard-user credentials from the login page.
- Logs in and verifies inventory visibility.
- Finds the highest- and lowest-priced products.
- Adds both products to the cart.
- Removes the highest-priced product and verifies the remaining cart item.
- Continues shopping and sorts inventory from A to Z.
- Verifies the displayed product names are alphabetically sorted.
- Adds another selected product, as applicable.
- Checks the final cart contents.
- Completes checkout information and verifies checkout overview products.
- Finishes checkout and confirms the completion page.
- Confirms the cart is empty and logs out.

The test uses `BigDecimal` for price comparisons and deterministic tie behavior based on inventory order. Assertions are intended to provide focused failures when the application structure or behavior changes.

## Reports and diagnostics

### Surefire/JUnit XML

Maven writes JUnit and Surefire output under:

```text
target/surefire-reports/
```

The suite is configured to write Allure results to `target/allure-results`.

### Allure report

Generate the Allure Maven report:

```text
mvn allure:report
```

Open:

```text
target/site/allure-maven-plugin/index.html
```

If Allure CLI is installed separately, it can also serve the generated results:

```text
allure serve target/allure-results
```

Allure CLI is optional for Maven report generation.

### Failure screenshots and traces

On test failure, the JUnit 5 extension attempts to:

- Capture a full-page screenshot.
- Stop Playwright tracing and save `trace.zip`.
- Attach both artifacts to Allure.
- Write artifacts below `target/playwright-artifacts/<test-id>/`.

Successful tests stop tracing without retaining the trace for that test. Playwright screenshots/traces are therefore primarily designed as failure diagnostics.

In Playwright Trace Viewer, a trace is best analyzed with the matching browser/application state and source code revision.

## Code quality

The build includes Spotless with Google Java Format:

```text
mvn spotless:check
```

Apply formatting:

```text
mvn spotless:apply
```

Run formatting and tests together:

```text
mvn spotless:check test
```

### Recommended contribution workflow

1. Create a focused branch.
2. Make one behavior or refactoring change at a time.
3. Keep locators and UI actions in page objects/components.
4. Keep assertions in tests unless a page-level invariant is more naturally owned by a page object.
5. Run `mvn spotless:apply`, `mvn spotless:check`, and `mvn clean test`.
6. Review reports and failure artifacts before requesting evaluation.
7. Do not commit generated `target/` output or local credentials.

## Azure Pipelines

`azure-pipelines.yml` runs on `ubuntu-latest` and:

- Installs JDK 25.
- Checks formatting with Spotless.
- Installs matching Playwright Chromium.
- Runs the JUnit UI suite.
- Publishes JUnit XML.
- Publishes Playwright failure artifacts.
- Publishes Allure results.
- Generates and publishes the Allure report.

CI behavior is defined to continue publishing diagnostic artifacts where configured, even if an earlier test step fails.

To use this pipeline:

1. Import or connect the repository in Azure DevOps.
2. Create a pipeline from `azure-pipelines.yml`.
3. Confirm the hosted Ubuntu image provides JDK 25 through `JavaToolInstaller@0`.
4. Ensure agents and test environments can reach SauceDemo.
5. Run the pipeline and inspect test results and published artifacts.

If the target JDK is not available on the selected Azure image, update the installer configuration or use an approved image/toolchain that provides JDK 25.

## Troubleshooting

### `mvn` cannot find Java 25

- Run `java -version` and `mvn -version`.
- Confirm `JAVA_HOME` points to JDK 25.
- Restart the terminal or IDE after environment-variable changes.
- Ensure Maven is not configured with a different JDK.

### Maven dependency or plugin download fails

- Confirm internet/proxy access.
- Check corporate Maven mirrors and `settings.xml`.
- Retry with `mvn -U test` to refresh metadata.
- Remove or refresh a damaged local Maven repository entry only if dependencies are known to be incomplete/corrupt.

### Playwright browser is missing

Run:

```text
mvn -B exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

For Linux containers/CI, use the `--with-deps` variant if the image lacks required libraries.

### Browser fails to launch

- Confirm the Playwright browser executable is compatible and installed.
- If `BROWSER_EXECUTABLE` or `-DbrowserExecutable` is set, verify the path exists.
- Try headless and headed modes to distinguish environment/display issues.
- Inspect Playwright browser-download and system-library errors.

### SauceDemo is unreachable or credentials/layout changed

- Open the configured `baseUrl` manually.
- Verify network/DNS/proxy/firewalls.
- Confirm the UI text used to extract credentials has not changed.
- Check whether SauceDemo's structure or behavior changed and update the relevant page object/test assertion.

### Tests pass locally but fail in CI

Compare JDK, Maven, browser, environment variables, locale/timezone, viewport, network access, and application availability. Download and inspect JUnit XML, Allure results, and Playwright artifacts from the pipeline.

### Formatting check fails

Run `mvn spotless:apply`, review the changes, and commit only intentional formatted source files.

## Extending the framework

For a new SauceDemo screen or application page:

1. Create or update a page object in `src/main/java/com/demo/qa/pages`.
2. Put reusable controls in `src/main/java/com/demo/qa/components`.
3. Keep locators and low-level interactions in page objects.
4. Add a JUnit 5 test or scenario in `src/test/java/com/demo/qa/tests`.
5. Reuse `BaseUiTest` to obtain the JUnit Playwright lifecycle.
6. Add focused assertions for user-visible outcomes.
7. Run formatting, local tests, and the relevant failure-report workflow.

For multiple test cases, additional JUnit tests can request `Page` parameters through `PlaywrightTestExtension`; the extension supports resolving Playwright `Page` parameters and creates isolated browser resources for the test lifecycle.
 