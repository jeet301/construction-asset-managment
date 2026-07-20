# Construction Cost & Asset Tracker

Tracks construction project budgets (line items, labor/material costs, change orders,
running totals vs. budget) and equipment check-in/check-out, backed by PostgreSQL.

This is v1: an intentionally "legacy-style" first pass, to be refactored in a later phase.

## Setup

```
brew services start postgresql@16
createdb construction_tracker   # if not already created
psql -d construction_tracker -f src/main/resources/schema.sql
```

## Build & Run

```
mvn clean package
java -cp "target/construction-tracker.jar:target/lib/*" com.legacytracker.ConstructionTrackerApp
```
