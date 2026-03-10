# Cloud Resource Optimizer

A Spring Boot web application that helps engineering and DevOps teams reduce cloud infrastructure costs. It scans AWS and Azure accounts, detects wasteful or idle resources, and generates actionable recommendations with estimated monthly savings.

## Features

- **Multi-cloud support** — Scans both AWS and Azure accounts
- **Waste detection** — Identifies 5 categories of wasteful resources:
  - Idle compute (EC2 instances / Azure VMs with CPU < 5% and low network traffic)
  - Orphaned storage (unattached EBS volumes / Managed Disks)
  - Idle databases (RDS / Azure SQL with zero connections and low CPU)
  - Unused networking (unattached Elastic IPs, underutilized load balancers, idle NAT Gateways)
  - Oversized instances (running but underutilized at CPU 5–20%)
- **Recommendation engine** — Generates TERMINATE, RIGHTSIZE, or SNAPSHOT_DELETE recommendations with estimated savings and confidence scores
- **Safety controls** — Dry-run mode, skip-production guard, and snapshot-before-delete protection enabled by default
- **Demo mode** — Runs without any cloud credentials; auto-seeds ~60 mock resources and 90 days of cost history on startup
- **Live mode** — Connects to real AWS/Azure accounts via credentials entered through the web UI
- **Dashboard** — KPI cards and Chart.js charts for cost trends, resource distribution, and savings breakdown
- **Scheduled scanning** — Daily scan at 6:00 AM (configurable), plus on-demand scan via UI or API

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4.1 |
| Templating | Thymeleaf + Layout Dialect |
| Database | H2 (embedded, file-based) |
| ORM | Hibernate / JPA |
| AWS SDK | AWS SDK v2 (2.25.0) |
| Azure SDK | Azure SDK 2.41.0 |
| Frontend | Bootstrap 5.3.3, Chart.js 4.4.1, Font Awesome 6.5.1 |
| Build | Maven |

## Prerequisites

- Java 21 JDK
- Maven 3.x

## Getting Started

### Build

```bash
mvn clean package -DskipTests
```

### Run

```bash
java -jar target/cloud-resource-optimizer-1.0.0.jar
```

Or run directly with Maven:

```bash
mvn spring-boot:run
```

The application starts on **http://localhost:8080**.

On first startup (demo mode), the app automatically generates mock cloud resources, recommendations, and 90 days of cost history so you can explore the UI immediately without any cloud credentials.

## Demo vs Live Mode

The app defaults to **demo mode**. To switch to live mode:

1. Open **Settings** (`/settings`) in the web UI and change the mode, or
2. Update `application.yml`:

```yaml
app:
  mode: live  # Change from "demo" to "live"
```

In live mode, add your cloud accounts via the **Accounts** page (`/accounts`).

### AWS Account Fields
| Field | Description |
|---|---|
| Access Key ID | IAM user access key |
| Secret Access Key | IAM user secret key |
| Region | AWS region (e.g., `us-east-1`) |
| Account ID | 12-digit AWS account number |

### Azure Account Fields
| Field | Description |
|---|---|
| Tenant ID | Azure Active Directory tenant ID |
| Client ID | Service principal application ID |
| Client Secret | Service principal secret |
| Subscription ID | Azure subscription ID |

## Configuration

All settings are in `src/main/resources/application.yml`.

```yaml
app:
  mode: demo                          # "demo" or "live"
  thresholds:
    idle-cpu-percent: 5.0             # CPU % below which a resource is considered idle
    idle-network-mb-per-day: 5.0      # Network traffic threshold (MB/day)
    aws-lookback-days: 14             # Days of CloudWatch metrics to analyze
    azure-lookback-days: 4            # Days of Azure Monitor metrics to analyze
    orphaned-volume-days: 30          # Days detached before a volume is flagged
    idle-db-connections: 0            # DB connections threshold for idle detection
    idle-lb-requests-per-week: 100    # Request threshold for unused load balancers
    oversized-utilization-percent: 20.0  # CPU % below which a running instance is oversized
  scan:
    schedule-cron: "0 0 6 * * *"     # Daily at 6:00 AM
    enabled: false                    # Enable/disable scheduled scans
  safety:
    dry-run: true                     # Prevent actual cloud changes
    skip-production: true             # Skip resources tagged as production/prod
    snapshot-before-delete: true      # Require snapshot before storage deletions
```

Thresholds and safety controls can also be updated through the **Settings** page in the UI without restarting the app.

## Web UI Pages

| Page | URL | Description |
|---|---|---|
| Dashboard | `/` | KPI cards, cost trend chart, resource and recommendation charts |
| Resources | `/resources` | Full resource list with filters by provider, type, and environment |
| Resource Detail | `/resources/{id}` | Individual resource details and associated recommendations |
| Recommendations | `/recommendations` | Recommendations list; approve, execute, or dismiss actions |
| Accounts | `/accounts` | Add and manage AWS/Azure cloud accounts |
| Scans | `/scans` | Scan history with status, duration, and resource counts |
| Settings | `/settings` | Mode switching, threshold tuning, safety controls |
| H2 Console | `/h2-console` | Database browser (JDBC URL: `jdbc:h2:file:./data/optimizer-db`, user: `sa`, no password) |

## REST API

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/scan/trigger` | Trigger an async scan |
| `GET` | `/api/scan/history` | Retrieve the 10 most recent scan results as JSON |

### Trigger a scan

```bash
curl -X POST http://localhost:8080/api/scan/trigger
```

Response:
```json
{"status": "started", "message": "Scan triggered successfully"}
```

## Project Structure

```
cloud-resource-optimizer/
├── pom.xml
├── src/main/
│   ├── java/com/optimizer/
│   │   ├── CloudResourceOptimizerApplication.java
│   │   ├── config/          # App, AWS, Azure, web configuration
│   │   ├── controller/      # Web and API controllers
│   │   ├── model/           # JPA entities and enums
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── service/
│   │   │   ├── analysis/    # Waste detection and cost calculation
│   │   │   ├── aws/         # AWS resource discovery, metrics, actions
│   │   │   ├── azure/       # Azure resource discovery, metrics, actions
│   │   │   ├── mock/        # Demo data generation
│   │   │   └── recommendation/  # Recommendation engine and safety checks
│   │   └── scheduler/       # Daily scan scheduler
│   └── resources/
│       ├── application.yml
│       ├── static/          # CSS and JavaScript
│       └── templates/       # Thymeleaf HTML templates
└── data/                    # H2 database files (auto-created)
```

## Safety Controls

All three safety controls are enabled by default:

- **Dry-run mode** — No actual changes are made to your cloud resources. All recommendation executions are simulated.
- **Skip production** — Resources tagged with environment `production` or `prod` are excluded from all recommendations.
- **Snapshot before delete** — Storage deletion recommendations require a snapshot to exist first.

Disable these only when you have reviewed recommendations and are confident in the actions.
