# Hybrid Test Automation Framework (UI + API + Mobile)

An industry-standard, end-to-end **Hybrid Test Automation Framework** built with **Java 17**, **Maven**, **Selenium WebDriver (POM)**, **Cucumber BDD**, **TestNG**, **RestAssured**, **Appium (UiAutomator2)**, **Log4j2**, and **Extent Reports**.

---

## 1. Project Overview

This capstone project demonstrates a unified, maintainable automation architecture for validating an e-commerce web storefront, RESTful backend services, and an Android mobile application under a single Maven project:

- **Web UI Automation:** [SauceDemo](https://www.saucedemo.com/) e-commerce workflows (authentication, product catalog sorting, shopping cart management, and checkout completion).
- **API Automation:** [Restful-Booker](https://restful-booker.herokuapp.com/) REST service validation (auth token generation, CRUD operations, POJO serialization/deserialization, and negative security/error checks).
- **Mobile Automation:** Android automation module using **Appium Java Client** and **UiAutomator2** targeting the standard `ApiDemos` Android sample application.

---

## 2. Objectives

- Implement a clean **Page Object Model (POM)** with strict separation between locators/actions and test assertions.
- Enable business-readable **Cucumber BDD** feature files using `Background`, `Scenario Outline`, `Examples`, and tag-based execution (`@ui`, `@api`, `@mobile`, `@smoke`, `@regression`).
- Build an independent, order-agnostic **RestAssured API suite** with reusable `RequestSpecification` / `ResponseSpecification` and automated test data cleanup.
- Provide a separately configurable **Appium Android module** ready for emulator or real-device execution.
- Generate timestamped **Extent Spark HTML reports** with failure exception stack traces, execution summaries, Log4j2 logs, and automatic failure screenshots.
- Keep all URLs, credentials, browser options, and mobile capabilities externalized and portable across **Windows** and **Linux**.

---

## 3. Technologies Used

| Category | Technology / Library | Version |
|---|---|---|
| Language | Java (JDK) | 17 |
| Build Tool | Apache Maven | 3.9+ |
| Web UI Automation | Selenium WebDriver | 4.25.0 |
| BDD Framework | Cucumber (Java, TestNG, PicoContainer) | 7.20.1 |
| Test Runner | TestNG | 7.10.2 |
| API Automation | RestAssured | 5.5.0 |
| JSON Mapping | Jackson Databind | 2.18.1 |
| Mobile Automation | Appium Java Client | 9.3.0 |
| Reporting | Extent Reports (Spark Reporter) | 5.1.2 |
| Logging | Apache Log4j2 + SLF4J2 Bridge | 2.24.1 |

---

## 4. Architecture Explanation

The framework separates core automation engines (`src/main/java`) from test specifications and execution orchestration (`src/test/java` and `src/test/resources`).

```mermaid
flowchart TB
    Runner["TestRunner (Cucumber + TestNG) / Standalone TestNG Suites"]
    Hooks["Hooks & Listeners (Driver Lifecycle, Screenshots, Cleanup)"]
    Features["Gherkin Features (@ui, @api, @mobile, @smoke, @regression)"]
    Steps["Step Definitions (ScenarioContext via PicoContainer)"]

    subgraph Core["src/main/java Core Layer"]
        POM["Page Objects (LoginPage, ProductsPage, CartPage, CheckoutPage)"]
        API["API Layer (APIBase, BookingApiClient, POJOs)"]
        Mobile["Mobile Layer (MobileDriverFactory, ApiDemos Pages)"]
        Utils["Utilities (ConfigReader, DriverFactory, WaitUtils, ScreenshotUtil, ExtentReportManager, TestDataUtil)"]
    end

    Outputs["Artifacts: reports/ExtentReport_*.html | reports/screenshots/*.png | logs/automation.log"]

    Runner --> Features
    Features --> Steps
    Runner --> Hooks
    Steps --> POM
    Steps --> API
    Steps --> Mobile
    POM --> Utils
    API --> Utils
    Mobile --> Utils
    Hooks --> Utils
    Utils --> Outputs
```

### Thread Safety & Parallel Readiness

- `DriverFactory` and `MobileDriverFactory` isolate drivers via `ThreadLocal<WebDriver>` and `ThreadLocal<AndroidDriver>`.
- `ExtentReportManager` tracks per-thread `ExtentTest` instances via `ThreadLocal<ExtentTest>`.
- `ScenarioContext` is instantiated per scenario by `cucumber-picocontainer`, keeping page objects and API state isolated.

---

## 5. Project Folder Structure

```text
hybrid-test-automation-framework/
├── pom.xml
├── testng.xml
├── testng-api.xml
├── testng-mobile.xml
├── .gitignore
├── README.md
└── src/
    ├── main/
    │   ├── java/com/hybrid/automation/
    │   │   ├── api/
    │   │   │   ├── APIBase.java
    │   │   │   ├── BookingApiClient.java
    │   │   │   └── models/
    │   │   │       ├── AuthRequest.java
    │   │   │       ├── AuthResponse.java
    │   │   │       ├── Booking.java
    │   │   │       ├── BookingDates.java
    │   │   │       └── BookingResponse.java
    │   │   ├── base/
    │   │   │   ├── BasePage.java
    │   │   │   └── DriverFactory.java
    │   │   ├── mobile/
    │   │   │   ├── ApiDemosHomePage.java
    │   │   │   ├── BaseMobilePage.java
    │   │   │   ├── MobileDriverFactory.java
    │   │   │   └── PreferenceDependenciesPage.java
    │   │   ├── pages/
    │   │   │   ├── CartPage.java
    │   │   │   ├── CheckoutPage.java
    │   │   │   ├── LoginPage.java
    │   │   │   └── ProductsPage.java
    │   │   └── utils/
    │   │       ├── ConfigReader.java
    │   │       ├── ExtentReportManager.java
    │   │       ├── ScreenshotUtil.java
    │   │       ├── TestDataUtil.java
    │   │       └── WaitUtils.java
    │   └── resources/
    │       ├── config.properties
    │       └── log4j2.xml
    └── test/
        ├── java/com/hybrid/automation/
        │   ├── hooks/
        │   │   ├── CucumberErrorListener.java
        │   │   ├── ExtentTestNGListener.java
        │   │   ├── Hooks.java
        │   │   └── ScenarioContext.java
        │   ├── runners/
        │   │   └── TestRunner.java
        │   ├── stepdefinitions/
        │   │   ├── BookingApiSteps.java
        │   │   ├── CartSteps.java
        │   │   ├── CheckoutSteps.java
        │   │   ├── LoginSteps.java
        │   │   ├── MobileSteps.java
        │   │   └── ProductSteps.java
        │   └── tests/
        │       ├── BookingApiTest.java
        │       └── MobileAppTest.java
        └── resources/
            ├── apps/
            │   └── .gitkeep
            ├── features/
            │   ├── BookingApi.feature
            │   ├── Cart.feature
            │   ├── Checkout.feature
            │   ├── Login.feature
            │   ├── MobileApp.feature
            │   └── Product.feature
            └── testdata/
                ├── booking-data.json
                └── checkout-data.json
```

---

## 6. Prerequisites

- **Java JDK 17** (or newer JDK with `-release 17` support)
- **Apache Maven 3.9+**
- **Google Chrome** (for Web UI tests; Selenium Manager resolves ChromeDriver automatically)
- **Git** (for version control)
- **Internet connectivity** (to download Maven dependencies and reach SauceDemo / Restful-Booker)
- **Node.js, Appium 2 (`uiautomator2` driver), Android SDK / Emulator, and `ApiDemos-debug.apk`** (only required when running `@mobile` tests)

---

## 7. Java and Maven Installation

### Windows
1. Install **Eclipse Temurin JDK 17** (`winget install EclipseAdoptium.Temurin.17.JDK`) or download from [Adoptium](https://adoptium.net/).
2. Install **Apache Maven** (`winget install Apache.Maven`) or extract the binary archive and add `<MAVEN_HOME>\bin` to `PATH`.
3. Verify installations:
   ```powershell
   java -version
   mvn -version
   ```

### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install -y openjdk-17-jdk maven git
java -version
mvn -version
```

---

## 8. Chrome and WebDriver Setup

- Install Google Chrome (stable).
- Selenium 4.25.0 includes **Selenium Manager**, which automatically downloads and caches the matching `chromedriver` binary at runtime. No manual driver binary placement is required.
- Chrome runs in headless mode by default (`web.headless=true`) for CI compatibility. Pass `-Dweb.headless=false` to observe the browser live.

---

## 9. Appium and Android Emulator Setup

1. Install Node.js (v18+) and Appium 2:
   ```bash
   npm install -g appium
   appium driver install uiautomator2
   ```
2. Install Android Studio / Android SDK Platform Tools and create an AVD emulator (e.g., `Pixel_6_API_34`).
3. Start the emulator (`emulator -avd Pixel_6_API_34`) and verify via `adb devices`.
4. Download `ApiDemos-debug.apk` from the official [Appium sample apps](https://github.com/appium/android-apidemos/releases) and place it at:
   `src/test/resources/apps/ApiDemos-debug.apk`
5. Start the Appium server:
   ```bash
   appium --address 127.0.0.1 --port 4723
   ```

---

## 10. Configuration Instructions

Edit `src/main/resources/config.properties` or override any setting on the command line (`-Dkey=value`) or via environment variables (`KEY_NAME` uppercased with dots replaced by underscores):

```properties
web.base.url=https://www.saucedemo.com/
web.browser=chrome
web.headless=true
web.standard.username=standard_user
web.standard.password=secret_sauce

api.base.url=https://restful-booker.herokuapp.com
api.auth.username=admin
api.auth.password=password123

mobile.appium.server.url=http://127.0.0.1:4723
mobile.device.name=Pixel_6_API_34
mobile.app.path=src/test/resources/apps/ApiDemos-debug.apk
```

> **Security Note:** Never commit production secrets. Override credentials via `-Dweb.standard.password=...` or environment variables such as `WEB_STANDARD_PASSWORD` and `API_AUTH_PASSWORD`.

---

## 11. How to Execute UI Tests

```bash
mvn clean test -Dcucumber.filter.tags="@ui"
```
Run UI tests with a visible browser window:
```bash
mvn clean test -Dcucumber.filter.tags="@ui" -Dweb.headless=false
```
*(In PowerShell, wrap property arguments with quotes if needed: `mvn clean test "-Dcucumber.filter.tags=@ui"`)*

---

## 12. How to Execute API Tests

Run Cucumber BDD API scenarios:
```bash
mvn clean test -Dcucumber.filter.tags="@api"
```
Run the standalone TestNG API test suite (`BookingApiTest`):
```bash
mvn clean test -Papi-testng
```

---

## 13. How to Execute Mobile Tests

Ensure Appium server, Android emulator, and `ApiDemos-debug.apk` are active, then run:
```bash
mvn clean test -Dcucumber.filter.tags="@mobile"
```
Or run the standalone TestNG mobile class (`MobileAppTest`):
```bash
mvn clean test -Pmobile-testng
```

---

## 14. How to Execute the Complete Suite & Smoke Tests

Run smoke tests across UI & API:
```bash
mvn clean test -Dcucumber.filter.tags="@smoke"
```
Run Web UI + API together (excluding Mobile when no emulator is attached):
```bash
mvn clean test -Dcucumber.filter.tags="@ui or @api"
```
Run the entire Cucumber suite (UI + API + Mobile):
```bash
mvn clean test
```

---

## 15. Report Generation Location

After execution completes, reports are generated automatically under `reports/`:

- **Extent Spark HTML Report:** `reports/ExtentReport_<yyyyMMdd_HHmmss>.html`
- **Cucumber HTML Report:** `reports/cucumber-reports/cucumber.html`
- **Cucumber JSON Report:** `reports/cucumber-reports/cucumber.json`
- **Log4j2 Execution Logs:** `logs/automation.log`

---

## 16. Screenshots and Failure Handling

- When any `@ui` or `@mobile` scenario fails, `Hooks.java` automatically captures a PNG screenshot via `ScreenshotUtil`:
  - Saved on disk at `reports/screenshots/<ScenarioName>_<timestamp>.png`
  - Embedded directly into the **Extent Report** as Base64 media
  - Attached to the **Cucumber HTML Report**
- `CucumberErrorListener` captures the exact `Throwable` from failed steps or hooks so full stack traces appear in Extent Reports.

---

## 17. Sample Test Scenarios

- **UI (`@ui`, `@smoke`):** Valid login -> Product catalog verification (6 items) -> Add to cart -> Checkout -> Order confirmation (`Thank you for your order!`).
- **UI (`@ui`, `@regression`):** Data-driven `Scenario Outline` for locked/invalid credentials and missing checkout form fields; price sorting low-to-high; cart item removal.
- **API (`@api`):** Generate `/auth` token, `GET /booking`, `POST /booking` (POJO serialization/deserialization), `GET /booking/{id}`, `PUT /booking/{id}`, `PATCH /booking/{id}`, `DELETE /booking/{id}`, plus negative 404/403/invalid auth tests.
- **Mobile (`@mobile`):** Launch `ApiDemos`, navigate to `Preference -> 3. Preference dependencies`, toggle WiFi checkbox, and persist WiFi settings text.

---

## 18. Known Limitations

- **Public Demo Targets:** SauceDemo and Restful-Booker are shared public sandboxes; occasional network latency or Restful-Booker periodic database resets may affect live runs.
- **Mobile Execution Prerequisites:** `@mobile` tests require a local Appium 2 server, Android emulator/device, and `ApiDemos-debug.apk` to be present; without them, mobile tests will fail at driver initialization rather than silently skipping.
- **Sequential Default:** `TestRunner` defaults to `parallel = false` to avoid rate-limiting on public demo endpoints, though all framework drivers and reporting utilities are `ThreadLocal`-safe.
