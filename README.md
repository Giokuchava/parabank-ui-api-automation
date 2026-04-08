# 🏦 ParaBank UI & API Automation Framework

Comprehensive test automation framework for [ParaBank](https://parabank.parasoft.com) covering UI and API tests.

---

## 🧰 Framework Stack

| Tool | Purpose |
|------|---------|
| **Java 11** | Primary language |
| **Selenium WebDriver 4** | Browser automation |
| **TestNG 7** | Test runner & assertions |
| **RestAssured 5** | REST API testing |
| **Allure 2** | Reporting |
| **WebDriverManager** | Automatic driver binaries |
| **JavaFaker** | Random test data generation |
| **Maven** | Build & dependency management |
| **Logback / SLF4J** | Logging |

---

## 📁 Project Structure

```
parabank-ui-api-automation/
├── src/
│   ├── main/
│   │   └── java/
│   │       ├── pages/                  # Page Object Model classes
│   │       │   ├── BasePage.java
│   │       │   ├── RegisterPage.java
│   │       │   ├── LoginPage.java
│   │       │   ├── AccountOverviewPage.java
│   │       │   ├── OpenNewAccountPage.java
│   │       │   ├── TransferFundsPage.java
│   │       │   └── AccountActivityPage.java
│   │       ├── api/                    # API client classes
│   │       │   ├── ApiClient.java
│   │       │   ├── AccountApiClient.java
│   │       │   ├── CustomerApiClient.java
│   │       │   └── TransactionApiClient.java
│   │       └── utils/                  # Utility classes
│   │           ├── ConfigReader.java
│   │           ├── DriverManager.java
│   │           ├── ScreenshotUtil.java
│   │           └── TestDataGenerator.java
│   └── test/
│       ├── java/
│       │   ├── ui/                     # UI test cases
│       │   │   ├── BaseTest.java
│       │   │   ├── RegistrationTest.java
│       │   │   ├── LoginTest.java
│       │   │   ├── AccountTest.java
│       │   │   └── TransferTest.java
│       │   └── api/                    # API test cases
│       │       ├── BaseApiTest.java
│       │       ├── AccountApiTest.java
│       │       ├── CustomerApiTest.java
│       │       └── TransactionApiTest.java
│       └── resources/
│           ├── config.properties       # Environment configuration
│           ├── testng.xml              # TestNG suite definition
│           └── logback.xml             # Logging configuration
├── pom.xml
├── .gitignore
└── README.md
```

---

## ✅ Test Coverage

### UI Tests
| Test Class | Scenarios |
|------------|-----------|
| `RegistrationTest` | Successful registration, empty fields, password mismatch, duplicate username |
| `LoginTest` | Valid login, wrong password, unknown user, empty credentials, logout |
| `AccountTest` | Account overview, open savings/checking account, view activity |
| `TransferTest` | Successful transfer, empty amount, zero amount |

### API Tests
| Test Class | Endpoints Covered |
|------------|-------------------|
| `AccountApiTest` | GET account, GET customer accounts, POST create account, GET transactions |
| `CustomerApiTest` | GET customer profile, unauthorized access, non-existent customer |
| `TransactionApiTest` | POST transfer, GET by amount, GET by date range, unauthorized |

---

## ⚙️ Configuration

Edit `src/test/resources/config.properties`:

```properties
base.url=https://parabank.parasoft.com/parabank
api.base.url=https://parabank.parasoft.com/parabank/services/bank

browser=chrome          # chrome | firefox
headless=false          # true for CI environments

default.username=john
default.password=demo
```

Override any property at runtime with `-D`:
```bash
mvn test -Dbrowser=firefox -Dheadless=true
```

---

## 🚀 Running Tests

### Prerequisites
- Java 11+
- Maven 3.8+
- Chrome or Firefox installed (WebDriverManager handles driver binaries automatically)
- Allure CLI (optional, for local reports): `brew install allure`

### Run all tests
```bash
mvn clean test
```

### Run only UI tests
```bash
mvn clean test -Dgroups=registration,login,account,transfer
```

### Run only API tests
```bash
mvn clean test -Dgroups=api
```

### Run a specific test class
```bash
mvn clean test -Dtest=RegistrationTest
```

### Run headless (CI mode)
```bash
mvn clean test -Dheadless=true
```

---

## 📊 Allure Report

### Generate and open report
```bash
mvn allure:serve
```

### Generate static report
```bash
mvn allure:report
# Report at: target/site/allure-maven-plugin/index.html
```

---

## 🏗️ Design Patterns

- **Page Object Model (POM)** — Each page has a dedicated class in `pages/`
- **Fluent Interface** — Page methods return `this` (or the next page) for chaining
- **ThreadLocal WebDriver** — Supports parallel test execution
- **Singleton ConfigReader** — Properties loaded once, shared across all tests
- **@Step annotations** — All key actions are annotated for rich Allure reports

---

## 🔑 ParaBank Demo Credentials

ParaBank comes pre-seeded with a demo user:

| Field | Value |
|-------|-------|
| Username | `john` |
| Password | `demo` |

The demo instance resets periodically. If tests fail due to missing accounts, re-register or use the admin panel at `/parabank/admin.htm` to initialize the database.

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch: `git checkout -b feature/new-test`
3. Commit your changes: `git commit -m 'Add new test scenario'`
4. Push to the branch: `git push origin feature/new-test`
5. Open a Pull Request