package taxi

import org.apache.spark.sql.{DataFrame, SparkSession}
import org.apache.spark.sql.functions._

object Bronze {
  def ingest(spark: SparkSession, config: PipelineConfig): DataFrame = {
    val raw = spark.read.parquet(config.input)
    require(!raw.columns.exists(c => Set("_source_file", "_batch_month").contains(c.toLowerCase)),
      "Source contains reserved metadata columns")
    raw.withColumn("_source_file", input_file_name())
      .withColumn("_batch_month", lit(config.monthKey))
  }
}
