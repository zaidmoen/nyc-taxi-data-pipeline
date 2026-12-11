package taxi

import org.apache.hadoop.fs.Path
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions._
import org.apache.spark.storage.StorageLevel

final case class BatchMetrics(rawRows: Long, acceptedRows: Long, rejectedRows: Long)

object Pipeline {
  private def validatePaths(spark: SparkSession, config: PipelineConfig): Unit = {
    val hadoop = spark.sparkContext.hadoopConfiguration
    def qualify(s: String): java.net.URI = {
      val p = new Path(s)
      p.getFileSystem(hadoop).makeQualified(p).toUri.normalize()
    }
    val in = qualify(config.input)
    val out = qualify(config.output)
    def contains(a: String, b: String): Boolean =
      a == b || b.startsWith(a.stripSuffix("/") + "/")
    val sameFs = in.getScheme == out.getScheme && in.getAuthority == out.getAuthority
    require(!sameFs || (!contains(in.getPath, out.getPath) && !contains(out.getPath, in.getPath)),
      "Source and output paths must not overlap")
  }

  def run(spark: SparkSession, config: PipelineConfig): BatchMetrics = {
    validatePaths(spark, config)
    Lakehouse.write(Bronze.ingest(spark, config), config.path("bronze"))
    val raw = Lakehouse.read(spark, config.path("bronze"))
    val classified = Quality.classify(TripSchema.normalize(raw)).persist(StorageLevel.MEMORY_AND_DISK)
    try {
      val counts = classified.agg(count(lit(1)).as("raw"),
        count(when(col("is_valid"), lit(1))).as("accepted")).first()
      val rawRows = counts.getAs[Long]("raw")
      val acceptedRows = counts.getAs[Long]("accepted")
      val metrics = BatchMetrics(rawRows, acceptedRows, rawRows - acceptedRows)
      val silver = Silver.enrich(Quality.accepted(classified))
      Lakehouse.write(silver, config.path("silver"))
      Lakehouse.write(Quality.rejected(classified), config.path("quarantine"))
      val accepted = Lakehouse.read(spark, config.path("silver"))
      Lakehouse.write(Gold.daily(accepted), config.path("gold_daily"))
      Lakehouse.write(Gold.hourly(accepted), config.path("gold_hourly"))
      Lakehouse.write(Gold.zoneRanking(accepted), config.path("gold_zone_rank"))
      import spark.implicits._
      val metricsTable = Seq((config.monthKey, metrics.rawRows, metrics.acceptedRows, metrics.rejectedRows))
        .toDF("batch_month", "raw_rows", "accepted_rows", "rejected_rows")
      Lakehouse.write(metricsTable, config.path("quality_metrics"))
      metrics
    } finally {
      classified.unpersist()
    }
  }
}
