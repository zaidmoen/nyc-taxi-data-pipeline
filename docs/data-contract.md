# Yellow taxi data contract

Source: https://www.nyc.gov/site/tlc/about/tlc-trip-record-data.page

The first milestone supports recent yellow taxi monthly Parquet files, using their TLC field names. Green taxi and FHV files have different contracts and are not supported.

## Layers

- Bronze preserves source columns and adds source filename and requested month.
- Silver selects analytical fields, casts identifiers and amounts, validates records and derives calendar attributes.
- Quarantine retains normalized rejected rows and all detected rejection reasons. Original rows remain in Bronze.
- Gold contains daily and hourly aggregates and daily pickup-zone rankings.

## Quality policy

Reject missing timestamps, nonpositive duration, pickup outside the requested month, missing or invalid distance, out-of-range zone identifiers, missing fare/total amounts, and negative passenger count. Zone IDs 264 and 265 are retained as TLC unknown/outside categories. Null passenger counts are allowed.

Financial values use decimal(18,2). Negative fares and totals are retained because records can include adjustments or reversals. Aggregates represent net reported values, not audited company revenue. No synthetic trip ID or deduplication is applied: identical records are not necessarily the same trip.

Pickup/dropoff use timestamp without time zone for NYC local wall-clock reporting. Duration is a wall-clock difference, not a DST-resolved physical duration. Source timestamp interpretation and schema evolution require explicit validation for older files.

## Operational boundaries

Run one writer per month. Each Delta table overwrite is transactional independently; the entire pipeline is not atomic across tables. A failed run can leave mixed layer versions. Rerun a month from an immutable source to rebuild its layers, and consume results only after successful completion. Data directories are separate from source input directories.
