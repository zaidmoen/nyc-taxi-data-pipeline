package taxi

import org.apache.spark.sql.SparkSession

object SparkRuntime {
  def open(config: PipelineConfig): SparkSession = {
    val builder = SparkSession.builder()
      .appName("NYC Taxi Data Pipeline")
      .config("spark.sql.extensions", "io.delta.sql.DeltaSparkSessionExtension")
      .config("spark.sql.catalog.spark_catalog", "org.apache.spark.sql.delta.catalog.DeltaCatalog")
      .config("spark.sql.session.timeZone", "UTC")
      .config("spark.sql.ansi.enabled", "false")
      .config("spark.sql.adaptive.enabled", "true")
      .config("spark.sql.shuffle.partitions", config.partitions.toString)
    config.master.foreach(m => builder.master(m))
    builder.getOrCreate()
  }
}
