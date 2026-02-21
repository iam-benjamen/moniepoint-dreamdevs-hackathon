# Transaction Analytics Service

**Author:** Areo Benjamen Oluwatimileyin

A Spring Boot REST API that ingests merchant activity CSV data into PostgreSQL and exposes analytics endpoints.

---

## Prerequisites

- Java 17+
- Maven
- Docker

---

## Project Structure
```
transaction-analytics-service/
├── data/                                        # CSV files go here
├── src/main/java/com/moniepoint/analytics/
│   ├── utils/
│   │   ├── CsvImporter.java                     # Startup data ingestion
│   │   └── CsvRowProcessor.java                 # Row validation and formatting
│   ├── controller/
│   │   └── AnalyticsController.java             # REST endpoints
│   ├── enums/
│   │   ├── Channel.java
│   │   ├── EventType.java
│   │   ├── MerchantTier.java
│   │   ├── Product.java
│   │   └── Status.java
│   ├── model/
│   │   ├── File.java                            # Import tracking entity
│   │   └── Transaction.java                     # Transaction entity
│   ├── repository/
│   │   ├── FileRepository.java
│   │   └── TransactionRepository.java
│   ├── service/
│   │   └── AnalyticsService.java
│   └── TransactionAnalyticsServiceApplication.java
├── docker-compose.yml
└── pom.xml
```

---

## Setup

### 1. Clone the repository
```bash
git clone <your-repo-url>
cd transaction-analytics-service
```

### 2. Add CSV data
Place your CSV files in the `data/` folder at the project root:
```
transaction-analytics-service/
├── data/
│   ├── activities_20240101.csv
│   ├── activities_20240102.csv
│   └── ...
```

### 3. Start the database
```bash
docker compose up -d
```

### 4. Run the application
```bash
mvn spring-boot:run
```

The application imports all CSV files before accepting requests. The API is available at `http://localhost:8080` once import is complete.

---

## Endpoints and Responses

### Top Merchant
```bash
GET http://localhost:8080/analytics/top-merchant
```

### Monthly Active Merchants
```bash
GET http://localhost:8080/analytics/monthly-active-merchants
```

### Product Adoption
```bash
GET http://localhost:8080/analytics/product-adoption
```
```json
{"POS": 15234, "AIRTIME": 12456, "BILLS": 10234}
```

### KYC Funnel
```bash
GET http://localhost:8080/analytics/kyc-funnel
```

### Failure Rates
```bash
GET http://localhost:8080/analytics/failure-rates
```

---

## Assumptions
- CSV data is assumed to contain no duplicate `event_id` entries

## Design Decisions

- PostgreSQL `CopyManager` is used for bulk CSV ingestion for performance
- Records with malformed timestamps are imported with a null timestamp and excluded from monthly analytics
- Records with unrecognised enum values are imported with null for that field rather than skipping the row
- Records missing `event_id` or `merchant_id` are skipped entirely
- Unchanged files are skipped on restart using MD5 checksum comparison
- Failed files are retried on next startup

---

## Performance

Benchmarked on a local machine with Docker-hosted PostgreSQL:

| Dataset | Rows | Import Time |
|---|---|---|
| 1 year of activity data | ~1,000,000 rows | ~3 minutes |

Import performance is achieved via PostgreSQL's native `CopyManager` bulk loading,
which bypasses individual INSERT statements entirely. Files are processed sequentially,
validated in memory, and streamed directly into the database in a single operation per file.