package taxi

import org.apache.spark.sql.{DataFrame, SparkSession}

object Lakehouse {
  def write(df: DataFrame, path: String, partitionBy: Seq[String] = Seq.empty): Unit = {
    val writer = df.write.format("delta").mode("overwrite").option("overwriteSchema", "true")
    if (partitionBy.nonEmpty) writer.partitionBy(partitionBy: _*).save(path)
    else writer.save(path)
  }

  def read(spark: SparkSession, path: String): DataFrame =
    spark.read.format("delta").load(path)
}
