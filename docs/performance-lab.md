# Performance lab roadmap

Do not report performance numbers until workloads have been executed.

Use the same source snapshot, JVM settings, Spark version, machine and query outputs in every comparison. Record dataset row count, bytes, partition count, execution mode and hardware.

Planned experiments:

1. Partition pruning: compare equivalent filters against unpartitioned and partitioned tables.
2. Broadcast versus shuffle join: use the official TLC zone lookup dimension.
3. Adaptive Query Execution on versus off: inspect physical plans and shuffle metrics.
4. Caching: compare warm and cold execution separately.
5. Skew: compare intentionally skewed workloads with a baseline.

Use repeated runs, report median and spread, capture physical plans, and verify equivalent results. A local Spark run demonstrates distributed processing APIs but is not evidence of multi-node performance.
