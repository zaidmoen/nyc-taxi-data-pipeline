package taxi

object Main {
  def main(args: Array[String]): Unit = {
    val config = PipelineConfig.parse(args)
    val spark = SparkRuntime.open(config)
    try {
      spark.sparkContext.setLogLevel("WARN")
      val metrics = Pipeline.run(spark, config)
      println(s"Batch ${config.monthKey}: raw=${metrics.rawRows}, accepted=${metrics.acceptedRows}, rejected=${metrics.rejectedRows}")
    } finally {
      spark.stop()
    }
  }
}
