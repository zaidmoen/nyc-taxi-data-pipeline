# NYC Taxi Data Pipeline

A Scala-native batch data engineering project for public NYC TLC yellow taxi records. Built with Apache Spark and Delta Lake to demonstrate practical distributed ETL, data quality, analytical SQL and reproducible performance experiments.

## Architecture

```text
TLC monthly Parquet
  -> Bronze (raw records + provenance)
  -> Quality validation
      -> Quarantine (rejected records + reasons)
      -> Silver (typed, enriched trips)
          -> Gold (daily, hourly, zone ranking)
  -> Batch quality metrics
```

## Stack

- Scala 2.12.18, Spark 3.5.6, Delta Lake 3.3.3
- sbt 1.10.7, Java 17, ScalaTest
- Python 3.9+ only for the optional dataset downloader

See the [Delta compatibility matrix](https://docs.delta.io/releases/) and [NYC TLC data source](https://www.nyc.gov/site/tlc/about/tlc-trip-record-data.page).

## Quick start

Download a single month (the dataset is not committed to Git):

```sh
python scripts/download_tlc.py 2025-01
```

Run locally:

```sh
sbt "run --input data/raw/yellow_tripdata_2025-01.parquet --output data/lake --month 2025-01 --master local[2] --partitions 8"
```

The same command can be run in PowerShell with Java 17, sbt and Python installed. Local mode is not a multi-node cluster. Use a separately configured Spark deployment for cluster execution.

Outputs are independent Delta tables under `data/lake/2025-01/`:

| Table | Contents |
| --- | --- |
| bronze | Raw source records and metadata |
| silver | Valid, typed and enriched trips |
| quarantine | Rejected normalized rows and reasons |
| gold_daily | Daily demand, reported amounts and averages |
| gold_hourly | Hourly demand and reported totals |
| gold_zone_rank | Daily pickup-zone rankings |
| quality_metrics | Source, accepted and rejected counts |

Repeated successful runs overwrite the selected month's tables, not other months. Each table is independently transactional, but there is no atomic transaction spanning every layer.

## Tests

```sh
sbt test
```

The first suites cover argument validation, rejection policy, signed financial adjustments, and analytical aggregation using synthetic fixtures. Build and test execution are pending verification.

## Engineering notes

- [Data contract and quality policy](docs/data-contract.md)
- [Performance experiment design](docs/performance-lab.md)

No measured performance results are published yet. Planned milestones include taxi-zone enrichment, a real-data reconciliation run, physical-plan inspection, join comparisons, partition pruning, and reproducible benchmarks.
